#! /bin/bash
#
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
#  Micro Service -- Start, Stop, Status check.

. /etc/kodiakDG.conf

LOGS=/DGlogs/CORPSOAPMgmtConsole.log
#JAVA_HOME=/usr/java/jdk1.8.0_152
ACTIVERELEASE_PATH=/DG/activeRelease/dat
CORPSOAPMGMT_PROPERTY_FILE=$ACTIVERELEASE_PATH/CORPSOAPMgmt.properties
SERVICE_JAR=/DG/activeRelease/lib/corpmgmt.jar
isStartup_flag=0

#case "$1" in
#start|stop|status)
#   [ $UID -ne 0 ] && echo -ne "Please Login as 'root' to $1 '`basename $0`' service..." | /bin/awk -F"?" '{l=length();s=int((79-l)/2); printf "\n%"(s+l)"s\n\n",$1}' && exit
#;;
#esac

PROCESS_PID=`ps -ef --width=1000 | grep "corpmgmt.jar" | grep -v grep | awk '{print $2}'`

generateggcerts()
{
sh /DG/activeRelease/dat/ggcerts/ggjksgenration.sh
}

#Dependency Code Check
depHealthCheck()
{
	while [ 1 ]; do
		platFormResp=`curl -m 2 -X GET http://localhost:8500/v1/agent/checks`
		retVal=$?
        if [ $retVal -ne 0 ]; then
            echo "Consul IS down"  >> $LOGS
            sleep 5
        else
			echo $platFormResp >/DGlogs/dep.json
			Status=`python -c 'import sys,json;print(json.load(sys.stdin)["CORPSOAPMgmt_DEP_HEALTH"]["Status"])' <  /DGlogs/dep.json`
			echo $Status >>$LOGS

			if [ $Status == "passing" ];
			then
			   echo "Dependency Health Check is  Passing" >>$LOGS
			   break;
			else
			   echo "Dependency Health Check is Failling" >>$LOGS
			   sleep 5
			fi
		fi

	done
}

#Dependency Health Check
depHealthCheck


getProperty()
{
    echo `cat $1 | grep -w $2 | cut -d'=' -f2`
}

COMMONCONFIG_FILE=$ACTIVERELEASE_PATH/CommonConfig.properties
WEB_RESOURCES=$ACTIVERELEASE_PATH/webapps_resources.properties
CORPSOAPMGMT_PROPERTY_FILE=$ACTIVERELEASE_PATH/CORPSOAPMgmt.properties
export MAX_SUBSCRIBERS=$(getProperty $COMMONCONFIG_FILE "MAX_SUBSCRIBERS")
export MCS_TLS_FLAG=$(getProperty $CORPSOAPMGMT_PROPERTY_FILE "MCS_TLS_FLAG")
SUBSCONFIG=$(getProperty $WEB_RESOURCES $MAX_SUBSCRIBERS)

if [ "$MCS_TLS_FLAG"=="1" ];then
importcert()
{
    sh /DG/activeRelease/dat/mcscert/importMCSTLSCert.sh
}
    importcert
fi

jsonval()
{
      temp=`echo $SUBSCONFIG | sed 's/\\\\\//\//g' | sed 's/[{}]//g' | awk -v k="text" '{n=split($0,a,","); for (i=1; i<=n; i++) print a[i]}' | sed 's/\"\:\"/\|/g' | sed 's/[\,]/ /g' | sed 's/\"//g' | grep -w $1`
      echo ${temp##*|}
}

getDefaultValue()
{
      keyValue=$(jsonval $1)
      [[ -z $keyValue ]] && echo $2 || echo $keyValue
}

uploadcert()
{
sh /DG/activeRelease/dat/script/keystorecertupdate.sh
}

VAULT_TLS_CLIENT_ENABLED=$(getProperty $CORPSOAPMGMT_PROPERTY_FILE "VAULT_TLS_CLIENT_VERIFY_SVC_FLAG")
echo "VAULT_TLS_CLIENT_ENABLED is $VAULT_TLS_CLIENT_ENABLED"  >>$LOGS
if [ "$VAULT_TLS_CLIENT_ENABLED" == "1" ]
then
  keytool -delete -storepass kodiak -noprompt -alias vaultclient -keystore /DG/activeRelease/dat/keystore/.keystore
  cat /etc/pki/tls/certs/ca-bundle.crt  /etc/pki/tls/certs/ca-bundle.trust.crt /etc/vault.d/tls_certs/vault.kodiakptt.com.crt /etc/vault.d/tls_certs/vault.kodiakptt.com.key  > /DGlogs/vault.crt
  openssl pkcs12 -export -in /DGlogs/vault.crt -out /DG/activeRelease/dat/keystore/.keystore -password pass:"kodiak"  -name vaultclient
  rm -rf /DGlogs/vault.crt
  echo "imported vault client certs"  >>$LOGS
fi
keytool -import -file /etc/pki/tls/certs/ca-bundle.crt -storepass kodiak -noprompt --alias vault -keystore /DG/activeRelease/dat/keystore/.keystore

start() {
generateggcerts
uploadcert
isStartup_flag=1
GG_PARAMS="--add-opens=java.base/jdk.internal.misc=ALL-UNNAMED --add-opens=java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.management/com.sun.jmx.mbeanserver=ALL-UNNAMED --add-opens=jdk.internal.jvmstat/sun.jvmstat.monitor=ALL-UNNAMED --add-opens=java.base/sun.reflect.generics.reflectiveObjects=ALL-UNNAMED --add-opens=jdk.management/com.sun.management.internal=ALL-UNNAMED --add-opens=java.base/java.io=ALL-UNNAMED --add-opens=java.base/java.nio=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.base/java.util.concurrent=ALL-UNNAMED --add-opens=java.base/java.util.concurrent.locks=ALL-UNNAMED --add-opens=java.base/java.util.concurrent.atomic=ALL-UNNAMED --add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.lang.invoke=ALL-UNNAMED --add-opens=java.base/java.math=ALL-UNNAMED --add-opens=java.sql/java.sql=ALL-UNNAMED --add-opens=java.base/java.net=ALL-UNNAMED --add-opens=java.base/java.security.cert=ALL-UNNAMED --add-opens=java.base/sun.security.x509=ALL-UNNAMED"
exec -a CORPSOAPMgmt $JAVA_HOME/bin/java $(getDefaultValue "JVM_PARAMETERS" "-Xms4096m -Xmx4096m -XX:+UseG1GC") -Djavax.xml.bind.context.factory=com.sun.xml.bind.v2.ContextFactory $GG_PARAMS -DWatchDelay=300 -DactiveReleaseDir=$ACTIVERELEASE_PATH -DactiveRelDir=$ACTIVERELEASE_PATH -DserviceConfigFileName=CORPSOAPMgmt.properties -Xlog:gc*:file=/DGlogs/gc.log::filecount=10,filesize=10m -DserviceConfigurationFile=CORPSOAPMgmt.properties -Dlogging.config=$ACTIVERELEASE_PATH/log4j2.xml -jar $SERVICE_JAR --spring.config.location=file:$ACTIVERELEASE_PATH/CORPSOAPMgmt.properties 1>> $LOGS 2>> $LOGS &
}

stop(){

for PID in $PROCESS_PID
 do
    kill -9 $PID
 done
 exit 0
}

restartStop(){
for PID in $PROCESS_PID
 do
     kill -9 $PID
 done
}

rhstatus() {

var=$PROCESS_PID
if [ -z $var ] || [ ${#var[@]} -eq 0 ]; then
    echo "Process is stopped"  >>$LOGS
else
    echo "Tomcat Process is running" >>$LOGS
fi
exit 1
}

restart() {
   restartStop
  start
}

StopServOnErr()
{
    #added to kill stale process of CORPSOAPMgmt SERVICE
    for PID in $PROCESS_PID
    do
        kill -9 $PID
        echo "process stopping $PID"  >>$LOGS
    done
    exit 1
}

case "$1" in
  start)
        start
        ;;
  stop)
        stop
        ;;
  status)
        rhstatus
        ;;
  restart)
        restart
        ;;
  *)
        echo $"Usage: $0 {start|stop|status|restart}"
        exit 1
esac

while [ 1 ]; do
  if [ $isStartup_flag -eq 1 ]; then
        sleep 180
        echo "Awaking after 180 sec startup time..." >>$LOGS
        isStartup_flag=0
        else
        sleep 20
      fi

    #ps -aef|grep 'corpmgmt.jar' |egrep -iv "grep|epmd -daemon" >>/dev/null 2>>$LOGS
    netstat -anp | grep 8080 | grep LISTEN
    if [ $? -ne 0 ]; then
        echo "CORPSOAPMgmt is not running..." >>$LOGS
        StopServOnErr
    fi
done

#exit $?
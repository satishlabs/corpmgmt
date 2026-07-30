#!/bin/sh
#
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
export ACTIVEREL_DAT=/DG/activeRelease/dat
SERVICENAME_DEP_HEALTH_KEY="CORPSOAPMgmt_DEP_HEALTH"
export MNT_DUMP_CONSUL_FILES_DIR=/mnt/dump/consul-files

isDependentConfFileExists()
{
	waitTime=20
	count=1;
	if [ ! -e $MNT_DUMP_CONSUL_FILES_DIR ]; then
    	mkdir -p $MNT_DUMP_CONSUL_FILES_DIR 
		chmod -R 777 $MNT_DUMP_CONSUL_FILES_DIR
	fi

    while [ true ]; do
		if [[ -f /mnt/dump/CORPSOAPMgmt.properties ]] && [[ -f /mnt/dump/CommonConfig.properties ]] \
		&& [[ -f /mnt/dump/peg-config.properties ]] && [[ -f /mnt/dump/spring_monitor_service.xml ]]
		then
            echo "Application dependent files are exit"
            /bin/ln -svf /mnt/dump/CORPSOAPMgmt.properties $ACTIVEREL_DAT/CORPSOAPMgmt.properties
            /bin/ln -sf /mnt/dump/CommonConfig.properties $ACTIVEREL_DAT/CommonConfig.properties
            /bin/ln -sf /mnt/dump/peg-config.properties $ACTIVEREL_DAT/peg-config.properties
			/bin/ln -sf /mnt/dump/spring_monitor_service.xml $ACTIVEREL_DAT/spring_monitor_service.xml
            
			echo "Soft link is created for application dependent files"
			
            /bin/sed -i "s/127.0.0.1/$MY_POD_IP/g" /DG/activeRelease/Tools/consul-scripts/consul_CORPSOAPMgmt.json  
			/bin/sed -i "s/##PTTSERVERID##/##$PTTSERVERID##/g" /mnt/dump/CORPSOAPMgmt.properties			
        	
			cp -fp /DG/activeRelease/Tools/consul-scripts/consul_CORPSOAPMgmt.json $MNT_DUMP_CONSUL_FILES_DIR
        	cp -fp /DG/activeRelease/Tools/consul-scripts/corpmgmtcheck.sh $MNT_DUMP_CONSUL_FILES_DIR
            
			break;
        else
            echo "Application dependent files are not exit"
            echo "Failed count value :"$count
            if [ $count == 3 ];
            then
				echo "Application dependent files are not exit hence exiting."
                exit 1
            fi
                (( count++ ))
        fi
        sleep  $waitTime
    done
}

checkDependentHealthStatus()
{
	waitTime=5
    while [ true ]; do
	    DepStatus=`curl -G localhost:8500/v1/agent/checks --data-urlencode 'filter=CheckID == '$SERVICENAME_DEP_HEALTH_KEY' and Status == "passing"'| sed -e 's/^{//'|sed -e 's/}$//'`

        retVal=$?
        if [ $retVal -ne 0 ]; then
            echo "$SERVICENAME_DEP_HEALTH_KEY Failed"
            sleep $waitTime
        else
            echo "DepStatus : $DepStatus"
			if [ ! -z "$DepStatus"  ];
            then
                echo "$SERVICENAME_DEP_HEALTH_KEY is Passing"
                break;
            else
                echo "$SERVICENAME_DEP_HEALTH_KEY is Failing"
				sleep $waitTime
            fi
        fi       
    done
}

consulServiceRegistration()
{
	waitTime=20
	count=1;
	while [ true ]; do
        statusCode=`curl -s  -m 2 -o /dev/null -w "%{http_code}\n" --request PUT --data @$MNT_DUMP_CONSUL_FILES_DIR/consul_CORPSOAPMgmt.json http://127.0.0.1:8500/v1/agent/service/register?replace-existing-checks=true`

		if [ "$statusCode" == "200" ] ;
	    then
        	svcRegName=`cat $MNT_DUMP_CONSUL_FILES_DIR/consul_CORPSOAPMgmt.json | grep Name | cut -d'"' -f4`
			isSvcRegExists=`curl -G localhost:8500/v1/agent/services --data-urlencode 'filter=Service == "'$svcRegName'"'| sed -e 's/^{//'|sed -e 's/}$//'`
			if [ ! -z "$isSvcRegExists"  ] ;
			then
				echo "Dependency Consul Service Registration is Passing"
				break;
			else
				echo "Dependency Consul Service Registration is Failing"
            fi
		fi

        echo "Consul Service Registration failed count value :"$count
        if [ $count == 3 ];
        then
			echo "Consul Service Registration failed hence exiting."
            exit 1
        fi
        (( count++ ))
        sleep  $waitTime
    done
}

Usage()
{
	echo "Usage: sh startup_corpsoapmgmt.sh <{start|stop}>"
	exit 1
}

# dynamic Parameters configuration
getPropValue()
{
	PROPVAL=`cat $1 | grep -w $2 | cut -d'=' -f2`
	if [ -z "$PROPVAL" ]
    then
		echo $3
	else
		echo $PROPVAL
	fi
}

getProperty()
{
    echo `cat $1 | grep -w $2`
}

getValueFromProp()
{
    echo `awk -F= '{print $2}' <<< "$1"`
}

replaceWordInLine()
{
    echo `echo $1 | sed -e "s/$2/$3/g"`
}

updatePropInConfFile()
{
    LINE_TO_BE_REPLACED=$(getProperty $CONFIG_PROP $1)
    WORD_TO_BE_REPLACED=$(getValueFromProp $LINE_TO_BE_REPLACED)
    REPLACED_LINE=$(replaceWordInLine $LINE_TO_BE_REPLACED $WORD_TO_BE_REPLACED $2)
    /bin/sed "s/$LINE_TO_BE_REPLACED.*/$REPLACED_LINE/g" $CONFIG_PROP > $TEMP_FILE
    /bin/mv $TEMP_FILE $CONFIG_PROP
}

setJVMparamValues()
{
	export MAX_SUBSCRIBERS=$(getPropValue $COMMONCONFIG_FILE "MAX_SUBSCRIBERS" 10000)
	echo "MAX_SUBSCRIBERS:" $MAX_SUBSCRIBERS
	if [ $MAX_SUBSCRIBERS -le 10000 ]
	then
		WORKER_POOL_SIZE=$(getPropValue $RESOURCES "MIN_CAP_WORKER_THREADPOOL_CONFIG" 25)
		QUERYMGR_THREADPOOL_SIZE=$(getPropValue $RESOURCES "MIN_CAP_QRYMGR_THREADPOOL_CONFIG" 25)
		JVM_PARAM=$(getPropValue $RESOURCES "MIN_CAP_JVM_PARAM_CONFIG" "-Xms1024m -Xmx1024m ")
		echo "value is less than 10000. Hence setting minimum config. WORKER_POOL_SIZE:"$WORKER_POOL_SIZE" ,QRY_MGR_POOL_SIZE:"$QUERYMGR_THREADPOOL_SIZE" ,JVM_PARAM:"$JVM_PARAM
	elif [ $MAX_SUBSCRIBERS -le 100000 ]
	then
		WORKER_POOL_SIZE=$(getPropValue $RESOURCES "MID_CAP_WORKER_THREADPOOL_CONFIG" 50)
		QUERYMGR_THREADPOOL_SIZE=$(getPropValue $RESOURCES "MID_CAP_QRYMGR_THREADPOOL_CONFIG" 50)
		JVM_PARAM=$(getPropValue $RESOURCES "MID_CAP_JVM_PARAM_CONFIG" "-Xms2048m -Xmx2048m ")
		echo "value is less than 100000. Hence setting minimum config. WORKER_POOL_SIZE:"$WORKER_POOL_SIZE" ,QRY_MGR_POOL_SIZE:"$QUERYMGR_THREADPOOL_SIZE" ,JVM_PARAM:"$JVM_PARAM
	elif [ $MAX_SUBSCRIBERS -gt 100000 ]
	then
		WORKER_POOL_SIZE=$(getPropValue $RESOURCES "MAX_CAP_WORKER_THREADPOOL_CONFIG" 150)
		QUERYMGR_THREADPOOL_SIZE=$(getPropValue $RESOURCES "MAX_CAP_QRYMGR_THREADPOOL_CONFIG" 150)
		JVM_PARAM=$(getPropValue $RESOURCES "MAX_CAP_JVM_PARAM_CONFIG" "-Xms4096m -Xmx4096m ")
		echo "value is greater than 100000. Hence setting minimum config. WORKER_POOL_SIZE:"$WORKER_POOL_SIZE" ,QRY_MGR_POOL_SIZE:"$QUERYMGR_THREADPOOL_SIZE" ,JVM_PARAM:"$JVM_PARAM
	fi

	#$(updatePropInConfFile THREAD_POOL_SIZE $WORKER_POOL_SIZE)
	#$(updatePropInConfFile QUERYMGR_THREADPOOL_SIZE $QUERYMGR_THREADPOOL_SIZE)
}

StopService()
{
     #added to kill stale process of CORPSOAPMgmt SERVICE
    PIDLIST=`ps -ef --width 1000| grep corpmgmt | grep -v grep | awk '{print $2}'`
    for PID in $PIDLIST
    do
        kill -9 $PID
    done
    exit 0
}

StartService()
{    
   exec -a CORPSOAPMgmt $JAVA_HOME/bin/java -debug -server -XX:MaxJavaStackTraceDepth=10 $JVM_PARAM -XX:+DisableExplicitGC -Xnoclassgc -verbose:gc -Djavax.xml.bind.context.factory=com.sun.xml.bind.v2.ContextFactory --add-exports=java.base/jdk.internal.misc=ALL-UNNAMED -DactiveRelDir="$ACTIVEREL_DAT" -DserviceConfigurationFile="CORPSOAPMgmt.properties" -Dlogging.config="$ACTIVEREL_DAT/log4j2.xml" -DauditDir="$ACTIVEREL_DAT" -DWatchDelay="200000" -jar /DG/activeRelease/lib/corpmgmt.jar --spring.config.location=file:$ACTIVEREL_DAT/CORPSOAPMgmt.properties 1
}

#######################################################################################################
#--------------------- Main Programme() -----------------------------------------
#-------------------- Wrapper Script for start|stop| of service
COMMONCONFIG_FILE=$ACTIVEREL_DAT/CommonConfig.properties
RESOURCES=$ACTIVEREL_DAT/webapps_resources.properties
CONFIG_PROP=/mnt/dump/CORPSOAPMgmt.properties
TEMP_FILE=/mnt/dump/temp.properties


if [ "$#" -eq 0 ]; then
    echo "No arguments passed hence exiting"
    exit 0
fi

user_sg_flag=$1
echo $user_sg_flag | grep -Eix 'start|stop|status|'''

if  [ $? -ne 0 ]; then
    echo "Invalid arguments passed"
    echo "Invalid arguments passed"
    Usage
    exit 1
fi

echo $user_sg_flag | grep -iw 'start'
if [  $? -eq 0 ]; then
	isDependentConfFileExists
	setJVMparamValues
    consulServiceRegistration
    checkDependentHealthStatus
    StartService
	
	while [ 1 ]; do
		sleep 20
		ps -aef|grep 'corpmgmt' |egrep -iv "grep|epmd -daemon" >>/dev/null
		if [ $? -ne 0 ]; then
			echo "CORPSOAPMgmt is not running..."
			exit 1
		fi
	done
fi

echo $user_sg_flag | grep -iw 'stop'
if [  $? -eq 0 ]; then
    StopService
fi

exit 0;


#!/bin/sh
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#

source /etc/kodiakDG.conf
LOGSDIR="/DGlogs"
LOGFILE="$LOGSDIR/corpmgmthealth.log"
platFormResp=`curl -X GET http://localhost:8500/v1/agent/checks`
retVal=$?
if [ $retVal -ne 0 ]; then
    echo "Consul IS down"  >> $LOGS
    exit 2
fi

echo $platFormResp >/DGlogs/dep.json
Status=`python -c 'import sys,json;print(json.load(sys.stdin)["CONTAINER_PLATFORM_HEALTH"]["Status"])' <  /DGlogs/dep.json`
echo $Status >>$LOGFILE 2>>$LOGFILE

if [ $Status == 'critical' ]
then
  echo "`date +%x_%H:%M:%S:%3N`: CORPSOAPMgmt Service has Failed the CONTAINER health Check" >>$LOGFILE 2>>$LOGFILE
  exit 2
else
  echo "`date +%x_%H:%M:%S:%3N`: CORPSOAPMgmt Service has Passed the CONTAINER health Check" >>$LOGFILE 2>>$LOGFILE
fi

http_code=`curl -s -m 5 -o /dev/null -w "%{http_code}\n" localhost:8080/healthcheckstatus`
if [ $http_code -eq "200" ]
then
  echo "`date +%x_%H:%M:%S:%3N`: $SERVICETYPE service has passed the health check for : $SIGNALINGCARDNAME " >>$LOGFILE 2>>$LOGFILE
  exit 0
else
  echo "`date +%x_%H:%M:%S:%3N`: $SERVICETYPE service has failed the health check for : $SIGNALINGCARDNAME " >>$LOGFILE 2>>$LOGFILE
  exit 2
fi

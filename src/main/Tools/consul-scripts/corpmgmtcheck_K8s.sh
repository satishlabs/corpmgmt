#!/bin/sh
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
LOGFILE="/proc/1/fd/1"
response=`curl -m 10 -X GET localhost:8080/health`
if [ $? == 0 ]; then
  if echo "$response" | /bin/grep -qE '"status":"UP"'; then
     echo "    `date +%x_%H:%M:%S:%3N`: CORPSOAPMgmt Service has passed the health Check for : $SIGNALINGCARDNAME" >>$LOGFILE 2>>$LOGFILE
     exit 0
  else
     echo "    `date +%x_%H:%M:%S:%3N`: CORPSOAPMgmt Service has failed the health Check for : $SIGNALINGCARDNAME" >>$LOGFILE 2>>$LOGFILE
     exit 2
  fi
else
  echo "    `date +%x_%H:%M:%S:%3N`: Failed to get the health status. Exiting..." >>$LOGFILE 2>>$LOGFILE
  exit 1
fi
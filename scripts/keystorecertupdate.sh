#! /bin/bash
#
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
. /etc/kodiakDG.conf
##script to update cert keystore file with the jvm CA certs

LOGS=/DGlogs/CORPSOAPMgmt.log

# shellcheck disable=SC2129
echo "$(date '+%Y-%m-%d %H:%M:%S')>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" >>$LOGS
echo "$(date '+%Y-%m-%d %H:%M:%S') RUNNING SCRIPT TO UPDATE THE KEYSTORE CERTS WITH JVM CERTS." >>$LOGS
echo "$(date '+%Y-%m-%d %H:%M:%S')>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>" >>$LOGS

KEYSTORE_FILE_PATH=/DG/activeRelease/dat/keystore/.keystore
KEYSTORE_PASSWORD=kodiak

##Is there any shell commands to get JAVA VM arguments , if not
## shellcheck disable=SC2162
#read -p "Please provide keystore file path :" KEYSTORE_FILE_PATH_TEMP
## shellcheck disable=SC2162
#read -p "Please provide keystore file password :" KEYSTORE_PASSWORD_TEMP
#
## shellcheck disable=SC2236
#if [ ! -z "$KEYSTORE_FILE_PATH_TEMP" ]; then
#  KEYSTORE_FILE_PATH="$KEYSTORE_FILE_PATH_TEMP"
#fi
#
## shellcheck disable=SC2236
#if [ ! -z "$KEYSTORE_PASSWORD_TEMP" ]; then
#  KEYSTORE_PASSWORD="$KEYSTORE_PASSWORD_TEMP"
#fi
#
##checking if keystore file exits
#if [ ! -f "$KEYSTORE_FILE_PATH" ]; then
#  echo "$FILE not exits in the provided path. stopping script certificate update."
#  exit 1
#fi

echo "$(date '+%Y-%m-%d %H:%M:%S')Running for keystore file path : $KEYSTORE_FILE_PATH" >>$LOGS

keytool -importkeystore -srckeystore /etc/pki/ca-trust/extracted/java/cacerts -srcstorepass changeit -deststorepass "$KEYSTORE_PASSWORD" -destkeystore "$KEYSTORE_FILE_PATH" -noprompt
STATUS=$?
if [ $STATUS == 0 ]; then
  echo "$(date '+%Y-%m-%d %H:%M:%S') ******* Script execution completed *******" >>$LOGS
  exit 0
else
  echo "$(date '+%Y-%m-%d %H:%M:%S') ******* Script execution failed *******" >>$LOGS
  exit 1
fi

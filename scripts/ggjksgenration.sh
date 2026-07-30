#! /bin/bash
#
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
PASS=msikodiak
GG_CERT_PATH=/DG/activeRelease/dat/ggcerts
ACTIVERELEASE_PATH=/DG/activeRelease/dat
SERVER_DN="CN=GridGainV1,OU=GG,O=MSIIDM.COM,L=BGLR,S=KN,C=IN"
getProperty()
{
    echo `cat $1 | grep -w $2 | cut -d'=' -f2`
}

COMMONCONFIG_FILE=$ACTIVERELEASE_PATH/CommonConfig.properties

GG_SSL_CERTIFICATE_TYPE=$(getProperty $COMMONCONFIG_FILE "GG_SSL_CERTIFICATE_TYPE")
echo "GG_SSL_CERTIFICATE_TYPE value is $GG_SSL_CERTIFICATE_TYPE"

if [ "$GG_SSL_CERTIFICATE_TYPE" == "3" ]
then
  echo "GG_SSL_CERTIFICATE_TYPE is 3, generating rhel idm certs"
  rm -rf $GG_CERT_PATH/ca.pem  $GG_CERT_PATH/client.jks  $GG_CERT_PATH/client.p12  $GG_CERT_PATH/client.pem $GG_CERT_PATH/truststore.jks
  keytool -genkey -keyalg RSA -alias ssl -deststorepass $PASS -keystore $GG_CERT_PATH/truststore.jks -noprompt -dname $SERVER_DN -storepass $PASS -keypass $PASS
  openssl x509 -in /etc/pki/tls/certs/ca-bundle.crt -out $GG_CERT_PATH/ca.pem
  keytool -delete -alias ssl -keystore $GG_CERT_PATH/truststore.jks -noprompt -keypass $PASS -deststorepass $PASS
  keytool -deststorepass $PASS -import -v -trustcacerts -alias CertificateAuthority -file $GG_CERT_PATH/ca.pem -keystore $GG_CERT_PATH/truststore.jks -noprompt
  openssl pkcs12 -export -out $GG_CERT_PATH/client.p12 -inkey /etc/vault.d/tls_certs/vault.kodiakptt.com.key -in /etc/vault.d/tls_certs/vault.kodiakptt.com.crt -certfile /etc/pki/tls/certs/ca-bundle.crt  -passout pass:$PASS
  openssl pkcs12 -in $GG_CERT_PATH/client.p12 -out $GG_CERT_PATH/client.pem -nodes -passin pass:$PASS
  keytool -importkeystore -srckeystore $GG_CERT_PATH/client.p12 -srcstoretype pkcs12 -destkeystore $GG_CERT_PATH/client.jks -deststoretype JKS -srcstorepass $PASS -deststorepass $PASS -noprompt
  keytool -deststorepass $PASS -import -alias ca -keystore $GG_CERT_PATH/client.jks -file $GG_CERT_PATH/ca.pem -noprompt
  chmod 777 $GG_CERT_PATH/truststore.jks
  chmod 777 $GG_CERT_PATH/client.jks
fi
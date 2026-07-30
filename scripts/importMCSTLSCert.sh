#! /bin/bash
#
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
LOGS=/DGlogs/mcsTLS.log
mkdir -p /DG/activeRelease/dat/mcscert/
keytool -delete -storepass kodiak -noprompt -alias mcskey -keystore /DG/activeRelease/dat/mcscert/.keystore
cat /etc/pki/tls/certs/ca-bundle.crt  /etc/pki/tls/certs/ca-bundle.trust.crt /etc/vault.d/tls_certs/vault.kodiakptt.com.crt /etc/vault.d/tls_certs/vault.kodiakptt.com.key  > /DGlogs/vault.crt
openssl pkcs12 -export -in /DGlogs/vault.crt -out /DG/activeRelease/dat/mcscert/.keystore -password pass:"kodiak"  -name mcskey
rm -rf /DGlogs/vault.crt
echo "TLS certificate imported successfully"  >>$LOGS

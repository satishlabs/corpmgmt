/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DELIMITER_COMMA;
import static com.kodiak.microservices.platform.common.util.KnMicroServiceUtil.getLocalServiceIP;

import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.microservices.platform.mailclient.smtpmail.KnSendMailService;
import com.kodiak.common.commdto.common.KnEmailConfigDTO;
import com.kodiak.common.commdto.request.KnMailHookInfoDTO;
import com.kodiak.common.commdto.response.KnMailHookRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnAlarmConstants;
import com.kodiak.microservices.platform.fault.util.KnAlarmUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.common.KnMailClientConstants;
import com.kodiak.microservices.platform.mailclient.common.KnMailClientException;
import com.kodiak.microservices.platform.mailclient.smtpmail.ISMTPMailIntf;
import com.kodiak.microservices.platform.mailclient.smtpmail.KnMailClientImpl;

public class KnEmailDispatcher {
	private static final KnLogger knLogger = KnLogger.getLogger(KnEmailDispatcher.class);
    //This is the retry count if sending email to cloud email server fails.
    private static final int SEND_CLOUD_EMAIL_RETRY_COUNT = 1;
    private static boolean CLOUD_EMAIL_SERVER_CLEAR_ALARM_RAISED = false;
    private static boolean CLOUD_EMAIL_SERVER_ALARM_RAISED = false;
    private static final String ALARM_SERVICE_NAME = "CloudEmailServer";
    private static final String CLOUND_SEND_EMAIL_STATUS_SUCCESS = "SUCCESS";
    private KnSendMailService sendMailService;

    public KnEmailDispatcher(){
        sendMailService = new KnSendMailService();
    }

    public boolean invokeCustEmailHook(String txnId, KnMailInfo mailInfo, String firstName, String lastName, String
            activationCode, String parentId, String subsClientType, String mdn) throws KnException {
        String methodName = "invokeCustEmailHook(String, mailInfo, String, String, String, String, String)";
        knLogger.debug( methodName, "Entry");
        boolean sendMilflag = false;
        KnMailHookInfoDTO hookIPDTO = new KnMailHookInfoDTO();
        hookIPDTO.setEmailAddress(mailInfo.getTo());
        hookIPDTO.setActivationCode(activationCode);
        hookIPDTO.setParentId(parentId);
        hookIPDTO.setClientType(subsClientType);
        hookIPDTO.setFirstName(firstName);
        hookIPDTO.setLastName(lastName);
        hookIPDTO.setMdn(mdn);
        hookIPDTO.setTxnId(txnId);
        hookIPDTO.setSubject(mailInfo.getSubject());
        KnMailHookRespDTO hookResp = sendMailService.sendMail(hookIPDTO);
        if (hookResp.getStatus() == 0) {
            sendMilflag = true;
        }
        knLogger.debug( methodName, "Exit - ", sendMilflag);
        return sendMilflag;
    }

    public boolean invokeSMTPClient(KnMailInfo mailInfo, KnEmailConfigDTO emailConfigDTO) throws KnMailClientException {
        String methodName = "invokeSMTPClient(String, mailInfo, String, String, String, String, String)";
        knLogger.info( methodName, "Entry point mailInfo - ", mailInfo, "emailConfigDTO", emailConfigDTO);
        boolean sendMilflag;
        try {
            String[] ccList = null;
            if (mailInfo.getCc() != null && !mailInfo.getCc().isEmpty()) {
                ccList = mailInfo.getCc().split(DELIMITER_COMMA);
            }
            String[] bccList = null;
            if (mailInfo.getBcc() != null && !mailInfo.getBcc().isEmpty()) {
                bccList = mailInfo.getBcc().split(DELIMITER_COMMA);
            }
            ISMTPMailIntf mailClient = KnMailClientImpl.getInstance(emailConfigDTO);
            mailClient.sendMail(mailInfo.getTo(), ccList, bccList, mailInfo.getSubject(), mailInfo.getBody(),
                    mailInfo.getFrom());
            sendMilflag = true;
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected exception occured while sending email", e.getMessage());
            throw new KnMailClientException("", "Unexpected exception occured while sending mail to kodiak smtp client", e);
        }
        return sendMilflag;
    }

    public boolean invokeCloudSMTPClient(KnMailInfo mailInfo, KnEmailConfigDTO emailConfigDTO) throws KnMailClientException {
        String methodName = "invokeSMTPClient(String, mailInfo, String, String, String, String, String)";
        knLogger.info(methodName, "Entry point mailInfo - ", mailInfo, "emailConfigDTO", emailConfigDTO);
        boolean sendMilflag = false;
        String status = null;
        String moInfo = KnMailClientConstants.QUOTES + ALARM_SERVICE_NAME + getLocalServiceIP() + KnMailClientConstants.QUOTES;
        try {
            ISMTPMailIntf mailClient = KnMailClientImpl.getInstance(emailConfigDTO);
            for (int retryCounter = 0; retryCounter <= SEND_CLOUD_EMAIL_RETRY_COUNT; retryCounter++) {
                knLogger.debug(methodName, "retryCounter - " + retryCounter);
                status = invokeCloudSMTPClient(mailInfo, mailClient);
                if (CLOUND_SEND_EMAIL_STATUS_SUCCESS.equals(status)) {
                    sendMilflag = true;
                    break;
                }
            }
            knLogger.debug(methodName, "CLOUD_EMAIL_SERVER_CLEAR_ALARM_RAISED " + CLOUD_EMAIL_SERVER_CLEAR_ALARM_RAISED);
            knLogger.debug(methodName, "CLOUD_EMAIL_SERVER_ALARM_RAISED " + CLOUD_EMAIL_SERVER_ALARM_RAISED);
            if(sendMilflag){
                if(!CLOUD_EMAIL_SERVER_CLEAR_ALARM_RAISED && CLOUD_EMAIL_SERVER_ALARM_RAISED){
                    CLOUD_EMAIL_SERVER_CLEAR_ALARM_RAISED = true;
                    CLOUD_EMAIL_SERVER_ALARM_RAISED = false;
                    knLogger.info(methodName, "Raising Clear Alarm for " + KnAlarmConstants.CLOUD_EMAIL_SERVER_NOT_REACHABLE);
                    KnAlarmUtil.getInstance().generateAlarm(KnAlarmConstants.CLOUD_EMAIL_SERVER_NOT_REACHABLE, KnAlarmConstants.SEVERITY_CLEAR,
                            KnMailClientConstants.WEBMANAGEDOBJECT_CLASSTYPE, moInfo);
                }
            }
            else if (KnMailClientConstants.SMTP_SERVER_IS_NOT_REACHABLE.equals(status)){
                if(!CLOUD_EMAIL_SERVER_ALARM_RAISED){
                    CLOUD_EMAIL_SERVER_ALARM_RAISED = true;
                    knLogger.error(methodName, "Raising Critical Alarm for " + KnAlarmConstants.CLOUD_EMAIL_SERVER_NOT_REACHABLE);
                    KnAlarmUtil.getInstance().generateAlarm(KnAlarmConstants.CLOUD_EMAIL_SERVER_NOT_REACHABLE, KnAlarmConstants.SEVERITY_CRITICAL,
                            KnMailClientConstants.WEBMANAGEDOBJECT_CLASSTYPE, moInfo);
                }
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected exception occured while sending email", e.getMessage());
            throw new KnMailClientException("", "Unexpected exception occured while sending mail to kodiak smtp client", e);
        }
        return sendMilflag;
    }

    private String invokeCloudSMTPClient(KnMailInfo mailInfo, ISMTPMailIntf mailClient) throws KnMailClientException{
        String methodName = "invokeCloudSMTPClient(KnMailInfo, ISMTPMailIntf)";
        knLogger.info(methodName, "Entry point mailInfo - ");
        String status;
        try {
            String[] ccList = null;
            if (mailInfo.getCc() != null && !mailInfo.getCc().isEmpty()) {
                ccList = mailInfo.getCc().split(DELIMITER_COMMA);
            }
            String[] bccList = null;
            if (mailInfo.getBcc() != null && !mailInfo.getBcc().isEmpty()) {
                bccList = mailInfo.getBcc().split(DELIMITER_COMMA);
            }
            mailClient.sendMail(mailInfo.getTo(), ccList, bccList, mailInfo.getSubject(), mailInfo.getBody(),
                    mailInfo.getFrom());
            status = CLOUND_SEND_EMAIL_STATUS_SUCCESS;
        } catch (KnMailClientException e) {
            knLogger.error(methodName, "KnMailClientException occured while sending email", e.getMessage());
            status = e.getErrorCode();
        } catch (Exception e){
            knLogger.error(methodName, "Unexpected exception occured while sending email", e.getMessage());
            status = e.getMessage();
        }
        return status;
    }
}

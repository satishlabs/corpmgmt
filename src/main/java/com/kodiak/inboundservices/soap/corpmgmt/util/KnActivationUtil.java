/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnActivationUtil.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Sanjiv Acharyya      Nov 29, 2011      7.2
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.util;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DOL_EMAIL_ACT_CODE_EXP_DAYS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DOL_EMAIL_ACT_CODE_EXP_TIME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DOL_EMAIL_ACT_TAG;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DOL_EMAIL_O_MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DOL_EMAIL_O_NAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TAG_ACTIVATION_CODE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TAG_ACTIVATION_CODE_EXP_DAYS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TAG_ACTIVATION_CODE_EXP_TIME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TAG_O_MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TAG_O_NAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.microservices.platform.common.emailadaptor.KnEmailConfigLoader;
import com.kodiak.microservices.platform.common.emailadaptor.KnEmailConst;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.inboundservices.soap.corpmgmt.dao.KnActivationDAO;
import com.kodiak.common.commdto.common.KnEmailConfigDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.common.KnMailClientException;
import com.kodiak.microservices.platform.mailclient.smtpmail.KnEmailDispatcher;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.FEATURE_ENABLED;

public class KnActivationUtil {
	private static final KnLogger knLogger = KnLogger.getLogger(KnActivationUtil.class);
    private KnActivationDAO activationDAO;
    public KnActivationUtil() {
        activationDAO = new KnActivationDAO();
    }

    public String generateActivationCode(String mdn) {
        String methodName = "generateActivationCode(mdn)";
        knLogger.info( methodName, "Entry point mdn - ", KnGDPRTemplate.mdn(mdn));
        GregorianCalendar calendar = new GregorianCalendar();
        long currentMilliSeconds = calendar.getTimeInMillis();
        String initialActCode = mdn.concat(":").concat(String.valueOf(currentMilliSeconds));
        knLogger.info( methodName, "initialActCode - ", initialActCode);
        String activationCode = null;
        try {
            activationCode = generateMD5(initialActCode);
        } catch (NoSuchAlgorithmException e) {
            knLogger.error( methodName, "NoSuchAlgorithmException Exception occured while generating MD5 - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
        } catch (UnsupportedEncodingException e) {
            knLogger.error( methodName, "UnsupportedEncodingException Exception occured while generating MD5 - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
        }
        knLogger.info( methodName, "Generated Activation Code - ", activationCode);
        return activationCode;
    }

    public KnMailInfo getMailInfo(int msgId) throws KnDAOException {
        String methodName = "getMailInfo(subscriberEmail, pttServerId)";
        knLogger.info( methodName, "Entry point mdn - ", msgId);
        KnMailInfo mailInfo = null;
        try {
            mailInfo = activationDAO.getMailInfo(msgId);
        } catch (KnDAOException e) {
            knLogger.error( methodName, "KnDAOException occured while getting mail info - ", e);
            throw e;
        }
        return mailInfo;
    }

    public String prepareEmailBody(String body, Map<String, String> paramTagValueMap) {
        String methodName = "prepareEmailBody(body, activationCode, vasKeyValidity, emailParamTagList)";
        knLogger.info( methodName, "Entry ");
        knLogger.debug( methodName, "Email Parameter Tag list received - ", paramTagValueMap);
        Collection<String> keyParams = paramTagValueMap.keySet();
        String properBody = body;
        for (String param : keyParams) {
            knLogger.debug( methodName, "param - ", param, ", value - ", paramTagValueMap.get(param));
            properBody = replaceParamWithValue(properBody, param, paramTagValueMap.get(param));
            knLogger.debug( methodName, "properBody - ", properBody);
        }
        /*// Remove $$ from the body string.
        properBody = properBody.replace("$$", "");*/
        knLogger.debug( methodName, "Returned properBody - ", properBody);
        return properBody;
    }

    public String prepareEmailSubject(String subject, Map<String, String> paramTagValueMap) {
        String methodName = "prepareEmailSubject(subject, activationCode, vasKeyValidity, emailParamTagList)";
        knLogger.info( methodName, "Entry point ");
        knLogger.debug( methodName, "Email Parameter Tag list received - ", paramTagValueMap);
        Collection<String> keyParams = paramTagValueMap.keySet();
        String properSubject = subject;
        for (String param : keyParams) {
            knLogger.debug( methodName, "param - ", param, ", value - ", paramTagValueMap.get(param));
            properSubject = replaceParamWithValue(properSubject, param, paramTagValueMap.get(param));
            knLogger.debug( methodName, "properBody - ", properSubject);
        }
        /*// Remove $$ from the body string.
        properBody = properBody.replace("$$", "");*/
        knLogger.debug( methodName, "Returned properBody - ", properSubject);
        return properSubject;
    }

    public Map<String, String> populateParamTagValue(Collection<String> emailParamTagList, String activationCode, String
            mdn, String name, long expiryTime) {
        String methodName = "populateParamTagValue(paramTagValueMap, emailParamTagList,activationCode,vasKeyValidity)";
        knLogger.info( methodName, "ENTRY, emailParamTagList -  ", emailParamTagList);
        Map<String, String> paramTagValueMap = new HashMap<String, String>();
        for (String paramTag : emailParamTagList) {
            if (paramTag.equalsIgnoreCase(EMAIL_TAG_ACTIVATION_CODE)) {
                paramTagValueMap.put(DOL_EMAIL_ACT_TAG, activationCode);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_ACTIVATION_CODE_EXP_DAYS)) {
                String expiryDay = generateExpiryTime(expiryTime);
                paramTagValueMap.put(DOL_EMAIL_ACT_CODE_EXP_DAYS, expiryDay);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_ACTIVATION_CODE_EXP_TIME)) {
                String expiryDay = generateExpiryTime(expiryTime);
                paramTagValueMap.put(DOL_EMAIL_ACT_CODE_EXP_TIME, expiryDay);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_O_MDN)) {
                paramTagValueMap.put(DOL_EMAIL_O_MDN, mdn);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_O_NAME)) {
                paramTagValueMap.put(DOL_EMAIL_O_NAME, name);
            }
        }
        return paramTagValueMap;
    }

    private String generateExpiryTime(long expiryTime) {
        String methodName = "generateExpiryDay(expiryTime)";
        knLogger.info( methodName, "ENTRY : expiryTime - ", expiryTime);
        Date date = new Date(expiryTime);
        Format ft = new SimpleDateFormat("dd MMMM yyyy HH:mm:ss a z");
        return ft.format(date).toString();
    }

    public String replaceParamWithValue(String str, String constant, String value) {
        String finalStr = "";
        if (null == str || str.trim().equals("")) {
            return finalStr;
        }
        if(null != value){
            finalStr = str.replaceAll(Pattern.quote(constant),Matcher.quoteReplacement(value));
        }
        return finalStr;
    }

    public boolean sendEmail(String txnId, KnMailInfo mailInfo,String firstName, String
            lastName, String activationCode, String parentId, String subsClientType, String mdn, int pamAccId) {
        String methodName = "sendEmail(String, mailInfo, KnPersisterTxn, String, String, String, String, int)";
        knLogger.info( methodName, "Entry point mailInfo - ", mailInfo);
        boolean sendEmailFlag;
        try {
        	HIERARCHY_TYPE hierarchyType= null;
			// setting the software package id
			SOFTWARE_PKG softwarePkg = SOFTWARE_PKG.POC_CORPORATE_SOAP;
            String oneMsgEnabledFlag = null;
			try {
				// fetching the hierarchy flag into the hierarchy enum
				hierarchyType = KnGeneralUtil.getHierarchyInterfaceType(softwarePkg);
			} catch (KnDAOException knDAOException) {
				knLogger.debug(methodName, "Software package hirarchy  retrival Interrupted", knDAOException);
			}
			knLogger.debug(methodName, "hierarchyType : ", hierarchyType);

            try {
                // fetching the oneMsgEnabledFlag flag into the hierarchy enum
                oneMsgEnabledFlag = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.ONE_MESSAGE_SERVICE_ENABLED);
            } catch (KnDAOException knDAOException) {
                knLogger.debug(methodName, "oneMsgEnabledFlag retrival Interrupted", knDAOException);
            }
            knLogger.debug(methodName, "oneMsgEnabledFlag : ", oneMsgEnabledFlag);
            boolean emailSmtpObvsFeatureEnabled = FEATURE_ENABLED.equals(KnCorpSoapPropConf.getInstance().getEmailSmtpObvsFlag());
            KnEmailConfigDTO emailConfigDTO;
            KnEmailDispatcher emailDispatcher = KnEmailDispatcher.getInstance();
            if(hierarchyType== HIERARCHY_TYPE.HIERARCHY){
                if (pamAccId == 0) {
                    knLogger.debug( methodName, "Custom is installed and subscriber is non PAM Subscriber so invoking custom hook");
                    //KnProcessInvokerImpl processInvoker = KnProcessInvokerImpl.getInstance(getProcessConfigXmlPath(), PROCESS_CONFIG_XML);
                    sendEmailFlag = emailDispatcher.invokeCustEmailHook(txnId, mailInfo, firstName, lastName, activationCode,
                            parentId, subsClientType, mdn);
                } else {
                    knLogger.debug( methodName, "Custom is installed and subscriber is PAM Subscriber so invoking cloud email framework");
                    int pamEmailAccId = KnGeneralUtil.getPamEmailAccId();
                    emailConfigDTO = getEMailParamConfig(pamEmailAccId);
                    if(emailSmtpObvsFeatureEnabled){
                        setHostAndPort(emailConfigDTO,KnCorpSoapPropConf.getInstance().getEmailSmtpObvsFqdn(),
                                String.valueOf(KnEmailConst.SMTP_PORT_25));
                    }
                    sendEmailFlag = emailDispatcher.invokeCloudSMTPClient(mailInfo, emailConfigDTO);
                }
            } else {
                knLogger.debug( methodName, "Custom is not installed so calling product SMTP client");
                knLogger.debug( methodName, "Sending mail here - ", mailInfo);
                emailConfigDTO = getEMailParamConfig(getDefaultEmailAccId());
                if(emailSmtpObvsFeatureEnabled){
                    setHostAndPort(emailConfigDTO,KnCorpSoapPropConf.getInstance().getEmailSmtpObvsFqdn(),
                            String.valueOf(KnEmailConst.SMTP_PORT_25));
                }
                knLogger.debug( methodName, "emailConfigDTO -> ", emailConfigDTO);
                knLogger.debug( methodName, "emailDispatcher - ", emailDispatcher);
                mailInfo.setMdn(mdn);
                mailInfo.setMsgType(KnConstants.MSG_TYPE.EMAIL);
                sendEmailFlag = emailDispatcher.mailAndSMSDispatch(mailInfo, emailConfigDTO);

            }
        } catch (KnMailClientException e) {
            knLogger.error( methodName, "Exception occured while sending email..", mailInfo);
            sendEmailFlag = false;
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected exception occured while sending email", e.getMessage());
            sendEmailFlag = false;
        }
        return sendEmailFlag;
    }

    private KnEmailConfigDTO getEMailParamConfig(int pamEmailAccId) throws KnDAOException {
        String methodName = "getEMailParamConfig(int)";
        KnEmailConfigDTO emailConfigDTO = null;
        try {
            emailConfigDTO = KnGeneralUtil.getEMailParamConfig(pamEmailAccId);
            knLogger.debug(methodName, "emailConfigDTO from GGCache/DB - ", emailConfigDTO);

            KnEmailConfigLoader knEmailConfigLoader = ApplicationContextProvider.getApplicationContext().getBean(KnEmailConfigLoader.class);
            KnEmailConfigDTO emailConfigObj = knEmailConfigLoader.getEmailConfigObj();

            emailConfigDTO.setSmtp_UserName(emailConfigObj.getSmtp_UserName());
            emailConfigDTO.setSmtp_Password(emailConfigObj.getSmtp_Password());
            knLogger.debug(methodName, " Fetched userName and PWD from Vault ", emailConfigDTO);
        } catch (Exception e) {
            knLogger.error(methodName, "Spring bean not available", e);
        }
        return emailConfigDTO;
    }

    public boolean sendEmail(KnMailInfo mailInfo,String mdn){
        String methodName = "sendEmail()";
        knLogger.info( methodName, "Entry point mailInfo - ", mailInfo);
        boolean sendEmailFlag;
        KnEmailConfigDTO emailConfigDTO;
        try{
            KnEmailDispatcher emailDispatcher = KnEmailDispatcher.getInstance();
            knLogger.debug( methodName, "Custom is not installed so calling product SMTP client");
            knLogger.debug( methodName, "Sending mail here - ", mailInfo);
            emailConfigDTO = getEMailParamConfig(getDefaultEmailAccId());
            knLogger.debug( methodName, "emailConfigDTO - ", emailConfigDTO);
            knLogger.debug( methodName, "emailDispatcher - ", emailDispatcher);
            mailInfo.setMdn(mdn);
            mailInfo.setMsgType(KnConstants.MSG_TYPE.EMAIL);
            sendEmailFlag = emailDispatcher.mailAndSMSDispatch(mailInfo, emailConfigDTO);
        } catch (KnMailClientException e) {
            knLogger.error( methodName, "Exception occured while sending email..", mailInfo);
            sendEmailFlag = false;
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected exception occured while sending email", e.getMessage());
            sendEmailFlag = false;
        }
        return sendEmailFlag;
    }

	private int getDefaultEmailAccId() {
		String methodName = "getDefaultEmailAccId()";
	    int defaultEmailAccId = 0;
		try {
			String accid = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnCorpServiceConstants.DEFAULT_EMAIL_ACCOUNT_ID);
			defaultEmailAccId = Integer.parseInt(accid);
			// }
		} catch (Exception e) {
			knLogger.error(methodName, "ERROR occured while retrieving default email account ID.. ");
		}
		return defaultEmailAccId;
	}

    private String convertToHex(byte[] data) {
        StringBuffer buf = new StringBuffer(50);
        for (int i = 0; i < data.length; i++) {
            int halfbyte = (data[i] >>> 4) & 0x0F;
            int two_halfs = 0;
            do {
                if ((0 <= halfbyte) && (halfbyte <= 9))
                    buf.append((char) ('0' + halfbyte));
                else
                    buf.append((char) ('a' + (halfbyte - 10)));
                halfbyte = data[i] & 0x0F;
            } while (two_halfs++ < 1);
        }
        return buf.toString();
    }

    public String generateMD5(String text) throws NoSuchAlgorithmException,
            UnsupportedEncodingException {
        MessageDigest md;
        md = MessageDigest.getInstance("MD5");
        byte[] md5hash = new byte[32];
        md.update(text.getBytes("UTF-8"), 0, text.length());
        md5hash = md.digest();
        return convertToHex(md5hash);
    }

    private void setHostAndPort(KnEmailConfigDTO emailConfigDTO,String host,String port)
    {
        emailConfigDTO.setSmtp_Host(host);
        emailConfigDTO.setSmtp_Port(port);
    }
}

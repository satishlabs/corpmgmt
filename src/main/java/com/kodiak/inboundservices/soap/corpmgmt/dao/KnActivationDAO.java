/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnActivationDAO.java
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
package com.kodiak.inboundservices.soap.corpmgmt.dao;

import java.io.UnsupportedEncodingException;
import java.sql.SQLException;

import com.kodiak.common.cache.ICache;
import com.kodiak.common.cache.KnCache;
import com.kodiak.common.cache.KnCacheKeys;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.ggcache.KnGGCache;
import com.kodiak.common.ggcache.dto.KnEmailTemplateInfoDTO;

import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.microservices.platform.logger.KnLogger;


public class KnActivationDAO {
	private static final KnLogger knLogger = KnLogger.getLogger(KnActivationDAO.class);

    public KnMailInfo getMailInfo(int msgId) throws KnDAOException {
        String methodName = "getMailInfo(int)";
        knLogger.info(methodName, "ENTRY :");
        KnMailInfo mailInfo = new KnMailInfo();
        KnEmailTemplateInfoDTO emailTemplateInfoDTO;
        try {
        	String nonEnglishFlag = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.NON_ENGLISH_EMAIL_TEMPLATE_FLAG);
        	knLogger.info(methodName, "nonEnglishFlag-" + nonEnglishFlag);

            KnCache cache = KnCache.getInstance();
            ICache cacheManager = cache.getCacheManager();
            emailTemplateInfoDTO = (KnEmailTemplateInfoDTO) cacheManager.get(KnCacheKeys.EMAIL_TEMPLATE_INFO + msgId);
            if (emailTemplateInfoDTO == null) {
                knLogger.info(methodName, " reading from GG ");
                emailTemplateInfoDTO = KnGGCache.emailTemplateInfoDAO.getMailInfo(msgId);
                cacheManager.add(KnCacheKeys.EMAIL_TEMPLATE_INFO + msgId, emailTemplateInfoDTO, KnConstants.CACHE_EXPIRY_TIME);
                knLogger.info(methodName, " fetched values from GG : " + emailTemplateInfoDTO);
            }
            mailInfo.setFrom(emailTemplateInfoDTO.getFromAddress());
            if (!KnGeneralUtil.isNullorEmpty(nonEnglishFlag) && KnConstants.FLAG_ENABLED.equals(nonEnglishFlag)) {
            	mailInfo.setSubject(decodeTemplateEscapes(KnGeneralUtil.decodeBase64(emailTemplateInfoDTO.getMsgSubject())));
		        mailInfo.setBody(decodeTemplateEscapes(KnGeneralUtil.decodeBase64(emailTemplateInfoDTO.getMsgBody())));
			} else {
				mailInfo.setSubject(decodeTemplateEscapes(emailTemplateInfoDTO.getMsgSubject()));
		        mailInfo.setBody(decodeTemplateEscapes(emailTemplateInfoDTO.getMsgBody()));
			}

        } catch (SQLException | UnsupportedEncodingException e) {
            knLogger.error(methodName, "SQLException occurred - ", e);
            throw KnDbUtil.processException(e, "Exception occurred ", "MICROSERVICES", "EMAIL_TAGS", null);
        }
        return mailInfo;
    }

    /**
     * Decodes GG/Oracle template escape tokens to their actual characters.
     * <ul>
     *   <li>{@code #012} → newline ({@code \n}, ASCII 10)</li>
     *   <li>{@code #011} → horizontal tab ({@code \t}, ASCII 9)</li>
     * </ul>
     */
    private String decodeTemplateEscapes(String template) {
        if (template == null) {
            return null;
        }
        return template.replace("#012", "\n").replace("#011", "\t");
    }
}

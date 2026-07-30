/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;

@Component
public class KnCorpCommonInfoUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpCommonInfoUtil.class);

    private final KnTTROCorpInfoDAO knTTROCorpInfoDAO;

    public KnCorpCommonInfoUtil(KnTTROCorpInfoDAO knTTROCorpInfoDAO) {
        this.knTTROCorpInfoDAO = knTTROCorpInfoDAO;
    }


    public static String replaceContactWithValue(String str, String constant, String value) {
        String finalStr = "";
        if (str == null || str.trim().equals("")) {
            return finalStr;
        }
        finalStr = str.replaceAll(constant, value);
        return finalStr;
    }

    public static String formCommaSeperatedQuesMarks(Collection<String> collectionStr) {
        StringBuffer buffer = new StringBuffer(200);
        for (String mdn : collectionStr) {
            buffer = buffer.append("?").append(",");
        }
        int indx = buffer.lastIndexOf(",");
        if (indx > 0) {
            buffer.deleteCharAt(indx);
        }
        return buffer.toString();
    }
    public static String decodeHexDeviceInfo(String hexDeviceInfo, int maxAttempts) {
        int attempt = 1;
        String hextStringValue = hexDeviceInfo;
        knLogger.debug("Hex Device Info--->", hexDeviceInfo, "Max Attempts--->", maxAttempts);
        do {
            if (!hexDeviceInfo.contains("{")) {
                hexDeviceInfo = hexToString(hexDeviceInfo);
                attempt++;
            } else {
                break;
            }
        } while (attempt < maxAttempts);

        if (attempt == maxAttempts && !hexDeviceInfo.contains("{")) {
            hexDeviceInfo = hextStringValue;
            knLogger.warn("Max decode attempts reached after " + maxAttempts + " attempts. Hex Device Info: " + hexDeviceInfo);
        }
        return hexDeviceInfo;
    }
    public static String hexToString(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            bytes[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // Wrapper methods for DAO calls with secondary connection
    public KnCorpProfileDTO getProfileDetails(int corpId, Connection secondaryConnection) throws SQLException, KnConnectionException, KnCorpDelegationException {
        knTTROCorpInfoDAO.setConnections(null,secondaryConnection);
        return knTTROCorpInfoDAO.getProfileDetails(corpId);
    }

    // Wrapper methods for DAO calls with secondary connection
    public KnSubsProfileDTO getSubsProfileDetails(String mdn, Connection secondaryConnection) throws SQLException, KnConnectionException, KnCorpDelegationException {
        knTTROCorpInfoDAO.setConnections(null,secondaryConnection);
        return knTTROCorpInfoDAO.getSubscriberProfile(mdn);
    }
}

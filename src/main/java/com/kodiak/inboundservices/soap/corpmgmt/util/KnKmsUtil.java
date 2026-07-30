/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.common.resources.KnAlarmConstants;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnUserTrkResponse;
import com.kodiak.microservices.platform.fault.util.KnAlarmUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.microservices.platform.mailclient.common.KnMailClientConstants;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.HtmlUtils;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.time.Instant;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT;
import static com.kodiak.microservices.platform.common.util.KnMicroServiceUtil.getLocalServiceIP;

/**
 * @author venkata sudhakar
 * Deleigator class That connectst to KMSWS and and gets user trk response from KMSWS for the input subscriber MDN
 */
public class KnKmsUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnKmsUtil.class);

    private String kmsWsFqdn = com.kodiak.common.util.KnXDMConfigLoader.getKmswsFqdn();

    public String getUserTrk(String subscriberMdn) throws KnCorpDelegationException {
        final String methodName = "getUserTrk(String)";

        String userTrkResponse = null;

        knLogger.info(methodName, "mdn - ", KnGDPRTemplate.mdn(subscriberMdn));

        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);

        String requestUrl = null;
        try {
            requestUrl = getKmsUrl(subscriberMdn, getKmsQueryFqdn());

            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(requestUrl)
                    .queryParam("transactionId", Instant.now().getNano());

            knLogger.debug(methodName, "Rest URL to KMS ", builder.toUriString());
            HttpEntity<?> entity = new HttpEntity<>(headers);

            knLogger.debug(methodName, "Making call to KMSWS for trk information");
            ResponseEntity<String> response = getRestTemplate().exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    entity,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                userTrkResponse = response.getBody();
                knLogger.debug(methodName, "recived TRK information - ", userTrkResponse);
            }
        } catch (ParseException e) {
            knLogger.error(methodName, "expection while parsing kms query fqdn from fqdn info");
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception while parsing fqdn info");
        } catch (ResourceAccessException e) {
            if(e.getCause() instanceof SocketTimeoutException){
                knLogger.error(methodName, "connection Timeout");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT, "Connection Timeout");
            }else {
                knLogger.error(methodName, "Request Timeout");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT, "Request Timeout");
            }
        } catch (HttpClientErrorException e) {
            knLogger.error(methodName, "HttpClientErrorException - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "http connection Exception");
        } catch (Exception e) {
            knLogger.error(methodName, "Exception while fetching trk information", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception while fetching trk info");
        }

        return userTrkResponse;
    }

    /**
     * Utility method to return userTrk get URL for KMSWS
     *
     * @param mdn
     * @param kmsWsFqdn
     * @return
     */
    private String getKmsUrl(String mdn, String kmsWsFqdn) {
        StringBuilder sb = new StringBuilder();
        sb.append(KnConstants.HTTP_SCHEME);
        sb.append(kmsWsFqdn);
        sb.append(KnConstants.COLON);
        sb.append(KnConstants.PORT);
        sb.append("/keymgmt/admin/v1/user/");
        sb.append(mdn);
        sb.append("/usertrk");
        return sb.toString();

    }

    /**
     * @param mailInfo
     * @param mdn
     * @param activationUtil
     * @return
     * @throws KnCorpDelegationException
     */
    public boolean sendTrkMaterialMail(KnMailInfo mailInfo, String mdn, KnActivationUtil activationUtil) throws KnCorpDelegationException {
        final String methodName = "sendTrkMaterialMail(mailInfo,mdn)";
        String sanitizedMdn = HtmlUtils.htmlEscape(mdn);
        knLogger.info(methodName, "Entry point mdn - ", KnGDPRTemplate.mdn(sanitizedMdn), " mailInfo :", mailInfo);
        boolean mailSendStatus = false;
        knLogger.debug(methodName, "Before call to Utill.");
        mailSendStatus = activationUtil.sendEmail(mailInfo, sanitizedMdn);
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_EMAIL_SENT);
        if (!mailSendStatus) {
            knLogger.debug(methodName, "sending mail failed: ");
            throw new KnCorpDelegationException(KnCorpServiceConstants.SENDING_MAIL_FAILURE,
                    "sending mail failed.");
        } else {
            KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_SUCC_EMAIL_SENT);
            knLogger.info(methodName, "Clearing the alarm:", KnMailClientConstants.SMTP_SERVER_IS_NOT_REACHABLE_ALARMCODE
                    , "KnAlarmConstants.SEVERITY_CLEAR :", KnAlarmConstants.SEVERITY_CLEAR);
            String moInfo = KnMailClientConstants.QUOTES + KnMailClientConstants.CORPORATE + getLocalServiceIP() + KnMailClientConstants.QUOTES;
            KnAlarmUtil.getInstance().generateAlarm(KnMailClientConstants.SMTP_SERVER_IS_NOT_REACHABLE_ALARMCODE, KnAlarmConstants.SEVERITY_CLEAR,
                    KnMailClientConstants.WEBMANAGEDOBJECT_CLASSTYPE, moInfo);
        }
        return mailSendStatus;
    }

    /**
     * Utility to fetch query fqdn from consul fqdn
     *
     * @return
     * @throws ParseException
     */
    private String getKmsQueryFqdn() throws ParseException {
        String methodName = "getKmsQueryFqdn()";
        knLogger.debug(methodName, "FQDN", kmsWsFqdn);
        String queryFqdn = null;
        JSONParser jsonParser = new JSONParser();
        Object object = jsonParser.parse(kmsWsFqdn);
        JSONArray arrayObj = (JSONArray) object;
        for (int i = 0; i < arrayObj.size(); i++) {
            JSONObject jsonObject = (JSONObject) arrayObj.get(i);
            queryFqdn = (String) jsonObject.get("query_fqdn");
        }

        knLogger.debug(methodName, "queryFqdn - ", queryFqdn);
        return queryFqdn;
    }

    /**
     * Utility to get restTemplate with connection timeout and readTimeout
     *
     * @return restTemplate
     */
    private RestTemplate getRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(15);
        requestFactory.setReadTimeout(10);
        restTemplate.setRequestFactory(requestFactory);
        return restTemplate;
    }

}

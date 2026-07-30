/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kodiak.common.commdto.common.KnIDMUserInfo;
import com.kodiak.common.commdto.common.KnXDMCorpUserDetailsRespDTO;
import com.kodiak.common.commdto.request.KnXDMSubsAliasDetailsReqDTO;
import com.kodiak.common.commdto.response.KnCorpSubsUserDetailsRespDTO;
import com.kodiak.common.commdto.response.KnXDMSubsAliasDetailsRespDTO;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpActivationService;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.Charset;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static com.kodiak.common.resources.KnConstants.*;

@Component
public class KnManageSyncUserProfileUtil {

    @Autowired
    KnCorpGeneralUtil knCorpGeneralUtil;

    private RestTemplate restTemplate;

    public KnManageSyncUserProfileUtil(){
        String methodName = "KnManageSyncUserProfileUtil()";
        knLogger.info(methodName, "Inside init() - ");
        RegistryBuilder<ConnectionSocketFactory> registryBuilder = RegistryBuilder.create();
        registryBuilder.register("http", PlainConnectionSocketFactory.getSocketFactory());
        registryBuilder.register("https", SSLConnectionSocketFactory.getSocketFactory());
        Registry<ConnectionSocketFactory> registry = registryBuilder.build();
        PoolingHttpClientConnectionManager httpConnectionManager = new PoolingHttpClientConnectionManager(registry);
        httpConnectionManager.setMaxTotal(100);
        httpConnectionManager.setDefaultMaxPerRoute(10);
        httpConnectionManager.closeExpired();
        httpConnectionManager.closeIdle(TimeValue.ofMilliseconds(900000));

        RequestConfig.Builder reqConfigBuilder = RequestConfig.custom();
        RequestConfig reqConfig = reqConfigBuilder.setCircularRedirectsAllowed(true).build();
        HttpClientBuilder httpClientBuilder = HttpClientBuilder.create().setConnectionManager(httpConnectionManager)
                .setDefaultRequestConfig(reqConfig);
        CloseableHttpClient httpClient = httpClientBuilder.setKeepAliveStrategy((response, context) -> {
            return TimeValue.ofDays(900000);
        }).build();

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofDays(5000))
                .setResponseTimeout(Timeout.ofDays(5000)) // Setting read timeout using response timeout
                .build();

        httpClient = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build();
        HttpComponentsClientHttpRequestFactory requestFactory1 = new HttpComponentsClientHttpRequestFactory(httpClient);
        restTemplate = new RestTemplate(requestFactory1);
    }

    private static final KnLogger knLogger = KnLogger.getLogger(KnManageSyncUserProfileUtil.class);
    public static final String ACCOUNT_STATUS = "accState";
    public static final String OIDC = "/oidc";
    public static final String CHANGE_SERVICE_AUTH_STATUS = "state?accstate=";


    private String idmUrlForOIDCMgmt(String url, String userName, String appId, String operationType, String value){
        String methodName = "idmUrlForOIDCMgmt(String, String, String, String, String)";
        knLogger.debug(methodName, "IDM URL ", "url - ", KnGDPRTemplate.mdnUriTemplate(url), "userName - ", KnGDPRTemplate.name(userName), "appId -", appId, "value -", value);
        StringBuilder resourceIdentifier = new StringBuilder();
        resourceIdentifier.append(HTTP_SCHEME)
                .append(url)
                .append(RESOURCE_IDENTIFIER)
                .append(appId).append(OIDC)
                .append(IDM_USER)
                .append(userName);
        if(operationType != null && !operationType.isEmpty()){
            resourceIdentifier.append(FORWARD_SLASH).append(operationType);
        }
        if(value != null){
            resourceIdentifier.append(value);
        }
        knLogger.debug(methodName, "IDM-OIDC URL ", KnGDPRTemplate.mdnUriTemplate(resourceIdentifier.toString()));
        return resourceIdentifier.toString();
    }

    private KnXDMSubsAliasDetailsRespDTO processIDMRequestForOIDCMgmt(String request, String url, HttpMethod method, Connection primaryConnection) {
        String methodName = "processIDMRequestForOIDCMgmt(String, String, HttpMethod)";
        knLogger.debug(methodName, "request -  ", request, "url - ", KnGDPRTemplate.mdnUriTemplate(url), "method - ", method);
        KnXDMSubsAliasDetailsRespDTO responseDto = new KnXDMSubsAliasDetailsRespDTO();
        ObjectMapper mapper = new ObjectMapper();
        ResponseEntity<String> response = null;
        List<MediaType> supportedMediaTypes = new ArrayList<MediaType>();
        supportedMediaTypes.add(new MediaType("application", "json", Charset.forName("UTF-8")));
        supportedMediaTypes.add(new MediaType("text", "plain", Charset.forName("UTF-8")));
        HttpHeaders requestHeaders = new HttpHeaders();
        supportedMediaTypes.add(MediaType.APPLICATION_OCTET_STREAM);
        requestHeaders.setAccept(supportedMediaTypes);
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<String>(request, requestHeaders);
        knLogger.debug(methodName, "DOCUMENT-REQUEST URL- ", KnGDPRTemplate.mdnUriTemplate(url),  "JSon Data ", request);
        try {
            Map<String, String> rtxConfig = knCorpGeneralUtil.retrieveDefProfileEnableOidc(primaryConnection);
            if(rtxConfig.get(ENABLE_OIDC) != null && Integer.parseInt(rtxConfig.get(ENABLE_OIDC)) == ENABLED){
                response = (ResponseEntity<String>) restTemplate.exchange(url, method, requestEntity, String.class);
                if (HttpStatus.SC_OK == response.getStatusCode().value() && response.getBody() != null) {
                    knLogger.debug(methodName, "response.getBody() - ", response.getBody());
                    responseDto = mapper.readValue(response.getBody(), KnXDMSubsAliasDetailsRespDTO.class);
                }
                int statusCode = response.getStatusCode().value();
                responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(statusCode));
            } else {
                if (!HttpMethod.GET.equals(method)) {
                    responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_OK));
                } else {
                    responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_NOT_FOUND));
                }
            }
            knLogger.debug(methodName, "Document Updated - ", responseDto);
        } catch (ResourceAccessException e) {
            responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_REQUEST_TIMEOUT));
            knLogger.error(methodName, "SocketTimeoutException - ", e, response);
        } catch (HttpServerErrorException exception) {
            knLogger.error(methodName, "HttpServerErrorException while operating on document", exception);
            if (exception.getStatusCode() != null && exception.getStatusCode().value() != 0) {
                responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(exception.getStatusCode().value()));
            } else {
                responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_INTERNAL_SERVER_ERROR));
            }
        } catch (HttpClientErrorException exception) {
            knLogger.error(methodName, "HttpClientErrorException while operating on document", exception);
            if (exception.getStatusCode() != null && exception.getStatusCode().value() != 0) {
                responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(exception.getStatusCode().value()));
            } else {
                responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_INTERNAL_SERVER_ERROR));
            }
        } catch (Exception exception) {
            knLogger.error(methodName, "Exception while operating on document", exception);
            responseDto.setStatusCode(org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_INTERNAL_SERVER_ERROR));
        }
        return responseDto;
    }

    public KnXDMSubsAliasDetailsRespDTO notifyIDMIntfForOIDCMgmt(KnXDMSubsAliasDetailsReqDTO idmJson, String appId, String url,
                                                                 String operationType, HttpMethod methodType, Connection primaryConnection) throws Exception {
        final String methodName = "notifyIDMIntfForOIDCMgmt(KnXDMSubsAliasDetailsReqDTO, String, String, HttpMethod)";
        Map<String, String> attributes = idmJson.getAttributes();
        String serviceAuthStatus = null;
        if(attributes != null) {
            serviceAuthStatus = attributes.get(ACCOUNT_STATUS);
        }
        KnXDMSubsAliasDetailsRespDTO response = null;
        String URL = idmUrlForOIDCMgmt(url, idmJson.getUserid(), appId, operationType, serviceAuthStatus);
        if(CHANGE_SERVICE_AUTH_STATUS.equals(operationType)) idmJson = null; // No need to send body, so making explictly null.
        knLogger.debug(methodName, "Create URL -  ", KnGDPRTemplate.mdnUriTemplate(URL));
        if((HttpMethod.PUT.equals(methodType) || HttpMethod.POST.equals(methodType)) && idmJson != null){
            response = processIDMRequestForOIDCMgmt(new ObjectMapper().writeValueAsString(idmJson), URL, methodType,primaryConnection);
        } else {
            response = processIDMRequestForOIDCMgmt(null, URL, methodType,primaryConnection);
        }
        knLogger.debug(methodName, "IDM Response -  ", response);
        populateResponse(response);
        return response;
    }

    private String encodeBase64(String decodedStr) {
        String methodName = "encodeBase64(String)";
        String encodedStr = "";
        try {
            if (decodedStr != null && !decodedStr.trim().equals("")) {
                String temp = decodedStr.trim();
                byte[] strInBytes = temp.getBytes();

                byte[] encodedBytes = Base64.getEncoder().encode(strInBytes);
                encodedStr = new String(encodedBytes);
                knLogger.debug(methodName, " base64 encodeing userId - ", encodedStr);
            }
        } catch (Exception e) {
            encodedStr = "INVALID-" + decodedStr.toUpperCase();
            knLogger.debug(methodName, " base64 decoding failed for String - ", decodedStr, e);
        }
        return encodedStr.trim();
    }

    private String idmUrl(String url, String userId, String operationType){
        String methodName = "idmUrl(String)";
        knLogger.debug(methodName, "IDM URL ", "url - ", KnGDPRTemplate.mdnUriTemplate(url), "userId - ", userId);
        String base64UserId = encodeBase64(userId);
        StringBuilder resourceIdentifier = new StringBuilder();
        resourceIdentifier.append(HTTP_SCHEME)
                .append(url)
                .append(RESOURCE_IDENTIFIER)
                .append(DISPATCH_APP_ID)
                .append(IDM_USER)
                .append(base64UserId);
        if(operationType != null && !operationType.isEmpty()){
            resourceIdentifier.append(FORWARD_SLASH).append(operationType);
        }
        knLogger.debug(methodName, "IDM URL ", resourceIdentifier.toString());
        return resourceIdentifier.toString();
    }

    private KnCorpSubsUserDetailsRespDTO processIDMRequest(String request, String url, HttpMethod method) {
        String methodName = "processIDMRequest(String, String, HttpMethod)";
        knLogger.debug(methodName, "request -  ", request, "url - ", KnGDPRTemplate.mdnUriTemplate(url), "method - ", method);
        KnCorpSubsUserDetailsRespDTO responseDto = new KnCorpSubsUserDetailsRespDTO();
        ObjectMapper mapper = new ObjectMapper();
        ResponseEntity<String> response = null;
        List<MediaType> supportedMediaTypes = new ArrayList<>();
        supportedMediaTypes.add(new MediaType("application", "json", Charset.forName("UTF-8")));
        supportedMediaTypes.add(new MediaType("text", "plain", Charset.forName("UTF-8")));
        HttpHeaders requestHeaders = new HttpHeaders();
        supportedMediaTypes.add(MediaType.APPLICATION_OCTET_STREAM);
        requestHeaders.setAccept(supportedMediaTypes);
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<String>(request, requestHeaders);
        knLogger.debug(methodName, "DOCUMENT-REQUEST URL- ", KnGDPRTemplate.mdnUriTemplate(url),  "JSon Data ", request);
        try {
            response = (ResponseEntity<String>) restTemplate.exchange(url, method, requestEntity, String.class);
            if (response.getBody() != null) {
                knLogger.debug(methodName, "response.getBody() - ", response.getBody());
                responseDto = mapper.readValue(response.getBody(), KnCorpSubsUserDetailsRespDTO.class);
            }
            responseDto.setStatusCode(response.getStatusCode().value());
            knLogger.debug(methodName, "Document Updated - ", responseDto);
        } catch (ResourceAccessException e) {
            responseDto.setStatusCode(HttpStatus.SC_REQUEST_TIMEOUT);
            knLogger.error(methodName, "SocketTimeoutException - ", e, response);
        } catch (HttpClientErrorException e) {
            responseDto.setStatusCode(e.getStatusCode().value());
            knLogger.warn(methodName, "HttpClientErrorException - ", e, "Response", response);
        } catch (Exception exception) {
            knLogger.error(methodName, "Exception while operating on document", exception);
            responseDto.setStatusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
        }
        return responseDto;
    }

    public KnCorpSubsUserDetailsRespDTO notifyIDMIntf(KnXDMCorpUserDetailsRespDTO idmJson, String url, String operationType, HttpMethod methodType) throws Exception {
        final String methodName = "notifyIDMIntf(KnIDMSubscriberDTO, String, String, HttpMethod)";
        KnCorpSubsUserDetailsRespDTO response = null;
        String URL = idmUrl(url, idmJson.getUserId(), operationType);
        String base64UserId = null;
        KnXDMCorpUserDetailsRespDTO subscriberDTO = null;
        knLogger.debug(methodName, "Create URL -  ", KnGDPRTemplate.mdnUriTemplate(URL));
        if(HttpMethod.POST.equals(methodType)){
            base64UserId = encodeBase64(idmJson.getUserId());
            subscriberDTO = new KnXDMCorpUserDetailsRespDTO();
            subscriberDTO.setEmail(base64UserId);
            response = processIDMRequest(new ObjectMapper().writeValueAsString(subscriberDTO), URL, methodType);
        } else {
            response = processIDMRequest(null, URL, methodType);
        }
        knLogger.debug(methodName, "IDM Response -  ", response);
        populateResponse(response);
        return response;
    }

    private void populateResponse(KnCorpSubsUserDetailsRespDTO responseDto) {
        final String methodName = "populateResponse(KnXDMCorpUserDetailsRespDTO)";
        int statusCode = responseDto.getStatusCode();
        if (statusCode == HttpStatus.SC_CREATED || statusCode == HttpStatus.SC_OK
                || statusCode == HttpStatus.SC_NOT_FOUND) {
            responseDto.setStatus(SUCCESS);
        } else {
            responseDto.setStatus(FAILURE);
        }
        knLogger.debug(methodName, "Response - ", responseDto);
    }

    private void populateResponse(KnXDMSubsAliasDetailsRespDTO responseDto) {
        final String methodName = "populateResponse(KnXDMSubsAliasDetailsRespDTO)";
       /* if (responseDto.getStatusCode().getStatusCodeValue() == HttpStatus.SC_CREATED ||
                responseDto.getStatusCode().getStatusCodeValue() == HttpStatus.SC_OK ||
                responseDto.getStatusCode().getStatusCodeValue() == HttpStatus.SC_NOT_FOUND)*/
        if (responseDto.getStatusCode() == org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_CREATED) ||
                responseDto.getStatusCode() == org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_OK) ||
                responseDto.getStatusCode() == org.springframework.http.HttpStatus.valueOf(HttpStatus.SC_NOT_FOUND)) {
            responseDto.setStatus(SUCCESS);
        } else {
            responseDto.setStatus(FAILURE);
        }
        knLogger.debug(methodName, "Response - ", responseDto);
    }

}

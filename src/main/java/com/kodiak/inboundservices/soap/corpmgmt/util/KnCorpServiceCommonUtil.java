/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpServiceCommonUtil.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        29-12-2010      7.0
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.commdto.common.KnHeaderParam;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMdnPerm;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnModifyUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.sendmail.beans.KnHeader;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnFailureBean;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubErrorCode;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUserProfileFS;


public class KnCorpServiceCommonUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpServiceCommonUtil.class);

    private static final String CLASS = KnCorpServiceCommonUtil.class.getName();

    /**
     * This method checks if the String passed to the method is Null or empty
     *
     * @param value String
     * @return result boolean
     */
    public static boolean isNullOrEmpty(String value) {
        String methodName = "isNullOrEmpty(String)";
        knLogger.debug(methodName, "Entry point");
        boolean result = KnCorpServiceConstants.FALSE;
        if (null == value) {
            result = KnCorpServiceConstants.TRUE;
            knLogger.debug(methodName, "String is Null");
        } else if (KnCorpServiceConstants.EMPTY_STRING.equalsIgnoreCase(value.trim())) {
            result = KnCorpServiceConstants.TRUE;
            knLogger.debug(methodName, "String is Empty");
        }
        return result;
    }

    /**
     * This method checks if the String passed to the method is Null or empty
     *
     * @param value String
     * @return result boolean
     */
    public static boolean isObjectNull(Object value) {
        String methodName = "isObjectNull(Object)";
        knLogger.debug(methodName, "Entry point");
        knLogger.debug(methodName, "Object Recieved", value);
        boolean result = KnCorpServiceConstants.FALSE;
        if (null == value) {
            result = KnCorpServiceConstants.TRUE;
            knLogger.debug(methodName, "Object is Null");
        }
        knLogger.debug(methodName, "Exit Point.Object is Null - ", result);
        return result;
    }

    /**
     * This method checks if the String passed to the method is empty
     *
     * @param value String
     * @return result boolean
     */
    public static boolean isEmpty(String value) {
        String methodName = "isEmpty(String)";
        knLogger.debug(methodName, "Entry point");
        boolean result = KnCorpServiceConstants.FALSE;
        if (KnCorpServiceConstants.EMPTY_STRING.equalsIgnoreCase(value.trim())) {
            result = KnCorpServiceConstants.TRUE;
            knLogger.debug(methodName, "String is Empty");
        }
        return result;
    }

    /**
     * This method splits the string based on the delimiter passed
     *
     * @param actualStr
     * @param delimiter
     * @return String array of the splitted string
     */
    public static String[] splitStr(String actualStr, String delimiter) {
        final String methodName = "splitStr(String ,String )";
        knLogger.debug(methodName, "Entry Point.");
        String[] str = new String[2];
        if (!isNullOrEmpty(actualStr)) {
            str = actualStr.split(delimiter);
        }
        knLogger.debug(methodName, "Exit Point.Response sent is : ", str);
        return str;
    }

    /**
     * This method will be used to determine duplicates string prersent in request
     *
     * @param arr -String array to check duplicates
     */
    public static Collection<String> findDuplicates(String[] arr) {
        final String methodName = "findDuplicates(String[])";
        Collection<String> uniqueStr = new HashSet<String>();
        Collection<String> duplicateStr = new HashSet<String>();
        if (arr != null && arr.length > 0) {
            for (String str : arr) {
                if (str != null) {
                    if (uniqueStr.contains(str)) {
                        //System.out.println("Duplicate string found at index " + str);
                        duplicateStr.add(str);
                    } else {
                        uniqueStr.add(str);
                    }
                }
            }
        }
        knLogger.debug(methodName, "Exit Point.Duplicate present.Duplicate id Returned - ", duplicateStr);
        return duplicateStr;
    }


    /**
     * This method will be used to find duplicates present in the contacts list passed
     *
     * @param contacts -List of KnContacts having the contact details
     * @return duplicate Contacts found in the contact List passed in requet
     */
    public static Collection<String> findContactDuplicates(KnContact[] contacts) {
        final String methodName = "findDuplicates(String[])";
        knLogger.debug(methodName, "Entry Point.");
        String[] arr = null;
        if (null != contacts && contacts.length > 0) {
            arr = new String[contacts.length];
            int i = 0;
            for (KnContact contact : contacts) {
                knLogger.debug(methodName, "Contact Details passed - ", contact);
                arr[i++] = (contact.getMdn());
            }
        }
        return findDuplicates(arr);
    }

    /**
     * This method is used to normalise the List of MDNS passed in the request
     *
     * @param mdnList -List of Mdns to be normalised
     * @return Collection -of Normalised MDNS
     */
    public static Collection<Map<String, String>> normaliseMdnList(String[] mdnList, KnNormalizeImpl normalizer, Boolean mdnAsAliasEntity) {
        final String methodName = "normaliseMdnList(String[])";
        knLogger.debug(methodName, "Entry Point.");
        knLogger.debug(methodName, "mdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList));
        // INormalizeIntf normalize = null;
        List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
        int i = 0;
        for (String mdn : mdnList) {
            knLogger.debug(methodName, "mdnList - ", KnGDPRTemplate.mdnArray(mdnList));
            Map<String, String> mdnMap = new HashMap<String, String>();
            String normalisedMdn = null;
            try {
                normalisedMdn = normalizer.normalizeMdn(mdn);
            } catch (KnNormException e) {
                e.printStackTrace();  //To change body of catch statement use File | Settings | File Templates.
            }
            if (!mdnAsAliasEntity) {
                mdnMap.put(KnCorpServiceConstants.MDN, normalisedMdn);
            } else {
                mdnMap.put(KnCorpServiceConstants.ALIAS_MDN, normalisedMdn);
            }
            mdnList[i++] = normalisedMdn;
            normaliseMdnList.add(mdnMap);
        }
        knLogger.debug(methodName, "Exit Point.Response sent is : ", normaliseMdnList);
        return normaliseMdnList;
    }


    /**
     * This method forms the object in a format that it can directly validated by the validation framework
     * present in the application
     *
     * @param idList -List of ids to form map for validation framework
     * @return Collection - map which has id and values in it to be validated
     */
    public static Collection<Map<String, String>> formIdListForValidation(String[] idList) {
        final String methodName = "formIdListForValidation(String[])";
        knLogger.debug(methodName, "Entry Point.");
        List<Map<String, String>> idMapList = new ArrayList<Map<String, String>>();
        for (String id : idList) {
            Map<String, String> idMap = new HashMap<String, String>();
            idMap.put(KnCorpServiceConstants.SUBLIST_ID, id);
            idMapList.add(idMap);
        }
        knLogger.debug(methodName, "Exit Point.Response sent is : ", idMapList);
        return idMapList;
    }

    public static Collection<Map<String, String>> formIdListForValidation(String[] idList, String attribute) {
        final String methodName = "formIdListForValidation(String[])";
        knLogger.debug(methodName, "Entry Point.");
        List<Map<String, String>> idMapList = new ArrayList<Map<String, String>>();
        for (String id : idList) {
            Map<String, String> idMap = new HashMap<String, String>();
            idMap.put(attribute, id);
            idMapList.add(idMap);
        }
        knLogger.debug(methodName, "Exit Point.Response sent is : ", idMapList);
        return idMapList;
    }

    /**
     * This method forms the object in a format that it can directly validated by the validation framework
     * present in the application
     *
     * @param contactList -List of members to form map for validation framework
     * @return Collection - map which has members and values in it to be validated
     */
    public static Collection<Map<String, String>> formGroupMemberListForValidation(KnContact[] contactList) {
        final String methodName = "formGroupMemberListForValidation(KnContact[])";
        knLogger.debug(methodName, "Entry Point.");
        List<Map<String, String>> idMapList = new ArrayList<Map<String, String>>();
        Map<String, String> idMap = new HashMap<String, String>();
        for (KnContact contact : contactList) {
            idMap.put(KnCorpServiceConstants.SUBSCRIBER_MDN, contact.getMdn());
            if (!isNullOrEmpty(contact.getDisplayName())) {
                idMap.put(KnCorpServiceConstants.DISPLAY_NAME, contact.getDisplayName());
            }
            /* if (!isNullOrEmpty(contact.getSubscriberType())) {
                idMap.put(KnCorpServiceConstants.CONTACT_TYPE, contact.getSubscriberType());
            }
            if (!isNullOrEmpty(contact.getServiceAuthStatus())) {
                idMap.put(KnCorpServiceConstants.SERVICE_AUTH_STATUS, contact.getServiceAuthStatus());
            }*/
            idMapList.add(idMap);
        }
        knLogger.debug(methodName, "Exit Point.Response sent is : ", idMapList);
        return idMapList;
    }


    public static void setServiceError(KnCorpValidationException ive, KnCorpServiceError errorMapper, KnCorpServiceSubError subErrorMapper,
                                       KnStatusInfo statusInfo, Collection<KnFailure> failureCollection) {
        String methodName = "setServiceError(KnCorpValidationException, KnServiceError, KnStatusInfo)";
        knLogger.debug(methodName, "Entry Point :");
        knLogger.debug(methodName, "ive :", ive);
        knLogger.debug(methodName, "subErrorMapper :", subErrorMapper);
        knLogger.debug(methodName, "errorMapper :", errorMapper);
        knLogger.debug(methodName, "failureCollection :", failureCollection);
        String errorCode = ive.getErrorCode();
        knLogger.debug(methodName, "errorCode :", errorCode);
        KnServiceErrorCode errorBean = errorMapper.getMappedError(errorCode);
        knLogger.debug(methodName, "errorBean :", errorBean);
        Map<String, KnFailureBean> subErrorMap = ive.getErrorMap();
        KnDetails details = new KnDetails();
        int j = 0;

        if (!KnCorpServiceCommonUtil.isObjectNull(failureCollection) && !failureCollection.isEmpty()) {
            j = failureCollection.size();
        }
        KnFailure[] failureList = new KnFailure[j + subErrorMap.size()];
        int i = 0;
        for (String key : subErrorMap.keySet()) {
            knLogger.debug(methodName, "key :", key);
            KnSubErrorCode subErrorCode = subErrorMapper.getMappedError("INVALID_" + key);
            knLogger.debug(methodName, "subErrorCode :", subErrorCode);
            KnFailureBean failureBean = subErrorMap.get(key);
            knLogger.debug(methodName, "failureBean from wrapper level:", failureBean);
            Set<String> values = failureBean.getValues();
            StringBuffer value = new StringBuffer(50);
            if (!isObjectNull(values) && !values.isEmpty() && values.size() > 0) {
                for (String value1 : values) {
                    value = value.append(value1).append(",");
                }
            }
            knLogger.debug(methodName, "values for whih error has occured:", value);
            KnFailure failure = new KnFailure();
            failure.setAttribute(failureBean.getAttribute());
            failure.setValue(value.substring(0, value.lastIndexOf(",")));
            failure.setMsg(subErrorCode.getErrorMsg());
            failure.setFcode(subErrorCode.getFCode());
            failureList[i++] = failure;
            knLogger.debug(methodName, "failure :", failure);
        }
        if (!KnCorpServiceCommonUtil.isObjectNull(failureCollection) && !failureCollection.isEmpty()) {
            for (KnFailure failure : failureCollection) {
                failureList[i++] = failure;
            }
        }
        details.setDetail(failureList);
        statusInfo.setDetails(details);
        statusInfo.setMessage(errorBean.getErrorMsg());
        statusInfo.setCode(removeLabelFrom(errorBean.getServiceErrorCode(), KnCorpServiceConstants.ERROR_LABEL));
        knLogger.info(methodName, "statusInfo :", statusInfo);
        for (KnFailure failure : statusInfo.getDetails().getDetail()) {
            knLogger.debug(methodName, "Failure :", failure);
        }
    }

    public static void setServiceError(String errorCode, KnStatusInfo resp, KnCorpServiceError errorMapper) {
        if (errorCode == null || errorCode.isEmpty()) {
            errorCode = ERROR_CODE_INTERNAL_SERVER_ERROR;
        }
        KnServiceErrorCode error = errorMapper.getMappedError(errorCode);
        if (error == null) {
            knLogger.warn("setServiceError", "No error mapping found for error code: ", errorCode, " - falling back to internal server error");
            error = errorMapper.getMappedError(ERROR_CODE_INTERNAL_SERVER_ERROR);
        }
        resp.setCode(error.getServiceErrorCode());
        resp.setMessage(error.getErrorMsg());
    }

    public static String removeLabelFrom(String str, String label) {
        String methodName = "removeLabelFrom(String , String)";
        knLogger.debug(methodName, "Entry Point :");
        knLogger.debug(methodName, "str : ", str);
        knLogger.debug(methodName, "label : ", label);
        if (!isNullOrEmpty(str)) {
            str = str.replaceFirst(label, KnCorpServiceConstants.EMPTY_STR);
            knLogger.debug(methodName, "str returned after replacing  : ", str);
        }
        knLogger.debug(methodName, "Exit Point :");
        return str;
    }


    public static KnFailure formSubErrorForIds(String attributeName, KnCorpServiceSubError subErrorMapper
            , Collection<String> duplicateIds) {
        final String methodName = "formSubErrorForIds(String, KnCorpServiceSubError, Collection<String>";
        knLogger.debug(methodName, "Entry Point :");
        knLogger.debug(methodName, "AttributeName : ", attributeName);
        knLogger.debug(methodName, "duplicateIds : ", duplicateIds);
        knLogger.debug(methodName, "subErrorMapper : ", subErrorMapper);
        String idList = "";
        if (!isObjectNull(duplicateIds) && !duplicateIds.isEmpty()) {
            knLogger.debug(methodName, "duplicateIds is  : ", duplicateIds);
            for (String str : duplicateIds) {
                knLogger.debug(methodName, "str is  : ", str);
                if (null != str) {
                    idList = idList.concat(str).concat(", ");
                } else {
                    idList = idList.concat(KnCorpServiceConstants.NULL).concat(", ");
                }
                knLogger.debug(methodName, "idList so far is  : ", idList);
            }
            int index = idList.lastIndexOf(", ");
            idList = idList.substring(0, index);
            knLogger.debug(methodName, "Final idlist passed is  : ", idList);
        }

        knLogger.debug(methodName, "FAilure Error set up");
        KnFailure failure = new KnFailure();
        failure.setValue(idList);
        KnSubErrorCode subErrorCode = subErrorMapper.getMappedError(attributeName);
        knLogger.debug(methodName, "subErrorCode for the attribute - ", attributeName, " ,is - "
                + subErrorCode);
        failure.setAttribute(subErrorCode.getAttribute());
        failure.setMsg(subErrorCode.getErrorMsg());
        failure.setFcode(subErrorCode.getFCode());
        knLogger.debug(methodName, "Exit Point :");
        return failure;
    }


    public static void formInputValidationErrorStatusInfo(KnCorpServiceError errorMapper, KnStatusInfo statusInfo) {
        final String methodName = "formInputValidationErrorStatusInfo(KnCorpServiceError, KnStatusInfo";
        knLogger.debug(methodName, "Entry Point");
        KnServiceErrorCode serviceErrorCode = errorMapper.getMappedError(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT);
        statusInfo.setMessage(serviceErrorCode.getErrorMsg());
        statusInfo.setCode(removeLabelFrom(serviceErrorCode.getServiceErrorCode(), KnCorpServiceConstants.ERROR_LABEL));
        knLogger.debug(methodName, "Exit Point : - ", statusInfo);
    }


    public static void setFailureListInStatus(KnStatusInfo statusInfo, Collection<KnFailure> failureList) {
        String methodName = "setFailureListInStatus(KnStatusInfo, Collection<KnFailure>)";
        knLogger.debug(methodName, "Entry Point.");
        KnFailure[] finalFailureList = new KnFailure[failureList.size()];
        int i = 0;
        for (KnFailure failure : failureList) {
            finalFailureList[i++] = failure;
        }
        KnDetails details = new KnDetails();
        details.setDetail(finalFailureList);
        statusInfo.setDetails(details);
        for (KnFailure failure : statusInfo.getDetails().getDetail()) {
            knLogger.debug(methodName, "Failure :", failure);
        }
        knLogger.debug(methodName, "Exit Point Finally: - ", statusInfo);
    }

    public static void checkDupilcateBetweenList(String attributeName, Collection<KnFailure> failureList,
                                                 KnCorpServiceSubError subErrorMapper, Collection<String[]> strArrList) {

        String methodName = "checkDupilcateBetweenList(String, Collection<KnFailure>, KnCorpServiceSubError, Collection<String[]>)";
        knLogger.debug(methodName, "Entry Point :");

        Collection<String> list = new ArrayList<String>();
        if (!isObjectNull(strArrList) && strArrList.size() > 0) {
            for (String[] strArr : strArrList) {
                if (!isObjectNull(strArr) && strArr.length > 0) {
                    knLogger.debug(methodName, "List Recieved : ", strArr);
                    List<String> tempList = Arrays.asList(strArr);
                    knLogger.debug(methodName, "tempList List Formed : ", tempList);
                    Set<String> tempSet = new HashSet<String>(tempList);
                    knLogger.debug(methodName, "Unique List : ", tempSet);
                    list.addAll(tempSet);
                    knLogger.debug(methodName, "CompleteList List Formed : ", list);
                }
            }
        }
        Set<String> set = new HashSet<String>();
        set.addAll(list);

        if (list.size() != set.size()) {
            knLogger.debug(methodName, "List  and Set sizes differ : ", list.size(), ", ", set.size());
            knLogger.debug(methodName, "List - ", list);
            knLogger.debug(methodName, "Set - ", set);
            String[] duplicateStrArray = convertListToSTringArray(list);
            Collection<String> duplicateStr = findDuplicates(duplicateStrArray);
            KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, duplicateStr);
            knLogger.debug(methodName, "failure in Duplicates accross list - ", failure);
            failureList.add(failure);
        }
        knLogger.info(methodName, "Exit Point :");
    }


    public static void checkStrExistsInList(String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper, String str, Collection<String[]> strArrList) {
        String methodName = "checkStrExistsInList(String, Collection<KnFailure>, KnCorpServiceSubError, String, Collection<String[]>)";
        knLogger.debug(methodName, "Entry Point :");
        knLogger.debug(methodName, "Str : ", str);
        knLogger.debug(methodName, "Str Array List:", strArrList);
        if (!isObjectNull(strArrList) && strArrList.size() > 0) {
            for (String[] strArr : strArrList) {
                if (!isObjectNull(strArr) && strArr.length > 0) {
                    knLogger.debug(methodName, "In loop strArr - ", strArr);
                    List<String> tempList = Arrays.asList(strArr);
                    knLogger.debug(methodName, "In loop tempList - ", tempList);
                    if (tempList.contains(str)) {
                        knLogger.debug(methodName, "Data found - ", tempList);
                        KnFailure failure = new KnFailure();
                        KnSubErrorCode subError = subErrorMapper.getMappedError(attributeName);
                        failure.setAttribute(subError.getAttribute());
                        failure.setFcode(subError.getFCode());
                        failure.setValue(str);
                        failure.setMsg(subError.getErrorMsg());
                        failureList.add(failure);
                        knLogger.debug(methodName, "Exit Point. As the existence of str found in list.");
                        break;
                    }
                }
            }
        }
        knLogger.debug(methodName, "Exit Point :");
    }

    public static String[] convertListToSTringArray(Collection<String> strList) {
        String methodName = "convertListToSTringArray(Collection<String>)";
        knLogger.debug(methodName, "Entry Point :");
        String[] duplicateStrArr = new String[strList.size()];
        int i = 0;
        for (String str : strList) {
            duplicateStrArr[i++] = str;
        }
        knLogger.debug(methodName, "Exit Point :");
        return duplicateStrArr;
    }


    public static String[] convertContactListToStringToArray(KnContactList contactList) {
        final String methodName = "convertContactListToStringToArray(KnContactList)";
        knLogger.debug(methodName, "Entry Point :");
        if (!isObjectNull(contactList) && (!isObjectNull(contactList.getContact()) && contactList.getContact().length > 0)) {
            String[] mdnArray = new String[contactList.getContact().length];
            int i = 0;
            for (KnContact contact : contactList.getContact()) {
                if (!isObjectNull(contact)) {
                    mdnArray[i++] = contact.getMdn();
                }
            }
            knLogger.debug(methodName, "Exit Point. Mdn Array Passed - ", KnGDPRTemplate.mdnArray(mdnArray));
            return mdnArray;
        }
        knLogger.debug(methodName, "Exit Point.");
        return null;
    }

    public static String[] convertContactListToStringToArray(KnExtSubsList contactList, String input) {
        final String methodName = "convertContactListToStringToArray(KnExtSubsList, String)";
        knLogger.debug(methodName, "Entry Point :");
        if (!isObjectNull(contactList) && (!isObjectNull(contactList.getExtSubs()) && contactList.getExtSubs().length > 0)) {
            String[] mdnArray = new String[contactList.getExtSubs().length];
            int i = 0;
            for (KnExtSubs contact : contactList.getExtSubs()) {
                if (!isObjectNull(contact)) {
                    if (input.equals(MDN) && (contact.getMdn() != null && !contact.getMdn().isEmpty())) {
                        mdnArray[i++] = contact.getMdn();
                    } else if (input.equals(ALIAS_MDN) && (contact.getAliasMdn() != null && !contact.getAliasMdn().isEmpty())) {
                        mdnArray[i++] = contact.getAliasMdn();
                    } else if (input.equals(USER_ID) && (contact.getUserId() != null && !contact.getUserId().isEmpty())) {
                        mdnArray[i++] = contact.getUserId();
                    }
                }
            }
            knLogger.debug(methodName, "Exit Point. Mdn Array Passed - ", KnGDPRTemplate.mdnArray(mdnArray));
            return mdnArray;
        }
        knLogger.debug(methodName, "Exit Point.");
        return null;
    }

    public static String[] convertTargetListToStringToArray(KnTargetMdnPermList targetMdnPermList) {
        final String methodName = "convertTargetListToStringToArray(KnTargetMdnPermList)";
        knLogger.debug(methodName, "Entry Point :");
        if (!isObjectNull(targetMdnPermList) && (!isObjectNull(targetMdnPermList.getTargetMdnPerms()) && targetMdnPermList.getTargetMdnPerms().length > 0)) {
            String[] mdnArray = new String[targetMdnPermList.getTargetMdnPerms().length];
            int i = 0;
            for (KnMdnPerm target : targetMdnPermList.getTargetMdnPerms()) {
                if (!isObjectNull(target)) {
                    if (target.getMdn() != null && !target.getMdn().isEmpty()) {
                        mdnArray[i++] = target.getMdn();
                    }
                }
            }
            knLogger.debug(methodName, "Exit Point. Mdn Array Passed - ", KnGDPRTemplate.mdnArray(mdnArray));
            return mdnArray;
        }
        knLogger.debug(methodName, "Exit Point.");
        return null;
    }

    public static KnStringArray convertToKnStringArray(KnContact[] contactList) {
        KnStringArray contactStrArr = new KnStringArray();
        String[] mdn = new String[contactList.length];
        int i = 0;
        for (KnContact contact : contactList) {
            mdn[i++] = contact.getMdn();
        }
        contactStrArr.setValue(mdn);
        return contactStrArr;
    }


    public static void getIdsForValidation(String attributeName, String[] strArray, Map<String, Object> inputMap) {

        String methodName = "getIdsForValidation(String, String[], Map<String, Object>";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName);
        knLogger.debug(methodName, "strArray - ", strArray);
        knLogger.debug(methodName, "inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(strArray) && strArray.length > 0) {
            knLogger.debug(methodName, "Before formIdListForValidation");
            Collection<Map<String, String>> strList = formIdListForValidation(strArray);
            knLogger.debug(methodName, "After formIdListForValidation - ", strList);
            inputMap.put(attributeName, strList);
        }
        knLogger.debug(methodName, "Exit Point");

    }

    public static void getIdsForValidation(String attributeName, String attribute, String[] strArray, Map<String, Object> inputMap) {

        String methodName = "getIdsForValidation(String, String[], Map<String, Object>";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName);
        knLogger.debug(methodName, "strArray - ", strArray);
        knLogger.debug(methodName, "inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(strArray) && strArray.length > 0) {
            knLogger.debug(methodName, "Before formIdListForValidation");
            Collection<Map<String, String>> strList = formIdListForValidation(strArray, attribute);
            knLogger.debug(methodName, "After formIdListForValidation - ", strList);
            inputMap.put(attributeName, strList);
        }
        knLogger.debug(methodName, "Exit Point");

    }


    public static void normalisedMdnListInContactListForValidation(String attributeName,
                                                                   KnContactList contactList, Map<String,
            Object> inputMap, KnNormalizeImpl normalizer, String operation) {
        final String methodName = "normalisedMdnListInContactListForValidation(String, KnContactList, Map<String, Object>)";
        knLogger.debug(methodName, "Entry point");
        if (!isObjectNull(contactList)) {
            KnContact[] contacts = contactList.getContact();
            List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
            if (!isObjectNull(contacts) && contacts.length > 0) {
                for (KnContact contact : contacts) {
                    knLogger.debug(methodName, "contact Info - ", contact);
                    if (!isObjectNull(contact)) {
                        String mdn = contact.getMdn();
                        knLogger.debug(methodName, "mdn - ", KnGDPRTemplate.mdn(mdn));
                        if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                            try {
                                mdn = normalizer.normalizeMdn(mdn);
                            } catch (KnNormException e) {
                                e.printStackTrace();  //To change body of catch statement use File | Settings | File Templates.
                            }
                        }
                        knLogger.debug(methodName, "mdn after normalisation- ", KnGDPRTemplate.mdn(mdn));
                        contact.setMdn(mdn);
                        Map<String, String> mdnMap = new HashMap<String, String>();
                        mdnMap.put(KnCorpServiceConstants.MDN, mdn);
                        //if (!isNullOrEmpty(contact.getDisplayName())) {
                        if (KnCorpServiceConstants.ADD_EXTERNAL_OPERATION.equals(operation)) {
                            String displayName = contact.getDisplayName();
                            if (displayName != null) {
                                displayName = displayName.trim();
                            }
                            contact.setDisplayName(displayName);
                            mdnMap.put(KnCorpServiceConstants.DISPLAY_NAME, displayName);
                        }
                        // }
                        /*if (!isNullOrEmpty(contact.getSubscriberType())) {
                            mdnMap.put(KnCorpServiceConstants.CONTACT_TYPE, contact.getSubscriberType());
                        }
                        if (!isNullOrEmpty(contact.getServiceAuthStatus())) {
                            mdnMap.put(KnCorpServiceConstants.SERVICE_AUTH_STATUS, contact.getServiceAuthStatus());
                        }*/
                        normaliseMdnList.add(mdnMap);
                    }
                }
            }
			if (!normaliseMdnList.isEmpty()) {
				inputMap.put(attributeName, normaliseMdnList);
			}
        }
        knLogger.debug(methodName, "InputMap formed - ", KnGDPRTemplate.encodeInputMap(inputMap));
        knLogger.debug(methodName, "Exit point");
    }


    public static void normalisedMdnListInContactListForValidation(String attributeName, KnExtSubsList
            contactList, Map<String, Object> inputMap, KnNormalizeImpl normalizer) {
        final String methodName = "normalisedMdnListInContactListForValidation(String, KnNormalizeImpl, Map<String, Object>)";
        knLogger.debug(methodName, "Entry point");
        if (!isObjectNull(contactList)) {
            KnExtSubs[] contacts = contactList.getExtSubs();
            List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
            if (!isObjectNull(contacts) && contacts.length > 0) {
                for (KnExtSubs contact : contacts) {
                    knLogger.debug(methodName, "contact Info - ", contact);
                    if (!isObjectNull(contact)) {
                        String mdn = contact.getMdn();
                        String aliasMdn = contact.getAliasMdn();
                        String userId = contact.getUserId();
                        knLogger.debug(methodName, "mdn - ", KnGDPRTemplate.mdn(mdn));
                        if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                            try {
                                mdn = normalizer.normalizeMdn(mdn);
                            } catch (KnNormException e) {
                                knLogger.error(methodName, "KnNormException occured - ", e);
                            }
                        }
                        if (!isObjectNull(normalizer) && !isNullOrEmpty(aliasMdn)) {
                            try {
                                aliasMdn = normalizer.normalizeMdn(aliasMdn);
                            } catch (KnNormException e) {
                                knLogger.error(methodName, "KnNormException occured Alias- ", e);
                            }
                        }
                        knLogger.debug(methodName, "mdn & aliasMdn after normalisation- ", KnGDPRTemplate.mdn(mdn), KnGDPRTemplate.mdn(aliasMdn));
                        contact.setMdn(mdn);
                        contact.setAliasMdn(aliasMdn);
                        Map<String, String> mdnMap = new HashMap<String, String>();
                        if (!isObjectNull(mdn)) mdnMap.put(KnCorpServiceConstants.MDN, mdn);
                        if (!isObjectNull(aliasMdn)) mdnMap.put(KnCorpServiceConstants.ALIAS_MDN, aliasMdn);
                        if (!isObjectNull(userId)) mdnMap.put(KnCorpServiceConstants.USER_ID, userId);
                        String name = contact.getName();
                        if (name != null) {
                            name = name.trim();
                        }
                        mdnMap.put(KnCorpServiceConstants.NAME, name);
                        mdnMap.put(KnCorpServiceConstants.SUBS_TYPE, contact.getSubsType());
                        normaliseMdnList.add(mdnMap);
                    }
                }
            }
            inputMap.put(attributeName, normaliseMdnList);
        }
        knLogger.debug(methodName, "InputMap formed - ", KnGDPRTemplate.encodeInputMap(inputMap));
        knLogger.debug(methodName, "Exit point");
    }

    public static void normalisedMdnListInTargetListForValidation(String attributeName, KnTargetMdnPermList targetMdnPermList,
                                                                  Map<String, Object> inputMap, KnNormalizeImpl normalizer,
                                                                  Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {
        final String methodName = "normalisedMdnListInTargetListForValidation(String, KnTargetMdnPermList, Map<String, Object>, KnNormalizeImpl)";
        knLogger.debug(methodName, "Entry point");
        if (!isObjectNull(targetMdnPermList)) {
            KnMdnPerm[] targetMdnPerms = targetMdnPermList.getTargetMdnPerms();
            List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
            if (!isObjectNull(targetMdnPerms)) {
                for (KnMdnPerm targetMdn : targetMdnPerms) {
                    knLogger.debug(methodName, "targetMdn Info - ", targetMdn.toString() == null ? targetMdn.toString() : KnGDPRTemplate.mdn(targetMdn.toString()));
                    if (!isObjectNull(targetMdn)) {
                        String mdn = targetMdn.getMdn();
                        knLogger.debug(methodName, "mdn - ", KnGDPRTemplate.mdn(mdn));
                        if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                            try {
                                mdn = normalizer.normalizeMdn(mdn);
                            } catch (KnNormException e) {
                                knLogger.error(methodName, "KnNormException occured - ", e);
                            }
                        }
                        knLogger.debug(methodName, "mdn after normalisation- ", KnGDPRTemplate.mdn(mdn));
                        targetMdn.setMdn(mdn);
                        Map<String, String> mdnMap = new HashMap<String, String>();
                        mdnMap.put(KnCorpServiceConstants.MDN, mdn);
                        if (targetMdn.getAmbientListening() != null)
                            mdnMap.put(KnCorpServiceConstants.AMBIENT_LISTENING, targetMdn.getAmbientListening());
                        if (targetMdn.getDiscreteListening() != null)
                            mdnMap.put(KnCorpServiceConstants.DISCRETE_LISTENING, targetMdn.getDiscreteListening());
                        if (targetMdn.getUserCheck() != null)
                            mdnMap.put(KnCorpServiceConstants.USER_CHECK, targetMdn.getUserCheck());
                        if (targetMdn.getUserEnable() != null)
                            mdnMap.put(KnCorpServiceConstants.USER_ENABLE, targetMdn.getUserEnable());
                        if (targetMdn.getRemoteEmergencyPermission() != null)
                            mdnMap.put(KnCorpServiceConstants.REMOTE_EMERGENCY_PERMISSION, targetMdn.getRemoteEmergencyPermission());
                        if (targetMdn.getMcVideoUnConfirmedPull() != null)
                            mdnMap.put(KnCorpServiceConstants.MC_VIDEO_UNCONFIRMED_PULL, targetMdn.getMcVideoUnConfirmedPull());
                        if (targetMdn.getCommonContact()!=null&&targetMdn.getCommonContact().equals("")) {
                            mdnMap.put(COMMON_CONTACT, FEATURE_DISABLED);
                        }else if(targetMdn.getCommonContact() != null){
                            mdnMap.put(COMMON_CONTACT, targetMdn.getCommonContact());
                        }
                        normaliseMdnList.add(mdnMap);
                    }
                }
            }
            inputMap.put(attributeName, normaliseMdnList);
        } else {
            knLogger.debug(methodName, "All the list in the request is empty");
            Collection<String> inputParameters = new ArrayList<String>();
            inputParameters.add(SUBSCRIBER_FEATUREINFI_LIST);
            KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
            failureList.add(failure);
        }
        knLogger.debug(methodName, "InputMap formed - ", KnGDPRTemplate.encodeInputMap(inputMap));
        knLogger.debug(methodName, "Exit point");
    }


    public static void checkDuplicate(KnStringArray strList, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {

        String methodName = "checkDuplicate(KnStringArray, String, Collection<KnFailure> )";
        knLogger.debug(methodName, "Entry point");
        if (!isObjectNull(strList)) {
            String[] strValues = strList.getValue();
            checkDuplicate(strValues, attributeName, failureList, subErrorMapper);
        }
        knLogger.debug(methodName, "Exit point");
    }

    public static void checkDuplicate(String[] strValues, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {

        String methodName = "checkDuplicate(KnStringArray, String, Collection<KnFailure>)";
        knLogger.debug(methodName, "Entry point");
        knLogger.debug(methodName, "strValues - ", strValues);
        if (strValues != null && strValues.length > 1) {
            Collection<String> duplicateValues = findDuplicates(strValues);
            if (!isObjectNull(duplicateValues) && !duplicateValues.isEmpty()) {
                //Throw error stating duplicates present
                knLogger.debug(methodName, "Duplicate List are  - ", duplicateValues);
                KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, duplicateValues);
                knLogger.debug(methodName, "Failure Object Formed -- ", failure);
                if (failure != null) {
                    failureList.add(failure);
                }
            }
        }
        knLogger.debug(methodName, "Exit point");
    }


    public static void normalisedMdnListForValidation(String attributeName, String[] strList, Map<String, Object> inputMap, KnNormalizeImpl normaliser) {

        String methodName = "normalisedMdnListForValidation(String, KnStringArray, Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName);
        knLogger.debug(methodName, "inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(strList)) {
            normaliseMdnListForValidation(attributeName, strList, inputMap, normaliser);
            knLogger.debug(methodName, "strList - ", strList);
        }
        knLogger.debug(methodName, "Exit Point.");
    }

    public static void normaliseMdnListForValidation(String attributeName, String[] strMdnValues,
                                                     Map<String, Object> inputMap, KnNormalizeImpl normalizer) {

        String methodName = "normalisedMdnListForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName);
        knLogger.debug(methodName, "inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(normalizer) && !isObjectNull(strMdnValues) && strMdnValues.length > 0) {
            //Normalise the mdn to be added
            knLogger.debug(methodName, "Normalising the mdns");
            knLogger.debug(methodName, "strMdnValues - ", strMdnValues);
            Collection<Map<String, String>> normaliseAddedMdnList = normaliseMdnList(strMdnValues, normalizer, attributeName.equals(ALIAS_MDN_LIST));
            inputMap.put(attributeName, normaliseAddedMdnList);
        }
        knLogger.debug(methodName, "Exit Point");
    }

    public static void setIdListIntoMapForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap, String idType) {
        String methodName = "setIdListIntoMapForValidation(String, String[] , Map<String, Object>, String)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", inputMap, ", idType - ", idType);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idListMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.ID_LIST, id);
                idListMapCollection.add(idMap);
                inputMap.put(attributeName, idListMapCollection);
            }
        }
    }

    public static void setExternalIdListIntoMapForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap, String idType) {
        String methodName = "setExternalIdListIntoMapForValidation(String, String[] , Map<String, Object>, String)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap), ", idType - ", idType);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idListMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                if (idType.equalsIgnoreCase(ID_TYPE_CONSTANT_TYPE1)) {
                    idMap.put(KnCorpServiceConstants.EXT_ID_FOR_IDTYPE_1, id);
                } else if (idType.equalsIgnoreCase(ID_TYPE_CONSTANT_TYPE2)) {
                    idMap.put(KnCorpServiceConstants.EXT_ID_FOR_IDTYPE_2, id);
                }
                idListMapCollection.add(idMap);
                inputMap.put(attributeName, idListMapCollection);
            }
        }
    }

    public static void setInContextIdListIntoMapForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap, String idType) {
        String methodName = "setInContextIdListIntoMapForValidation(String, String[] , Map<String, Object>, String)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap), ", idType - ", idType);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idListMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.INCONTEXT_ID_LIST, id);
                idListMapCollection.add(idMap);
                inputMap.put(attributeName, idListMapCollection);
            }
        }
    }

    public static void setInContextIdIntoMapForValidation(String inContextId, Map<String, Object> inputMap, String idType) {
        inputMap.put(INCONTEXT_ID, inContextId);
    }

    public static void setExternalInContextIdIntoMapForValidation(String inContextId, Map<String, Object> inputMap, String idType) {
        if (idType.equalsIgnoreCase(ID_TYPE_CONSTANT_TYPE1)) {
            inputMap.put(EXT_INCONTEXT_ID_FOR_IDTYPE_1, inContextId);
        } else if (idType.equalsIgnoreCase(ID_TYPE_CONSTANT_TYPE2)) {
            inputMap.put(EXT_INCONTEXT_ID_FOR_IDTYPE_2, inContextId);
        }
    }

    public static void checkIncontextIdPresentInIdList(String[] idList, String inContextid, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {
        String methodName = "checkIncontextIdPresentInIdList(String[], String, String, Collection<KnFailure>, KnCorpServiceSubError)";
        knLogger.debug(methodName, "Entry point");
        knLogger.debug(methodName, "idList - ", idList, ", inContextid - ", inContextid);
        if (!isObjectNull(idList) && !isObjectNull(inContextid)) {
            Collection<String> idListColl = new ArrayList<String>();
            for (String str : idList) {
                knLogger.debug(methodName, "str - ", str);
                idListColl.add(str);
            }
            if (!idListColl.contains(inContextid)) {
                knLogger.debug(methodName, "inContextId not found in idList - ", inContextid);
                Collection<String> inContextValue = new ArrayList<String>();
                inContextValue.add(inContextid);
                KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, inContextValue);
                knLogger.debug(methodName, "Failure Object Formed -- ", failure);
                if (failure != null) {
                    failureList.add(failure);
                }
            }
        }
        knLogger.debug(methodName, "Exit point");
    }


    public static void setSupervisorValuesForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap) {
        String methodName = "setSupervisorValuesForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idSupervisorMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.SUPERVISOR, id);
                idSupervisorMapCollection.add(idMap);
                inputMap.put(attributeName, idSupervisorMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", KnGDPRTemplate.encodeInputMap(inputMap));
    }

    public static void setCallPermissionValuesForValidation(String attributeName, List<String> idStrList, Map<String, Object> inputMap) {
        String methodName = "setCallPermissionValuesForValidation(String, list , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(idStrList) && idStrList.size() > 0) {
            Collection<Map<String, String>> idcallPermissionMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.CALL_PERMISSION, id);
                idcallPermissionMapCollection.add(idMap);
                inputMap.put(attributeName, idcallPermissionMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", KnGDPRTemplate.encodeInputMap(inputMap));
    }
    public static void setVideoCallPermissionValuesForValidation(String attributeName, List<String> idStrList, Map<String, Object> inputMap) {
        String methodName = "setVideoCallPermissionValuesForValidation(String, list , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(idStrList) && idStrList.size() > 0) {
            Collection<Map<String, String>> idvideoCallPermissionMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.VIDEO_CALL_PERMISSION, id);
                idvideoCallPermissionMapCollection.add(idMap);
                inputMap.put(attributeName, idvideoCallPermissionMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", KnGDPRTemplate.encodeInputMap(inputMap));
    }
    public static void setBroadcasterValuesForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap) {
        String methodName = "setBroadcasterValuesForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idBroadcasterMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.BROADCASTER, id);
                idBroadcasterMapCollection.add(idMap);
                inputMap.put(attributeName, idBroadcasterMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", inputMap);
    }

    public static void setLocWatcherValuesForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap) {
        String methodName = "setLocWatcherValuesForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList, ", inputMap - ", inputMap);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idLocWatcherMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.IS_LOCWATCHER, id);
                idLocWatcherMapCollection.add(idMap);
                inputMap.put(attributeName, idLocWatcherMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", inputMap);
    }

    public static void setIsOsmAuthorizeValuesForValidation(String attributeName, Collection<String> idStrList, Map<String, Object> inputMap) {
        String methodName = "setIsOsmAuthorizeValuesForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList, ", inputMap - ", inputMap);
        if (!isObjectNull(idStrList) && idStrList.size() > 0) {
            Collection<Map<String, String>> isOsmAuthorize = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.IS_OSMAUTHORIZED, id);
                isOsmAuthorize.add(idMap);
                inputMap.put(attributeName, isOsmAuthorize);
            }
        }
        knLogger.debug(methodName, "Exit - ", inputMap);
    }

    public static void validateMinMemPropCount(int count, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {
        String methodName = "validateMinMemPropCount(int, String, Collection<KnFailure>, KnCorpServiceSubError)";
        knLogger.debug(methodName, "Entry point, Validation minimum member proprty count - ", count);
        if (count <= 0) {
            knLogger.debug(methodName, "Member count  - ", count);
            Collection<String> dispatchMemeCount = new ArrayList<String>();
            dispatchMemeCount.add(String.valueOf(count));
            KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, dispatchMemeCount);
            knLogger.debug(methodName, "Failure Object Formed -- ", failure);
            if (failure != null) {
                failureList.add(failure);
            }
        }
        //}
        knLogger.debug(methodName, "Exit point");
    }

    public static void checkForNullOrEmpty(Object objValue, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {
        String methodName = "checkForNullOrEmpty(Object, String, Collection<KnFailure>, KnCorpServiceSubError)";
        knLogger.debug(methodName, "Entry point");
        knLogger.debug(methodName, "objValue - ", objValue);
        String value = (String) objValue;
        if (isNullOrEmpty(value)) {
            knLogger.debug(methodName, "Value passed is null - ", objValue);
            Collection<String> objValColl = new ArrayList<String>();
            objValColl.add(value);
            KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, objValColl);
            knLogger.debug(methodName, "Failure Object Formed -- ", failure);
            if (failure != null) {
                failureList.add(failure);
            }
        }
        knLogger.debug(methodName, "Exit point");
    }

    /*public static void checkSupervisorValues(Map<String, String> mapValues, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {

        String methodName = "checkSupervisorValues(Map, String, Collection<KnFailure>)";
        knLogger.info( methodName, "Entry point");
        knLogger.debug( methodName, "mapValues - " , mapValues);
        Collection<String> keys = mapValues.keySet();
        knLogger.debug( methodName, "keys - " , keys);
        if (strValues != null && strValues.length > 1) {
            Collection<String> duplicateValues = findDuplicates(strValues);
            if (!isObjectNull(duplicateValues) && !duplicateValues.isEmpty()) {
                //Throw error stating duplicates present
                knLogger.debug( methodName, "Duplicate Mdn List are  - " , duplicateValues);
                KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, duplicateValues);
                knLogger.debug( methodName, "Failure Object Formed -- " , failure);
                if (failure != null) {
                    failureList.add(failure);
                }
            }
        }
        knLogger.info( methodName, "Exit point");
    }*/


//    public String getMappedErrorCode(String serverErrorCode) {
//        String methodName = "getInboundErrorCode(String)";
//        knLogger.debug( methodName, "Error Code to be converted to Inbound error code " , serverErrorCode);
//        String libError = null;
//        String actualErrCode = null;
//        if (serverErrorCode.startsWith(KnInboundConstants.ERROR_CODE_PREFIX)) {
//            libError = serverErrorCode.substring(KnInboundConstants.ERROR_CODE_PREFIX.length(), serverErrorCode.length());
//        }
//        else if(serverErrorCode.startsWith(KnInboundConstants.LIB_ERROR_DAO)){
//            libError = serverErrorCode.substring(KnInboundConstants.LIB_ERROR_DAO.length(), serverErrorCode.length());
//        }
//        else if (serverErrorCode.startsWith(KnInboundConstants.LIB_ERROR_INIT)) {
//            libError = serverErrorCode.substring(KnInboundConstants.LIB_ERROR_INIT.length(), serverErrorCode.length());
//        }
//        else if (serverErrorCode.startsWith(KnInboundConstants.LIB_ERROR_BOENTITY)) {
//            libError = serverErrorCode.substring(KnInboundConstants.LIB_ERROR_BOENTITY.length(), serverErrorCode.length());
//        }
//        else if (serverErrorCode.length() >5) {
//            libError = serverErrorCode.substring(serverErrorCode.length()-5, serverErrorCode.length());
//        }
//
//         else {
//            libError = serverErrorCode;
//        }
//
//        // get the value for the libError key in the errorcode mappings properties
//        if (errorCodeMappings.containsKey(libError)) {
//            actualErrCode = (String) errorCodeMappings.get(libError);
//            libError = actualErrCode;
//        }
//
//        knLogger.debug( methodName, "LibError Code:" , libError);
//        return libError;
//    }

    public static void setServiceError(KnCorpServiceSubError subErrorMapper,
                                       KnStatusInfo statusInfo) {
        String methodName = "setServiceError(KnCorpServiceSubError, KnStatusInfo)";
        knLogger.debug(methodName, "Entry Point :");
        KnDetails details = new KnDetails();
        if (statusInfo.getDetails() != null) {
            KnFailure[] failureList = statusInfo.getDetails().getDetail();
            if (failureList != null && failureList.length > 0) {
                for (int i = 0; i < failureList.length; i++) {
                    KnSubErrorCode subErrorCode = subErrorMapper.getMappedError("INVALIDMATERLIST_" + failureList[i].getAttribute());
                    if (subErrorCode != null) {
                        KnFailure failure = new KnFailure();
                        failure.setAttribute(failureList[i].getAttribute());
                        failure.setMsg(subErrorCode.getErrorMsg());
                        failure.setFcode(subErrorCode.getFCode());
                        failureList[i] = failure;
                    }
                }
                details.setDetail(failureList);
                statusInfo.setDetails(details);
            }
        }
        knLogger.debug(methodName, "Exit Point :", statusInfo);
    }

    public static void auditRequest(KnCorpReqAuditDTO auditDTO, KnMcsIds mcsIds, KnSubsProperty subsProperty) {
        if (mcsIds != null) {
            auditDTO.setMcId(mcsIds.getMcId());
            auditDTO.setMcPttId(mcsIds.getMcPttId());
            auditDTO.setMcVideoId(mcsIds.getMcVideoId());
            auditDTO.setMcDataId(mcsIds.getMcDataId());
        }
        if (subsProperty != null) {
            auditDTO.setSubscriberName(subsProperty.getSubscriberName());
            auditDTO.setSubscriptionType(subsProperty.getSubscriptionType());
            auditDTO.setEmail(subsProperty.getEmail());
            auditDTO.setUserID(subsProperty.getUserId());
            auditDTO.setDispatchType(subsProperty.getDispatchType());
        }
    }

    public static void listValuesForValidation(String attributeListName, String[] idStrList, Map<String, Object> inputMap,String attributeName) {
        String methodName = "ListValuesForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "Entry Point");
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", inputMap);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idSupervisorMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(attributeName, id);
                idSupervisorMapCollection.add(idMap);
                inputMap.put(attributeListName, idSupervisorMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", inputMap);
    }

    public static void userProfileFsValidation(Map<String, Object> inputMap, KnUserProfileFS upmFS) {
        if (null != upmFS.getPtx()) {
            inputMap.put(PUSH_TEXT, upmFS.getPtx());
        }
        if (null != upmFS.getPtmd()) {
            inputMap.put(PUSH_MULTIMEDIA, upmFS.getPtmd());
        }
        if (null != upmFS.getPtloc()) {
            inputMap.put(PUSH_LOCATION, upmFS.getPtloc());
        }
        if (null != upmFS.getTgsclnt()) {
            inputMap.put(TGSC_CLIENT, upmFS.getTgsclnt());
        }
        if (null != upmFS.getBrdcrmb()) {
            inputMap.put(BRDCRMB_CLIENT, upmFS.getBrdcrmb());
        }
        if (null != upmFS.getGeofnc()) {
            inputMap.put(GEOFNC_CLIENT, upmFS.getGeofnc());
        }
        if (null != upmFS.getAmbientListening()) {
            inputMap.put(AMBIENT_LISTENING, upmFS.getAmbientListening());
        }
        if (null != upmFS.getDiscreteListening()) {
            inputMap.put(DISCRETE_LISTENING, upmFS.getDiscreteListening());
        }
        if (null != upmFS.getUserCheck()) {
            inputMap.put(USER_CHECK, upmFS.getUserCheck());
        }
        if (null != upmFS.getUserEnable()) {
            inputMap.put(USER_ENABLE, upmFS.getUserEnable());
        }
        if (null != upmFS.getLocPublish()) {
            inputMap.put(LOC_PUBLISH, upmFS.getLocPublish());
        }
        if (null != upmFS.getMcVideoTx()) {
            inputMap.put(MC_VIDEO_TX, upmFS.getMcVideoTx());
        }
        if (null != upmFS.getMcVideoRx()) {
            inputMap.put(MC_VIDEO_RX, upmFS.getMcVideoRx());
        }
        if (null != upmFS.getMcVideoGroupRx()) {
            inputMap.put(MC_VIDEO_GROUP_RX, upmFS.getMcVideoGroupRx());
        }
        if (null != upmFS.getMcVideoConfirmedPull()) {
            inputMap.put(MC_VIDEO_CONFIRMED_PULL, upmFS.getMcVideoConfirmedPull());
        }
        if (null != upmFS.getOsm()) {
            inputMap.put(OPERATIONAL_STATUS_MESSAGING, upmFS.getOsm());
        }
        if (null != upmFS.getEmergency()) {
            inputMap.put(EMERGENCY, upmFS.getEmergency());
        }
        if (null != upmFS.getSelfDnDPrivilege() && !upmFS.getSelfDnDPrivilege().isEmpty()) {
            inputMap.put(SELF_DND_PRIVILEGE, upmFS.getSelfDnDPrivilege());
        }
    }

    public static void setMcxGroupSupervisorValuesForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap) {
        String methodName = "setMcxGroupSupervisorValuesForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", inputMap);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idSupervisorMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.MCX_SUPERVISOR, id);
                idSupervisorMapCollection.add(idMap);
                inputMap.put(attributeName, idSupervisorMapCollection);
            }
        }
        knLogger.debug(methodName, "Exit - ", inputMap);
    }

    public static void setOwnerFanIdsIntoMapForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap, String idType) {
        String methodName = "setOwnerFanIdsIntoMapForValidation(String, String[] , Map<String, Object>, String)";
        knLogger.debug(methodName, "attributeName - ", attributeName, ", idStrList - ", idStrList,
                ", inputMap - ", inputMap, ", idType - ", idType);
        if (!isObjectNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idListMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnCorpServiceConstants.OWNERFANIDS, id);
                idListMapCollection.add(idMap);
                inputMap.put(attributeName, idListMapCollection);
            }
        }
    }
    public static void normalisedMdnListInTargetListForValidationForUPM(String attributeName, KnJsonMdnPerm[] targetMdnPermList,
                                                                        Map<String, Object> inputMap, KnNormalizeImpl normalizer,
                                                                        Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {
        final String methodName = "normalisedMdnListInTargetListForValidationForUPM(String, KnTargetMdnPermList, Map<String, Object>, KnNormalizeImpl)";
        knLogger.debug(methodName, "Entry point");
        if (!isObjectNull(targetMdnPermList)) {
            //KnMdnPerm[] targetMdnPerms = targetMdnPermList.getTargetMdnPerms();
            List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
            //if (!isObjectNull(targetMdnPerms)) {
            for (KnJsonMdnPerm targetMdn : targetMdnPermList) {
                knLogger.debug(methodName, "targetMdn Info - ", targetMdn.toString() == null ? targetMdn.toString() : KnGDPRTemplate.mdn(targetMdn.toString()));
                if (!isObjectNull(targetMdn)) {
                    String mdn = targetMdn.getMdn();
                    knLogger.debug(methodName, "mdn - ", KnGDPRTemplate.mdn(mdn));
                    if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                        try {
                            mdn = normalizer.normalizeMdn(mdn);
                        } catch (KnNormException e) {
                            knLogger.error(methodName, "KnNormException occured - ", e);
                        }
                    }
                    knLogger.debug(methodName, "mdn after normalisation- ", KnGDPRTemplate.mdn(mdn));
                    targetMdn.setMdn(mdn);
                    Map<String, String> mdnMap = new HashMap<String, String>();
                    mdnMap.put(KnCorpServiceConstants.MDN, mdn);
                    if (targetMdn.getAmbientListening() != null)
                        mdnMap.put(KnCorpServiceConstants.AMBIENT_LISTENING, targetMdn.getAmbientListening());
                    if (targetMdn.getDiscreteListening() != null)
                        mdnMap.put(KnCorpServiceConstants.DISCRETE_LISTENING, targetMdn.getDiscreteListening());
                    if (targetMdn.getUserCheck() != null)
                        mdnMap.put(KnCorpServiceConstants.USER_CHECK, targetMdn.getUserCheck());
                    if (targetMdn.getUserEnable() != null)
                        mdnMap.put(KnCorpServiceConstants.USER_ENABLE, targetMdn.getUserEnable());
                        /*if (targetMdn.getRemoteEmergencyPermission() != null)
                            mdnMap.put(KnCorpServiceConstants.REMOTE_EMERGENCY_PERMISSION, targetMdn.getRemoteEmergencyPermission());*/
                    if (targetMdn.getMcVideoUnConfirmedPull() != null)
                        mdnMap.put(KnCorpServiceConstants.MC_VIDEO_UNCONFIRMED_PULL, targetMdn.getMcVideoUnConfirmedPull());
                    normaliseMdnList.add(mdnMap);
                    //}
                }
            }
            inputMap.put(attributeName, normaliseMdnList);
        } else {
            knLogger.debug(methodName, "All the list in the request is empty");
            Collection<String> inputParameters = new ArrayList<String>();
            inputParameters.add(SUBSCRIBER_FEATUREINFI_LIST);
            KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
            failureList.add(failure);
        }
        knLogger.debug(methodName, "InputMap formed - ", KnGDPRTemplate.encodeInputMap(inputMap));
        knLogger.debug(methodName, "Exit point");
    }

    public static void normaliseTargetMdnsForUPM(String attributeName, KnUserProfileInfo userProfieInfo, KnModifyUserProfileInfo modifyUserProfieInfo,
                                                 Map<String, Object> inputMap, KnNormalizeImpl normalizer,
                                                 Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {
        final String methodName = "normaliseTargetMdnsForUPM(String, KnTargetMdnPermList, Map<String, Object>, KnNormalizeImpl)";
        knLogger.debug(methodName, "Entry point");
        if(userProfieInfo != null){
            normalisedMdnListInTargetListForValidationForUPM(MDN_LIST, userProfieInfo.getTargetMdnPerms(), inputMap, normalizer, failureList, subErrorMapper);
        }else if(modifyUserProfieInfo != null){
            if(modifyUserProfieInfo.getAddTargetMdnPerms() != null){
                normalisedMdnListInTargetListForValidationForUPM(MDN_LIST, modifyUserProfieInfo.getAddTargetMdnPerms(), inputMap, normalizer, failureList, subErrorMapper);
            }else if(modifyUserProfieInfo.getModifyTargetMdnPerms() != null){
                normalisedMdnListInTargetListForValidationForUPM(MDN_LIST, modifyUserProfieInfo.getModifyTargetMdnPerms(), inputMap, normalizer, failureList, subErrorMapper);
            }else if(modifyUserProfieInfo.getRemoveTargetMdnPerms() != null){
                normalisedMdnListInTargetListForValidationForUPM(MDN_LIST, modifyUserProfieInfo.getRemoveTargetMdnPerms(), inputMap, normalizer, failureList, subErrorMapper);
            }
        }

    }

    //Latency calculation
    public static long getLatency(long requestTime) {
        long responseTime = System.currentTimeMillis();
        long latency = responseTime - requestTime;
        return latency;
    }

    public static String getLoginHierarchyId(KnInContextIdInfo inContextIdInfo, String requestHierarchyId) {
        final String methodName = "getLoginHierarchyId(KnInContextIdInfo)";
        if (inContextIdInfo == null || inContextIdInfo.getInContextIdList() == null || inContextIdInfo.getInContextIdList().getValue() == null) {
            return null;
        }
        String[] ids = inContextIdInfo.getInContextIdList().getValue();
        knLogger.debug(methodName, "InContextIdInfo - ids ", ids);
        return (ids.length > 0) ? ids[0] : requestHierarchyId;
    }
}

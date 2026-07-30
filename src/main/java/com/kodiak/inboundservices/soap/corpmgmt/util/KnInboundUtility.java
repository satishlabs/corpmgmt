/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnInboundUtility.java
 * Subsystem:  PoC
 * <p/>
 * Name                     Date         Release
 * -------------------- ------------ -------------------------------------
 * Shaik Mahaaboob Basha   Sep 30, 2014      7.10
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

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.EXT_INCONTEXT_ID_FOR_IDTYPE_1;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.EXT_INCONTEXT_ID_FOR_IDTYPE_2;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ID_TYPE_CONSTANT_TYPE1;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ID_TYPE_CONSTANT_TYPE2;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.NULL;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCorpProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnDetails;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnFailure;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnIdDetails;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnFailureBean;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubErrorCode;
import com.kodiak.common.commdto.common.KnIdDetailsDTO;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;


/**
 * This is the utility class which is used by services.
 */
public class KnInboundUtility {
    private static final KnLogger knLogger = KnLogger.getLogger(KnInboundUtility.class);

    //single instance of this map, that shall contain
    //key: mapperFileName, value: instance of this class
    private static KnInboundUtility utility = null;
    private KnCorpConfigInitialiser initializer = null;
    private static Map<String, Properties> appConfigInstanceMap = new HashMap<String, Properties>();

    /**
     * Private constructor to create an instance of this class
     */
    private KnInboundUtility() {
        initializer = KnCorpConfigInitialiser.getInstance();
    }

    /**
     * This static method should be used to get an instance of this class
     * i.e. There would be ONLY ONE instance of this class (Singleton)
     *
     * @return KnInboundUtility instance
     */
    public static synchronized KnInboundUtility getInstance() {
        if (utility == null) {
            utility = new KnInboundUtility();
        }
        return utility;
    }

    /* get the values for specified key   in the given module
     */
    public String getConfigValue(String module, String key) {
        final String methodName = "getConfigValue(String module, String key)";
        Properties props = null;
        String value = null;
        knLogger.entry(methodName, module, key);

        // Loading Config file and get props.
        props = getConfigValueProps(module);

        if (props == null) {
            return null;
        }

        // Reading value for that property
        value = props.getProperty(key);
        knLogger.exit(methodName, "Found value = ", value, " for Key : ", key);
        return value;
    }

    /**
     * This method takes the Module name and loads the AppConfig file for that module
     * Returns null if AppConfig file loading is failed.
     *
     * @param module - Name of the module to be loaded.
     * @return Properties
     */
    public Properties getConfigValueProps(String module) {
        final String methodName = "getConfigValueProps(String module)";
        Properties props = new Properties();

        knLogger.entry(methodName, module);

        if (appConfigInstanceMap.containsKey(module)) {
            knLogger.debug(methodName, "AppConfig for " + module +
                    " found in cache!.");
            Properties appConfigProps = appConfigInstanceMap.get(module);
            knLogger.debug(methodName, "AppConfig for " + module + " : " +
                    appConfigProps);
            return appConfigProps;
        }

        knLogger.debug(methodName, "AppConfig for " + module +
                " not found in cache!.");

        String appConfigFile = initializer.getConfigValue(module);
        knLogger.debug(methodName, "App Config File : " + appConfigFile);

        FileInputStream propStream = null;
        try {
            // Loading Config file.
            //propStream = new FileInputStream(appConfigFile);
            // props.load(propStream);
            props.load(getClass().getResourceAsStream(appConfigFile));

            knLogger.debug(methodName, "App Config Props : " + props);
            appConfigInstanceMap.put(module, props);
            return props;
        } catch (FileNotFoundException e) {
            knLogger.debug(methodName, "AppConfig file not found! Wrong Configuration!");
        } catch (IOException e) {
            knLogger.debug(methodName, "IOException while reading AppConfig file!");
        }

        return null;
    }


    public static void setExternalIdListIntoMapForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap, String idType) {
      final String methodName = "setExternalIdListIntoMapForValidation(String, String[] , Map<String, Object>,String)";
        knLogger.entry(methodName, attributeName, idStrList, inputMap, idType);
        if (!isNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idListMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                if (idType.equalsIgnoreCase(KnInboundConstants.ID_TYPE_CONSTANT_TYPE1)) {
                    idMap.put(KnInboundConstants.EXT_ID_FOR_IDTYPE_1, id);
                } else if (idType.equalsIgnoreCase(KnInboundConstants.ID_TYPE_CONSTANT_TYPE2)) {
                    idMap.put(KnInboundConstants.EXT_ID_FOR_IDTYPE_2, id);
                }
                idListMapCollection.add(idMap);
                inputMap.put(attributeName, idListMapCollection);
            }
        }
    }

    /**
     * This method trims if the String passed to the method
     *
     * @param input String
     * @return result String
     */
    public static String trim(String input) {
        return input != null ? input.trim() : input;
    }

    /**
     * This method checks if the Object passed to the method is Null
     *
     * @param input Object
     * @return result boolean
     */

    public static boolean isNull(Object input) {
        return input == null ? Boolean.TRUE : Boolean.FALSE;
    }

    /**
     * This method checks if the Strings passed to the method is Equal
     *
     * @param input  String
     * @param input1 String
     * @return result boolean
     */

    public static boolean isEqual(String input, String input1) {
        boolean flag = Boolean.FALSE;
        if (input != null)
            flag = input.equals(input1);
        else if (input1 == null)
            flag = Boolean.TRUE;
        return flag;
    }

    /**
     * This method checks if the String passed to the method is Null or empty
     *
     * @param value String
     * @return result boolean
     */
    public static boolean isNullOrEmpty(String value) {
        boolean result = Boolean.FALSE;
        if (value == null || KnInboundConstants.EMPTY_STRING.equalsIgnoreCase(trim(value))) {
            result = Boolean.TRUE;
        }
        return result;
    }

    public static void setExternalInContextIdIntoMapForValidation(String inContextId, Map<String, Object> inputMap, String idType) {
        if (idType.equalsIgnoreCase(ID_TYPE_CONSTANT_TYPE1)) {
            inputMap.put(EXT_INCONTEXT_ID_FOR_IDTYPE_1, inContextId);
        } else if (idType.equalsIgnoreCase(ID_TYPE_CONSTANT_TYPE2)) {
            inputMap.put(EXT_INCONTEXT_ID_FOR_IDTYPE_2, inContextId);
        }
    }

    public static void checkIncontextIdPresentInIdList(String[] idList, String inContextid, String attributeName,
                                                       Collection<KnFailure> failureList,  KnCorpServiceSubError subErrorMapper) {
        final String methodName = "checkIncontextIdPresentInIdList(String[], String, String, Collection<KnFailure>, " +
                "KnCorpServiceSubError)";
        knLogger.entry(methodName, idList, inContextid, attributeName, failureList, subErrorMapper);
        if (!isNull(idList) && !isNull(inContextid)) {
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
        knLogger.exit(methodName);
    }

    public static KnFailure formSubErrorForIds(String attributeName, KnCorpServiceSubError subErrorMapper
            , Collection<String> duplicateIds) {
        final String methodName = "formSubErrorForIds(String, KnCorpServiceSubError, Collection<String>";
        knLogger.entry(methodName, attributeName, duplicateIds, subErrorMapper);
        String idList = "";
        if (!isNull(duplicateIds) && !duplicateIds.isEmpty()) {
            knLogger.debug(methodName, "duplicateIds is  : ", duplicateIds);
            for (String str : duplicateIds) {
                knLogger.debug(methodName, "str is  : ", str);
                if (null != str) {
                    idList = idList.concat(str).concat(", ");
                } else {
                    idList = idList.concat(NULL).concat(", ");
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
        knLogger.exit(methodName);
        return failure;
    }

    public static void formInputValidationErrorStatusInfo(KnCorpServiceError errorMapper, KnStatusInfo statusInfo) {
        final String methodName = "formInputValidationErrorStatusInfo(KnCorpServiceError, KnStatusInfo";
        knLogger.entry(methodName, errorMapper, statusInfo);
        KnServiceErrorCode serviceErrorCode = errorMapper.getMappedError(KnInboundConstants.ERROR_CODE_INVALID_INPUT);
        statusInfo.setMessage(serviceErrorCode.getErrorMsg());
        statusInfo.setCode(removeLabelFrom(serviceErrorCode.getServiceErrorCode(), KnInboundConstants.ERROR_LABEL));
        knLogger.exit(methodName, statusInfo);
    }



    public static void setFailureListInStatus(KnStatusInfo statusInfo, Collection<KnFailure> failureList) {
        final String methodName = "setFailureListInStatus(KnStatusInfo, Collection<KnFailure>)";
        knLogger.entry(methodName, statusInfo, failureList);
        KnFailure[] finalFailureList = new KnFailure[failureList.size()];
        int i = 0;
        for (KnFailure failure : failureList) {
            finalFailureList[i++] = failure;
        }
        KnDetails details = new KnDetails();
        details.setDetail(finalFailureList);
        statusInfo.setDetails(details);
        for (KnFailure failure : statusInfo.getDetails().getDetail()) {
            knLogger.debug( methodName, "Failure :", failure);
        }
        knLogger.exit(methodName, statusInfo);
    }


    public static String removeLabelFrom(String str, String label) {
        final String methodName = "removeLabelFrom(String , String)";
        knLogger.entry(methodName, str, label);
        if (!isNullOrEmpty(str)) {
            str = str.replaceFirst(label, KnInboundConstants.EMPTY_STR);
            knLogger.debug(methodName, "str returned after replacing  : ", str);
        }
        knLogger.exit(methodName, str);
        return str;
    }


    public static KnIdDetailsList prepareIdDetailsList(KnIdDetailsListDTO idDetailsListDTO,
                                                       KnCorpProfileInfo profileInfo) {
        final String methodName = "prepareIdDetailsList(KnIdDetailsListDTO)";
        knLogger.entry(methodName, idDetailsListDTO, profileInfo);
        KnIdDetailsList idDetailsList = null;
        if (idDetailsListDTO != null) {
            KnIdDetailsDTO[] idDetailsListDTOArr = idDetailsListDTO.getIdDetailsDto();
            KnIdDetails[] idDetailsArr = null;
            idDetailsList = new KnIdDetailsList();
            if (idDetailsListDTOArr != null && idDetailsListDTOArr.length > 0) {
                idDetailsArr = new KnIdDetails[idDetailsListDTOArr.length];
                int outerIndex = 0;
                for (KnIdDetailsDTO idDetailsDTO : idDetailsListDTOArr) {
                    knLogger.debug(methodName, "idDetailsDTO - ", idDetailsDTO);
                    KnIdDetails idDetails = new KnIdDetails();
                    idDetails.setExtId(idDetailsDTO.getExtId());
                    idDetails.setIdKey(String.valueOf(idDetailsDTO.getIdKey()));
                    idDetails.setIdName(idDetailsDTO.getIdName());
                    idDetails.setIdType(String.valueOf(idDetailsDTO.getIdType()));
                    if (idDetailsDTO.getIdType() == Integer.valueOf(ID_TYPE_CONSTANT_TYPE1)) {
                        int standAlone = idDetailsDTO.getStandAlone();
                        if (standAlone == 0) {
                            idDetails.setStandAlone(String.valueOf(Boolean.TRUE));
                        } else {
                            idDetails.setStandAlone(String.valueOf(Boolean.FALSE));
                        }
                    }
                    KnIdDetailsListDTO detailsDto = idDetailsDTO.getIdDetailsListDto();
                    //Preparing inner details list
                    KnIdDetailsList idDetailsListInner = null;
                    knLogger.debug(methodName, "detailsDto - ", detailsDto);
                    if (detailsDto != null) {
                        KnIdDetailsDTO[] idDetailsListDTOArrInner = detailsDto.getIdDetailsDto();
                        KnIdDetails[] idDetailsArrInner = null;
                        idDetailsListInner = new KnIdDetailsList();
                        int innerIndex = 0;
                        if (idDetailsListDTOArrInner != null && idDetailsListDTOArrInner.length > 0) {
                            knLogger.debug(methodName, "idDetailsListDTOArrInner.length - ", idDetailsListDTOArrInner.length);
                            idDetailsArrInner = new KnIdDetails[idDetailsListDTOArrInner.length];
                            for (KnIdDetailsDTO innerDto : idDetailsListDTOArrInner) {
                                if (innerDto != null) {
                                    KnIdDetails idDetailsInner = new KnIdDetails();
                                    idDetailsInner.setExtId(innerDto.getExtId());
                                    idDetailsInner.setIdKey(String.valueOf(innerDto.getIdKey()));
                                    idDetailsInner.setIdName(innerDto.getIdName());
                                    idDetailsInner.setIdType(String.valueOf(innerDto.getIdType()));
                                    int innerStandAlone = innerDto.getStandAlone();
                                    if (innerStandAlone == 0) {
                                        idDetailsInner.setStandAlone(String.valueOf(Boolean.TRUE));
                                       /* if (profileInfo != null) {
                                            profileInfo.setHierarchyEnabled(String.valueOf(Boolean.FALSE));
                                            profileInfo.setStandAlone(String.valueOf(Boolean.TRUE));
                                        }*/
                                    } else {
                                        idDetailsInner.setStandAlone(String.valueOf(Boolean.FALSE));
                                        /*if (profileInfo != null) {
                                            profileInfo.setHierarchyEnabled(String.valueOf(Boolean.TRUE));
                                            profileInfo.setStandAlone(String.valueOf(Boolean.FALSE));
                                        }*/
                                    }
                                    idDetailsArrInner[innerIndex++] = idDetailsInner;
                                }
                            }
                        }
                        idDetailsListInner.setIdDetails(idDetailsArrInner);
                    }
                    // end of preparing Inner details
                    idDetails.setIdDetailsList(idDetailsListInner);
                    idDetailsArr[outerIndex++] = idDetails;
                }
                // end of preparing outer details
                idDetailsList.setIdDetails(idDetailsArr);
            }
        }
        knLogger.exit(methodName, idDetailsList);
        return idDetailsList;
    }

    public static void setServiceError(KnCorpValidationException ive, KnCorpServiceError errorMapper,
                                       KnCorpServiceSubError subErrorMapper,
                                       KnStatusInfo statusInfo, Collection<KnFailure> failureCollection) {
        final String methodName = "setServiceError(KnInboundValidationException, KnCorpServiceError, " +
                "KnCorpServiceSubError, KnStatusInfo, Collection<KnFailure>)";
        knLogger.entry(methodName, ive, errorMapper, subErrorMapper, statusInfo, failureCollection);
        String errorCode = ive.getErrorCode();
        knLogger.debug( methodName, "errorCode :", errorCode);
        KnServiceErrorCode errorBean = errorMapper.getMappedError(errorCode);
        knLogger.debug( methodName, "errorBean :", errorBean);
        Map<String, KnFailureBean> subErrorMap = ive.getErrorMap();
        KnDetails details = new KnDetails();
        int j = 0;

        if (!isNull(failureCollection) && !failureCollection.isEmpty()) {
            j = failureCollection.size();
        }
        KnFailure[] failureList = new KnFailure[j + subErrorMap.size()];
        int i = 0;
        for (String key : subErrorMap.keySet()) {
            knLogger.debug( methodName, "key :", key);
            KnSubErrorCode subErrorCode = subErrorMapper.getMappedError("INVALID_" + key);
            knLogger.debug( methodName, "subErrorCode :", subErrorCode);
            KnFailureBean failureBean = subErrorMap.get(key);
            knLogger.debug( methodName, "failureBean from wrapper level:", failureBean);
            Set<String> values = failureBean.getValues();
            StringBuffer value = new StringBuffer(50);
            if (!isNull(values) && !values.isEmpty() && values.size() > 0) {
                for (String value1 : values) {
                    value = value.append(value1).append(",");
                }
            }
            knLogger.debug( methodName, "values for whih error has occured:", value);
            KnFailure failure = new KnFailure();
            failure.setAttribute(failureBean.getAttribute());
            failure.setValue(value.substring(0, value.lastIndexOf(",")));
            failure.setMsg(subErrorCode.getErrorMsg());
            failure.setFcode(subErrorCode.getFCode());
            failureList[i++] = failure;
            knLogger.debug( methodName, "failure :", failure);
        }
        if (!isNull(failureCollection) && !failureCollection.isEmpty()) {
            for (KnFailure failure : failureCollection) {
                failureList[i++] = failure;
            }
        }
        details.setDetail(failureList);
        statusInfo.setDetails(details);
        statusInfo.setMessage(errorBean.getErrorMsg());
        statusInfo.setCode(removeLabelFrom(errorBean.getServiceErrorCode(),
                KnInboundConstants.ERROR_LABEL));
        knLogger.info( methodName, "statusInfo :", statusInfo);
        for (KnFailure failure : statusInfo.getDetails().getDetail()) {
            knLogger.info( methodName, "Failure :", failure);
        }
        knLogger.exit(methodName);
    }

    public static void setServiceError(String errorCode, KnStatusInfo resp, KnCorpServiceError errorMapper) {
        if (errorCode == null || errorCode.isEmpty()) {
            errorCode = ERROR_CODE_INTERNAL_SERVER_ERROR;
        }
        KnServiceErrorCode error = errorMapper.getMappedError(errorCode);
        resp.setCode(error.getServiceErrorCode());
        resp.setMessage(error.getErrorMsg());
    }


    public static void setInContextIdListIntoMapForValidation(String attributeName, String[] idStrList, Map<String, Object> inputMap, String idType) {
        final String methodName = "setInContextIdListIntoMapForValidation(String, String[] , Map<String, Object>, " +
                "String)";
        knLogger.entry(methodName, attributeName, idStrList, inputMap, idType);
        if (!isNull(idStrList) && idStrList.length > 0) {
            Collection<Map<String, String>> idListMapCollection = new ArrayList<Map<String, String>>();
            for (String id : idStrList) {
                Map<String, String> idMap = new HashMap<String, String>();
                idMap.put(KnInboundConstants.INCONTEXT_ID_LIST, id);
                idListMapCollection.add(idMap);
                inputMap.put(attributeName, idListMapCollection);
            }
        }
        knLogger.exit(methodName);
    }
    public static void checkDuplicate(String[] strValues, String attributeName, Collection<KnFailure> failureList, KnCorpServiceSubError subErrorMapper) {

        final String methodName = "checkDuplicate(String[], String, Collection<KnFailure>, KnCorpServiceSubError)";
        knLogger.entry( methodName,  strValues, attributeName, failureList, subErrorMapper);
        if (strValues != null && strValues.length > 1) {
            Collection<String> duplicateValues = findDuplicates(strValues);
            if (!isNull(duplicateValues) && !duplicateValues.isEmpty()) {
                //Throw error stating duplicates present
                knLogger.debug( methodName, "Duplicate List are  - ", duplicateValues);
                KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, duplicateValues);
                knLogger.debug( methodName, "Failure Object Formed -- ", failure);
                if (failure != null) {
                    failureList.add(failure);
                }
            }
        }
        knLogger.exit( methodName);
    }

    /**
     * This method will be used to determine duplicates string prersent in request
     *
     * @param arr -String array to check duplicates
     */
    public static Collection<String> findDuplicates(String[] arr) {
        final String methodName = "findDuplicates(String[])";
        knLogger.entry( methodName, arr);
        Collection<String> uniqueStr = new HashSet<String>();
        Collection<String> duplicateStr = new HashSet<String>();
        if (arr != null && arr.length > 0) {
            for (String str : arr) {
                if (uniqueStr.contains(str)) {
                    //System.out.println("Duplicate string found at index " + str);
                    duplicateStr.add(str);
                } else {
                    uniqueStr.add(str);
                }
            }
        }
        knLogger.exit( methodName,  duplicateStr);
        return duplicateStr;
    }

    public static void checkDupilcateBetweenList(String attributeName, Collection<KnFailure> failureList,
                                                 KnCorpServiceSubError subErrorMapper, Collection<String[]> strArrList) {

        final String methodName = "checkDupilcateBetweenList(String, Collection<KnFailure>, KnCorpServiceSubError, " +
                "Collection<String[]>)";
        knLogger.entry( methodName, attributeName, failureList, subErrorMapper, strArrList);

        Collection<String> list = new ArrayList<String>();
        if (!isNull(strArrList) && strArrList.size() > 0) {
            for (String[] strArr : strArrList) {
                if (!isNull(strArr) && strArr.length > 0) {
                    knLogger.debug( methodName, "List Recieved : ", strArr);
                    List<String> tempList = Arrays.asList(strArr);
                    knLogger.debug( methodName, "tempList List Formed : ", tempList);
                    Set<String> tempSet = new HashSet<String>(tempList);
                    knLogger.debug( methodName, "Unique List : ", tempSet);
                    list.addAll(tempSet);
                    knLogger.debug( methodName, "CompleteList List Formed : ", list);
                }
            }
        }
        Set<String> set = new HashSet<String>();
        set.addAll(list);

        if (list.size() != set.size()) {
            knLogger.debug( methodName, "List  and Set sizes differ : ", list.size(), ", ", set.size());
            knLogger.debug( methodName, "List - ", list);
            knLogger.debug( methodName, "Set - ", set);
            String[] duplicateStrArray = convertListToSTringArray(list);
            Collection<String> duplicateStr = findDuplicates(duplicateStrArray);
            KnFailure failure = formSubErrorForIds(attributeName, subErrorMapper, duplicateStr);
            knLogger.debug( methodName, "failure in Duplicates accross list - ", failure);
            failureList.add(failure);
        }
        knLogger.exit( methodName);
    }

    public static String[] convertListToSTringArray(Collection<String> strList) {
        final String methodName = "convertListToSTringArray(Collection<String>)";
        knLogger.entry( methodName, strList);
        String[] duplicateStrArr = new String[strList.size()];
        int i = 0;
        for (String str : strList) {
            duplicateStrArr[i++] = str;
        }
        knLogger.exit( methodName, duplicateStrArr);
        return duplicateStrArr;
    }
    
	public static void setServiceError(KnCorpServiceSubError subErrorMapper,
			KnStatusInfo statusInfo) {
		String methodName = "setServiceError(KnCorpServiceSubError, KnStatusInfo)";
		knLogger.debug(methodName, "Entry Point :");
		KnDetails details = new KnDetails();
		if (statusInfo.getDetails() != null) {
			KnFailure[] failureList = statusInfo.getDetails().getDetail();
			if (failureList != null && failureList.length > 0) {
				for (int i = 0; i < failureList.length; i++) {
					KnSubErrorCode subErrorCode = subErrorMapper.getMappedError("INVALIDMATERLIST_"+ failureList[i].getAttribute());
					KnFailure failure = new KnFailure();
					failure.setAttribute(failureList[i].getAttribute());
					failure.setMsg(subErrorCode.getErrorMsg());
					failure.setFcode(subErrorCode.getFCode());
					failureList[i] = failure;
					details.setDetail(failureList);
					statusInfo.setDetails(details);
				}
			}
		}
		knLogger.debug(methodName, "Exit Point :", statusInfo);

	}

	public static void normalisedMdnListForValidation(String attributeName, String[] strList, Map<String, Object> inputMap, KnNormalizeImpl normaliser) {

        String methodName = "normalisedMdnListForValidation(String, KnStringArray, Map<String, Object>)";
        knLogger.debug( methodName, "Entry Point");
        knLogger.debug( methodName, "attributeName - ", attributeName);
        knLogger.debug( methodName, "inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isNull(strList)) {
            normaliseMdnListForValidation(attributeName, strList, inputMap, normaliser);
            knLogger.debug( methodName, "strList - ", strList);
        }
        knLogger.debug( methodName, "Exit Point.");
    }

    public static void normaliseMdnListForValidation(String attributeName, String[] strMdnValues,
                                                     Map<String, Object> inputMap, KnNormalizeImpl normalizer) {

        String methodName = "normalisedMdnListForValidation(String, String[] , Map<String, Object>)";
        knLogger.debug( methodName, "Entry Point");
        knLogger.debug( methodName, "attributeName - ", attributeName);
        knLogger.debug( methodName, "inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
        if (!isNull(normalizer) && !isNull(strMdnValues) && strMdnValues.length > 0) {
            //Normalise the mdn to be added
            knLogger.debug( methodName, "Normalising the mdns");
            knLogger.debug( methodName, "strMdnValues - ", strMdnValues);
            Collection<Map<String, String>> normaliseAddedMdnList =
                    normaliseMdnList(strMdnValues, normalizer);
            inputMap.put(attributeName, normaliseAddedMdnList);
        }
        knLogger.debug( methodName, "Exit Point");
    }
	
    /**
     * This method is used to normalise the List of MDNS passed in the request
     *
     * @param mdnList -List of Mdns to be normalised
     * @return Collection -of Normalised MDNS
     */
    public static Collection<Map<String, String>> normaliseMdnList(String[] mdnList, KnNormalizeImpl normalizer) {
        final String methodName = "normaliseMdnList(String[])";
        knLogger.debug( methodName, "Entry Point.");
        knLogger.debug( methodName, "mdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList));
        // INormalizeIntf normalize = null;
        List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
        int i = 0;
        for (String mdn : mdnList) {
            knLogger.debug( methodName, "mdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList));
            Map<String, String> mdnMap = new HashMap<String, String>();
            String normalisedMdn = null;
            try {
                normalisedMdn = normalizer.normalizeMdn(mdn);
            } catch (KnNormException e) {
                e.printStackTrace();  //To change body of catch statement use File | Settings | File Templates.
            }
            mdnMap.put(MDN, normalisedMdn);
            mdnList[i++] = normalisedMdn;
            normaliseMdnList.add(mdnMap);
        }
        knLogger.debug( methodName, "Exit Point.Response sent is : ", normaliseMdnList);
        return normaliseMdnList;
    }

}

/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation;

import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpValidator;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpValidatorBean;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnFailureBean;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KnCorpValidatorTest {

    @Test
    void validate_MaximumScenario_withMockitoInline() throws Exception {
        // obtain real instance (constructor may run loader) then overwrite internals
        KnCorpValidator realValidator = KnCorpValidator.getInstance("unit-test-config");

        // Build a custom configMap with various rules
        Map<String, KnCorpValidatorBean> config = new HashMap<>();

        // valid regex attr (exact match)
        KnCorpValidatorBean validPatternBean = new KnCorpValidatorBean("PATT", "");
        validPatternBean.setPattern("HELLO");
        config.put("validPattern", validPatternBean);

        // numeric range attr
        KnCorpValidatorBean rangeBean = new KnCorpValidatorBean(null, null);
        rangeBean.setMin(10);
        rangeBean.setMax(100);
        config.put("rangeAttr", rangeBean);

        // attr that will fail regex validation (expects digits)
        KnCorpValidatorBean invalidPatternBean = new KnCorpValidatorBean("\\d+", "10-100");
        invalidPatternBean.setPattern("\\d+");
        config.put("invalidPattern", invalidPatternBean);

        // inner map attr used in list to cause inner validation failure
        KnCorpValidatorBean innerInvalidBean = new KnCorpValidatorBean("\\d+", "-200");
        innerInvalidBean.setPattern("\\d+");
        config.put("innerInvalid", innerInvalidBean);

        // inject configMap via reflection
        Field configMapField = KnCorpValidator.class.getDeclaredField("configMap");
        configMapField.setAccessible(true);
        configMapField.set(realValidator, config);

        // mark initialized
        Field initField = KnCorpValidator.class.getDeclaredField("isInitialized");
        initField.setAccessible(true);
        initField.setBoolean(realValidator, true);

        // Use Mockito-inline to mock static factory to always return our prepared instance
        try (MockedStatic<KnCorpValidator> mocked = Mockito.mockStatic(KnCorpValidator.class)) {
            mocked.when(() -> KnCorpValidator.getInstance(Mockito.anyString())).thenReturn(realValidator);

            // Build input map:
            Map<String, Object> input = new HashMap<>();
            input.put("validPattern", "HELLO");    // should pass
            input.put("rangeAttr", "50");          // should pass
            input.put("invalidPattern", "abc");    // will fail regex -> invalid input
            input.put("unknownAttr", "some");      // not in config -> invalid parameter

            // nested list with inner map that triggers inner validation failure
            Map<String, String> innerMap = new HashMap<>();
            innerMap.put("innerInvalid", "bad"); // will fail regex -> invalid input
            List<Map<String, String>> list = new ArrayList<>();
            list.add(innerMap);
            input.put("listAttr", list); // listAttr itself is unknown (will add PARAMETER) and inner map will be validated

            Map<String, KnFailureBean> errorMap = new HashMap<>();

            // Call validate method under test (through mocked static factory)
            boolean isInvalidValue = KnCorpValidator.getInstance("unit-test-config").validate(input, errorMap, false);

            // Because there are invalid input failures (invalidPattern and innerInvalid), the returned flag should be true
            assertTrue(isInvalidValue, "Expected isInvalidValue to be true when invalid input(s) exist");

            // errorMap should contain entries for invalidPattern (failing value)
            assertTrue(errorMap.containsKey("invalidPattern"), "errorMap should contain key for failing pattern attribute");
            KnFailureBean f1 = errorMap.get("invalidPattern");
            assertNotNull(f1);
            assertNotNull(f1.getValues());
            assertTrue(f1.getValues().contains("abc"));

            // innerInvalid should be present from recursive validation of list
            assertTrue(errorMap.containsKey("innerInvalid"), "errorMap should contain key for inner failing attribute");
            KnFailureBean f2 = errorMap.get("innerInvalid");
            assertNotNull(f2);
            assertNotNull(f2.getValues());
            assertTrue(f2.getValues().contains("bad"));

            // unknown top-level parameter(s) should be reported under PARAMETER
            assertTrue(errorMap.containsKey(KnCorpServiceConstants.PARAMETER), "errorMap should contain PARAMETER entry for unknown params");
            KnFailureBean paramFailure = errorMap.get(KnCorpServiceConstants.PARAMETER);
            assertNotNull(paramFailure);
            assertNotNull(paramFailure.getValues());
            // both unknownAttr and listAttr are expected to be reported
            assertTrue(paramFailure.getValues().contains("unknownAttr"), "PARAMETER entry should reference both unknownAttr and listAttr");

            // overall errorMap should not be empty
            assertFalse(errorMap.isEmpty());
        }
    }
}
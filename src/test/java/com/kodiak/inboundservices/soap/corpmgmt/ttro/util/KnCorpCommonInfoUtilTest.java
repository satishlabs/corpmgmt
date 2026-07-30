/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class KnCorpCommonInfoUtilTest {

    @Test
    void testReplaceContactWithValue_NullString() {
        String result = KnCorpCommonInfoUtil.replaceContactWithValue(null, "CONSTANT", "VALUE");
        assertEquals("", result);
    }

    @Test
    void testReplaceContactWithValue_EmptyString() {
        String result = KnCorpCommonInfoUtil.replaceContactWithValue("", "CONSTANT", "VALUE");
        assertEquals("", result);
    }

    @Test
    void testReplaceContactWithValue_ValidReplacement() {
        String result = KnCorpCommonInfoUtil.replaceContactWithValue("This is a CONSTANT", "CONSTANT", "VALUE");
        assertEquals("This is a VALUE", result);
    }

    @Test
    void testReplaceContactWithValue_NoMatch() {
        String result = KnCorpCommonInfoUtil.replaceContactWithValue("This is a test", "CONSTANT", "VALUE");
        assertEquals("This is a test", result);
    }

    @Test
    void testFormCommaSeperatedQuesMarks_EmptyCollection() {
        String result = KnCorpCommonInfoUtil.formCommaSeperatedQuesMarks(Collections.emptyList());
        assertEquals("", result);
    }

    @Test
    void testFormCommaSeperatedQuesMarks_SingleElement() {
        String result = KnCorpCommonInfoUtil.formCommaSeperatedQuesMarks(Collections.singletonList("12345"));
        assertEquals("?", result);
    }

    @Test
    void testFormCommaSeperatedQuesMarks_MultipleElements() {
        String result = KnCorpCommonInfoUtil.formCommaSeperatedQuesMarks(Arrays.asList("12345", "67890", "54321"));
        assertEquals("?,?,?", result);
    }
}
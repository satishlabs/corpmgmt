/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation;

import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpValidatorBean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KnCorpValidatorBeanTest {

    @Test
    void constructor_emptyRange_leavesDefaults() {
        KnCorpValidatorBean bean = new KnCorpValidatorBean("PATT", "");
        assertEquals("PATT", bean.getPattern());
        assertEquals(-1, bean.getMin());
        assertEquals(-1, bean.getMax());
    }

    @Test
    void constructor_singleNumber_setsMaxAndMinZero() {
        KnCorpValidatorBean bean = new KnCorpValidatorBean("P", "50");
        assertEquals("P", bean.getPattern());
        assertEquals(0, bean.getMin());
        assertEquals(50, bean.getMax());
    }

    @Test
    void constructor_minMaxRange_setsBoth() {
        KnCorpValidatorBean bean = new KnCorpValidatorBean("X", "10-100");
        assertEquals("X", bean.getPattern());
        assertEquals(10, bean.getMin());
        assertEquals(100, bean.getMax());
    }

    @Test
    void constructor_leadingDash_setsMinZero_andMax() {
        KnCorpValidatorBean bean = new KnCorpValidatorBean("Y", "-200");
        assertEquals("Y", bean.getPattern());
        assertEquals(0, bean.getMin());
        assertEquals(200, bean.getMax());
    }

    @Test
    void constructor_malformedMin_parseThrows_keepsMinDefault_butSetsMax() {
        KnCorpValidatorBean bean = new KnCorpValidatorBean("Z", "bad-200");
        assertEquals("Z", bean.getPattern());

        // max parsed successfully, min parsing failed -> min remains default (-1)
        assertEquals(-1, bean.getMin());
        assertEquals(200, bean.getMax());
    }

    @Test
    void constructor_malformedMax_parseThrows_keepsMaxDefault_butSetsMin() {
        KnCorpValidatorBean bean = new KnCorpValidatorBean("W", "200-bad");
        assertEquals("W", bean.getPattern());

        // min parsed successfully, max parsing failed -> max remains default (-1)
        assertEquals(200, bean.getMin());
        assertEquals(-1, bean.getMax());
    }

}
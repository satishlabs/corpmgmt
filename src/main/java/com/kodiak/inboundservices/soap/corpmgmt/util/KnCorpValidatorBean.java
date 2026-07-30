/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpRangeValidator.java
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
public class KnCorpValidatorBean {

    private String pattern;
    private long min = -1;
    private long max = -1;

    public KnCorpValidatorBean(String pattern, String range) {
        this.pattern = pattern;
        //System.out.println("range value Long - " + range);
        if (range != null && !range.equals("")) {
            range = range.trim();
            if (range.indexOf("-") == -1) {
                try {
                    setMax(Long.parseLong(range));
                    setMin(0);
                } catch (NumberFormatException ne) {
                    //System.out.println("Number format Exception");
                }
            } else {
                String[] minMax = range.split("-");
                if (minMax.length == 2) {
                    //System.out.println("MAx value - " + minMax[0]);
                    //System.out.println("MAx value - " + minMax[1]);
                   // System.out.println(!minMax[1].trim().equals(""));
                    if (!minMax[1].trim().equals("")) {
                        //System.out.println("MAx value Setting- " + minMax[1]);
                        try {
                            //System.out.println("Call setMax- " + minMax[1]);
                            setMax(Long.parseLong(minMax[1].trim()));
                            //System.out.println("After Call setMax- " + minMax[1]);
                        } catch (NumberFormatException ne) {
                            //System.out.println("Exception - " + ne);
                        }

                        if (!minMax[0].trim().equals("")) {
                            //System.out.println("MIn value Setting- " + minMax[0]);
                            try {
                                setMin(Long.parseLong(minMax[0].trim()));
                            } catch (NumberFormatException ne) {
                                //System.out.println("Number format Exception");
                            }
                        } else {
                            setMin(0);
                        }
                    }
                }
            }
        }
        //System.out.println("Validator Bean - " + this);
    }

    public String getPattern() {
        return pattern;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    public long getMin() {
        return min;
    }

    public void setMin(long min) {
        //System.out.println("Set Min - " + min);
        this.min = min;
    }

    public long getMax() {
        return max;
    }

    public void setMax(long max) {
        //System.out.println("Set Max - " + max);
        this.max = max;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(40);
        sb.append("Pattern - ").append(pattern)
                .append(", Min - ").append(min)
                .append(", Max - ").append(max);
        return sb.toString();
    }

//    public static void main(String[] args) {
//        System.out.println(new KnCorpValidatorBean("xyz", ""));
//    }
}

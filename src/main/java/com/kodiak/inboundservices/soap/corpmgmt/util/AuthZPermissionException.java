package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.common.exception.KnException;

public class AuthZPermissionException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String code;
    public AuthZPermissionException(String code, String message) {
        super(message);
        this.code = code;
    }



    public String getCode() {
        return code;
    }
}

package com.campusreuse.common.exception;

/**
 * 信用分不足异常
 * 
 * @author campusreuse
 */
public class CreditLimitException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected String message;

    public CreditLimitException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}

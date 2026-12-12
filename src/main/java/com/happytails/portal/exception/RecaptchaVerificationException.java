package com.happytails.portal.exception;

public class RecaptchaVerificationException extends RuntimeException {
    public RecaptchaVerificationException(String message) {
        super(message);
    }
}

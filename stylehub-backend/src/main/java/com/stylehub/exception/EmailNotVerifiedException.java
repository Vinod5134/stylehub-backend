package com.stylehub.exception;

@SuppressWarnings("serial")
public class EmailNotVerifiedException extends RuntimeException {

    public EmailNotVerifiedException(String message) {

        super(message);
    }

}

package com.stylehub.exception;


@SuppressWarnings("serial")
public class CategoryAlreadyExistsException extends RuntimeException {

    public CategoryAlreadyExistsException(String message) {
        super(message);
    }

}

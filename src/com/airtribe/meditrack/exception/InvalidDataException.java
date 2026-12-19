package com.airtribe.meditrack.exception;

import java.time.format.DateTimeParseException;

public class InvalidDataException extends Exception {

    private String errorMsg;
    private String field;


    public InvalidDataException(String field, String errorMsg,Throwable cause) {
        super(errorMsg,cause);
        this.field = field;
        this.errorMsg = errorMsg;
    }

    public InvalidDataException(String field, String errorMsg) {
        super(errorMsg);
        this.field = field;
        this.errorMsg = errorMsg;
    }
    public String getField() {
        return field;
    }

    public String getErrorMsg() {
        return errorMsg;
    }
}

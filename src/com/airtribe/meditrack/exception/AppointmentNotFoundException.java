package com.airtribe.meditrack.exception;


public class AppointmentNotFoundException extends Exception {

    private String errorMsg;



    public AppointmentNotFoundException( String errorMsg) {
        super(errorMsg);
        this.errorMsg = errorMsg;
    }

}


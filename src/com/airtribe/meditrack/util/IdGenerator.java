package com.airtribe.meditrack.util;

public class IdGenerator {
    private static int id = 100;

    public int generatePatientId(){
        return ++id;
    }
}

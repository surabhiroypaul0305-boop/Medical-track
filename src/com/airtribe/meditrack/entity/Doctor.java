package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person implements Cloneable{
    private int doctorId;
    private String department;

    public Doctor(int id, String personName, String personEmail, String personMobile, int age) throws InvalidDataException {
        super(id, personName, personEmail, personMobile, age);
    }


    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) throws InvalidDataException {
        Validator.requireNotBlank(department,"Department");

        this.department = department;
    }
    @Override
    public Doctor clone() {
        try {
            Doctor copy = (Doctor) super.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    // shallow version, kept only to demonstrate the difference
    public Doctor shallowCopy() {
        try {
            return (Doctor) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}

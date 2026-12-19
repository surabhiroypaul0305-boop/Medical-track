package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person implements Cloneable{
    private specializationEnum specialization;

    public Doctor(int id, String personName, String personEmail, String personMobile, int age,
                  specializationEnum specialization) throws InvalidDataException {
        super(id, personName, personEmail, personMobile, age);
        setSpecialization(specialization);
    }

    public specializationEnum getSpecialization() {
        return specialization;
    }

    public void setSpecialization(specializationEnum specialization) throws InvalidDataException {
        Validator.requireNonNull(specialization, "Specialization");
        this.specialization = specialization;
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Specialization: " + specialization.getSpecializationDesc());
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

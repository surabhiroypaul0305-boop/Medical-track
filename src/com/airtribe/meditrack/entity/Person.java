package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

public class Person extends MedicalEntity {
    private String personName;
    private String personEmail;
    private String personMobile;
    private int age;

    public Person(int id ,String personName, String personEmail, String personMobile, int age) throws InvalidDataException {
        super(id);
        this.personName = personName;
        this.personEmail = personEmail;
        this.personMobile = personMobile;
        this.age = age;
    }

    public String getPersonName() {
        return personName;
    }

    public void setPersonName(String personName) throws InvalidDataException {
        Validator.requireNotBlank(personName,"Name");
        this.personName = personName;
    }

    public String getPersonEmail() {
        return personEmail;
    }

    public void setPersonEmail(String personEmail) throws InvalidDataException {
        Validator.validateEmail(personEmail,"Email");
        this.personEmail = personEmail;
    }

    public String getPersonMobile() {
        return personMobile;
    }

    public void setPersonMobile(String personMobile) throws InvalidDataException {
        Validator.validatePhone(personMobile,"Phone Number");

        this.personMobile = personMobile;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) throws InvalidDataException {
        Validator.validateAge(age,"Age");

        this.age = age;
    }

    @Override
    public void displayDetails() {
        System.out.println("ID: " + getId());
        System.out.println("Name: " + personName);
        System.out.println("Email: " + personEmail);
        System.out.println("Mobile: " + personMobile);
        System.out.println("Age: " + age);
    }
}

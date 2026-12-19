package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patient extends Person implements Cloneable{
    private String room;
    private String problem;
    private List<String> medicalHistory = new ArrayList<>();

    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);   // read-only view
    }

    public Patient(int id, String personName, String personEmail, String personMobile, int age)
            throws InvalidDataException {
        super(id, personName, personEmail, personMobile, age);
    }

    public Patient(int id, String personName, String personEmail, String personMobile, int age,
                   String room, String problem) throws InvalidDataException {
        this(id, personName, personEmail, personMobile, age);   // calls the constructor above
        setRoom(room);
        setProblem(problem);
    }


    public String getRoom() {
        return room;
    }

    public void setRoom(String room) throws InvalidDataException {
        Validator.requireNotBlank(room, "Room");
        this.room = room;
    }

    public String getProblem() {
        return problem;
    }

    public void setProblem(String problem) throws InvalidDataException {
        Validator.requireNotBlank(problem, "Problem");
        this.problem = problem;
    }
    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();                  // copies every field, but the list reference is shared
            copy.medicalHistory = new ArrayList<>(medicalHistory);   // the copy gets its own list
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);                             // cannot happen: Patient implements Cloneable
        }
    }

    // shallow version, kept only to demonstrate the difference
    public Patient shallowCopy() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
    public void addMedicalHistory(String entry) throws InvalidDataException {
        Validator.requireNotBlank(entry, "Medical history entry");
        medicalHistory.add(entry);
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Room: " + room);
        System.out.println("Problem: " + problem);
    }
}

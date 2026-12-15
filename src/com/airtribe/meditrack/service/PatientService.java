package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;

import java.util.ArrayList;
import java.util.List;

public class PatientService {
    private final DataStore<Patient> store = new DataStore<>();

    public void addPatient(Patient p) throws InvalidDataException {
        store.add(p);
    }
    public List<Patient> searchPatient(int id){
        List<Patient> result = new ArrayList<>();
        store.findById(id).ifPresent(result :: add);
        return result;
    }
    public List<Patient> searchPatient(String name){
        if(name == null || name.isBlank()){
            return new ArrayList<>();
        }
        String nameValue = name.trim().toLowerCase();
        return store.findAll(p -> p.getPersonName().toLowerCase().contains(nameValue));
    }
    public List<Patient> searchPatient(int minAge, int maxAge) {
        return store.findAll(p -> p.getAge() >= minAge && p.getAge() <= maxAge);
    }
}

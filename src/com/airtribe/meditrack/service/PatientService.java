package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.List;

public class PatientService implements Searchable<Patient> {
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
    @Override
    public List<Patient> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>();
        }
        String k = keyword.trim();
        return store.findAll(p -> containsIgnoreCase(p.getPersonName(), k)
                || containsIgnoreCase(p.getProblem(), k)
                || containsIgnoreCase(p.getRoom(), k));
    }
    public Patient getPatient(int id) throws InvalidDataException {
        return store.findById(id)
                .orElseThrow(() -> new InvalidDataException("Patient", "No patient with id " + id));
    }
    public List<Patient> getAllPatients() {
        return store.getAll();
    }

    public void updatePatient(int id, String name, String email, String mobile, int age)
            throws InvalidDataException {
        Patient p = getPatient(id);
        // check every value first, so a bad value cannot leave the patient half-updated
        Validator.requireNotBlank(name, "Name");
        Validator.validateEmail(email, "Email");
        Validator.validatePhone(mobile, "Phone Number");
        Validator.validateAge(age, "Age");
        p.setPersonName(name);
        p.setPersonEmail(email);
        p.setPersonMobile(mobile);
        p.setAge(age);
    }

    public void deletePatient(int id) throws InvalidDataException {
        if (!store.remove(id)) {
            throw new InvalidDataException("Patient", "No patient with id " + id);
        }
    }
}

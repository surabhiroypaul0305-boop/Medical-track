package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.specializationEnum;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DoctorService implements Searchable {
    private final DataStore<Doctor> store = new DataStore<>();

    public void addDoctor(Doctor d) throws InvalidDataException {
        store.add(d);
    }

    public List<Doctor> searchDoctor(int id){
        List<Doctor> result = new ArrayList<>();
        store.findById(id).ifPresent(result :: add);
        return result;
    }
    public List<Doctor> searchDoctorByName(String name){
        if(name == null || name.isBlank()){
            return new ArrayList<>();
        }
        String nameValue = name.trim().toLowerCase();
        return store.findAll(p -> p.getPersonName().toLowerCase().contains(nameValue));
    }
    public List<Doctor> searchDoctorByAge(int minAge, int maxAge) {
        return store.findAll(p -> p.getAge() >= minAge && p.getAge() <= maxAge);
    }
    @Override
    public List<Doctor> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>();
        }
        String k = keyword.trim();
        return store.findAll(d -> containsIgnoreCase(d.getPersonName(), k)
                || containsIgnoreCase(d.getSpecialization().getSpecializationDesc(), k));
    }
    public Doctor getDoctor(int id) throws InvalidDataException {
        return store.findById(id)
                .orElseThrow(() -> new InvalidDataException("Doctor", "No doctor with id " + id));
    }
    public List<Doctor> getAllDoctors() {
        return store.getAll();
    }

    public void updateDoctor(int id, String name, String email, String mobile, int age,
                             specializationEnum specialization) throws InvalidDataException {
        Doctor d = getDoctor(id);
        // check every value first, so a bad value cannot leave the doctor half-updated
        Validator.requireNotBlank(name, "Name");
        Validator.validateEmail(email, "Email");
        Validator.validatePhone(mobile, "Phone Number");
        Validator.validateAge(age, "Age");
        Validator.requireNonNull(specialization, "Specialization");
        d.setPersonName(name);
        d.setPersonEmail(email);
        d.setPersonMobile(mobile);
        d.setAge(age);
        d.setSpecialization(specialization);
    }

    public void deleteDoctor(int id) throws InvalidDataException {
        if (!store.remove(id)) {
            throw new InvalidDataException("Doctor", "No doctor with id " + id);
        }
    }

    // stream: filter
    public List<Doctor> getDoctorsBySpecialization(specializationEnum specialization) {
        return store.getAll().stream()
                .filter(d -> d.getSpecialization() == specialization)
                .collect(Collectors.toList());
    }

    // stream: average of the doctors' fees (0 when there are no doctors)
    public double getAverageFee() {
        return store.getAll().stream()
                .mapToInt(d -> d.getSpecialization().getFees())
                .average()
                .orElse(0);
    }
}

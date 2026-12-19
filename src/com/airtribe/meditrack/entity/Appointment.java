package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

import javax.xml.crypto.Data;
import java.time.LocalDateTime;
import java.util.Date;

public class Appointment extends MedicalEntity implements Cloneable{
    private LocalDateTime time;
    private AppointmentStatus  appointmentStatus;
    private String duration;
    private Patient Patient;
    private Doctor Doctor;


    public Appointment(int id, LocalDateTime time,
                       AppointmentStatus appointmentStatus, String duration,
                       Patient patientName, Doctor doctorName) throws InvalidDataException {


        super(id);
        setTime(time);
        setAppointmentStatus(appointmentStatus);
        setDuration(duration);
        setPatientName(patientName);
        setDoctorName(doctorName);
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) throws InvalidDataException {
        Validator.requireNonNull(time, "Appointment time");
        this.time = time;

    }

    public AppointmentStatus getAppointmentStatus() {
        return appointmentStatus;
    }

    public void setAppointmentStatus(AppointmentStatus appointmentStatus) throws InvalidDataException {
        Validator.requireNonNull(appointmentStatus, "Status");
        this.appointmentStatus = appointmentStatus;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) throws InvalidDataException {
        Validator.requireNotBlank(duration, "Duration");
        this.duration = duration;

    }

    public Patient getPatientName() {
        return Patient;
    }

    public void setPatientName(Patient patientName) throws InvalidDataException {
        Validator.requireNonNull(patientName, "Patient");
        this.Patient = patientName;
    }

    public Doctor getDoctorName() {
        return Doctor;
    }

    public void setDoctorName(Doctor doctorName) throws InvalidDataException {
        Validator.requireNonNull(doctorName, "Doctor");
        Doctor = doctorName;
    }
    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.Patient = Patient.clone();
            copy.Doctor = Doctor.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
    public Appointment shallowCopy() {
        try {
            return (Appointment) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public void displayDetails() {
        System.out.println("ID: " + getId());
        System.out.println("Appointment Status: " + appointmentStatus);
        System.out.println("Duration: " + duration);
        System.out.println("patientName: " + Patient.getPersonName());
        System.out.println("DoctorName: " + Doctor.getPersonName());

    }
}

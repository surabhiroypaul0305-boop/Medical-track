package com.airtribe.meditrack.entity;

import javax.xml.crypto.Data;
import java.time.LocalDateTime;
import java.util.Date;

public class Appointment extends MedicalEntity implements Cloneable{
    private int appointmentId;
    private LocalDateTime time;
    private String  appointmentStatus;
    private String duration;
    private String patientName;
    private String DoctorName;


    public Appointment(int id, int appointmentId, LocalDateTime time, String appointmentStatus, String duration, String patientName, String doctorName) {
        super(id);
        this.appointmentId = appointmentId;
        this.time = time;
        this.appointmentStatus = appointmentStatus;
        this.duration = duration;
        this.patientName = patientName;
        DoctorName = doctorName;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public String getAppointmentStatus() {
        return appointmentStatus;
    }

    public void setAppointmentStatus(String appointmentStatus) {
        this.appointmentStatus = appointmentStatus;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return DoctorName;
    }

    public void setDoctorName(String doctorName) {
        DoctorName = doctorName;
    }
    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public void displayDetails() {
        System.out.println("ID: " + getId());
        System.out.println("Appointment Id: " + appointmentId);
        System.out.println("Appointment Status: " + appointmentStatus);
        System.out.println("Duration: " + duration);
        System.out.println("patientName: " + patientName);
        System.out.println("DoctorName: " + DoctorName);

    }
}

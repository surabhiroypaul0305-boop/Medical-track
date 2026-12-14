package com.airtribe.meditrack.entity;

import javax.xml.crypto.Data;
import java.time.LocalDateTime;
import java.util.Date;

public class Appointment {
    private int appointmentId;
    private LocalDateTime time;
    private String  appointmentStatus;
    private String duration;
    private String patientName;
    private String DoctorName;
}

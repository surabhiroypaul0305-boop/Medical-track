package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.BillType;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AppointmentService {
    private final DataStore<Appointment> store = new DataStore<>();
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentService(PatientService patientService, DoctorService doctorService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    public Appointment createAppointment(int patientId, int doctorId, LocalDateTime time, String duration)
            throws InvalidDataException {
        Patient patient = patientService.getPatient(patientId);
        Doctor doctor = doctorService.getDoctor(doctorId);
        if (isDoctorBooked(doctorId, time)) {
            throw new InvalidDataException("Appointment time",
                    doctor.getPersonName() + " is already booked at " + time);
        }
        Appointment appointment = new Appointment(IdGenerator.getInstance().generateId(), time,
                AppointmentStatus.PENDING, duration, patient, doctor);
        store.add(appointment);
        return appointment;
    }

    // same doctor at the same start time; a cancelled appointment does not block the slot
    private boolean isDoctorBooked(int doctorId, LocalDateTime time) {
        return !store.findAll(a -> a.getDoctorName().getId() == doctorId
                && a.getTime().equals(time)
                && a.getAppointmentStatus() != AppointmentStatus.CANCELLED).isEmpty();
    }

    public Appointment getAppointment(int id) throws AppointmentNotFoundException {
        return store.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException("No appointment with id " + id));
    }

    public List<Appointment> getAllAppointments() {
        return store.getAll();
    }

    // the appointment stays in the store with status CANCELLED, so the history is kept
    public Appointment cancelAppointment(int id) throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointment(id);
        if (appointment.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Status", "Appointment " + id + " is already cancelled");
        }
        appointment.setAppointmentStatus(AppointmentStatus.CANCELLED);
        return appointment;
    }

    // consultation bill: the doctor's fee comes from the Specialization enum
    public BillSummary generateBill(int appointmentId)
            throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = billableAppointment(appointmentId);
        Bill bill = BillFactory.createBill(BillType.CONSULTATION,
                appointment.getPatientName().getPersonName(),
                appointment.getDoctorName().getSpecialization().getFees(), 0);
        return bill.generateBill();
    }

    // insured bill: the insurer pays coveragePercent of the fee
    public BillSummary generateBill(int appointmentId, double coveragePercent)
            throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = billableAppointment(appointmentId);
        Bill bill = BillFactory.createBill(BillType.INSURED,
                appointment.getPatientName().getPersonName(),
                appointment.getDoctorName().getSpecialization().getFees(), coveragePercent);
        return bill.generateBill();
    }

    private Appointment billableAppointment(int id) throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointment(id);
        if (appointment.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Status", "Appointment " + id + " is cancelled and cannot be billed");
        }
        return appointment;
    }

    // stream: groups the active (not cancelled) appointments by doctor and counts them
    public Map<Doctor, Long> getAppointmentsPerDoctor() {
        return store.getAll().stream()
                .filter(a -> a.getAppointmentStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(Appointment::getDoctorName, LinkedHashMap::new, Collectors.counting()));
    }
}

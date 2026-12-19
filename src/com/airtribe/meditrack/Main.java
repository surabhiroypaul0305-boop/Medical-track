package com.airtribe.meditrack;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.specializationEnum;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.AppConfig;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static final PatientService patients = new PatientService();
    private static final DoctorService doctors = new DoctorService();
    private static final AppointmentService appointments = new AppointmentService(patients, doctors);

    public static void main(String[] args) {
        for (String arg : args) {
            if (arg.equals("--loadData")) {
                AppConfig.getInstance().setLoadDataOnStart(true);
            }
        }
        if (AppConfig.getInstance().isLoadDataOnStart()) {
            loadSampleData();
        }
        System.out.println("=== " + AppConfig.getInstance().getAppName() + " ===");
        try {
            boolean running = true;
            while (running) {
                System.out.println();
                System.out.println("1. Patients  2. Doctors  3. Appointments  4. Billing  5. Search  6. Reports  0. Exit");
                switch (readInt("Choose: ")) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 3 -> appointmentMenu();
                    case 4 -> billingMenu();
                    case 5 -> searchMenu();
                    case 6 -> reportsMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Input closed.");
        }
        System.out.println("Goodbye.");
    }

    // ---------- menus ----------

    private static void patientMenu() {
        System.out.println("-- Patients: 1. Add  2. View all  3. Update  4. Delete  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> addPatient();
                case 2 -> printPatients(patients.getAllPatients());
                case 3 -> updatePatient();
                case 4 -> {
                    patients.deletePatient(readInt("Patient id: "));
                    System.out.println("Patient deleted.");
                }
                case 0 -> { }
                default -> System.out.println("Invalid choice.");
            }
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void doctorMenu() {
        System.out.println("-- Doctors: 1. Add  2. View all  3. Update  4. Delete  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> addDoctor();
                case 2 -> printDoctors(doctors.getAllDoctors());
                case 3 -> updateDoctor();
                case 4 -> {
                    doctors.deleteDoctor(readInt("Doctor id: "));
                    System.out.println("Doctor deleted.");
                }
                case 0 -> { }
                default -> System.out.println("Invalid choice.");
            }
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void appointmentMenu() {
        System.out.println("-- Appointments: 1. Create  2. View all  3. View one  4. Cancel  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> createAppointment();
                case 2 -> printAppointments(appointments.getAllAppointments());
                case 3 -> printAppointments(List.of(appointments.getAppointment(readInt("Appointment id: "))));
                case 4 -> {
                    appointments.cancelAppointment(readInt("Appointment id: "));
                    System.out.println("Appointment cancelled.");
                }
                case 0 -> { }
                default -> System.out.println("Invalid choice.");
            }
        } catch (InvalidDataException | AppointmentNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void billingMenu() {
        System.out.println("-- Billing: 1. Consultation bill  2. Insured bill  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> printBill(appointments.generateBill(readInt("Appointment id: ")));
                case 2 -> {
                    int id = readInt("Appointment id: ");
                    double coverage = readDouble("Insurance coverage % (0-100): ");
                    printBill(appointments.generateBill(id, coverage));
                }
                case 0 -> { }
                default -> System.out.println("Invalid choice.");
            }
        } catch (InvalidDataException | AppointmentNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchMenu() {
        System.out.println("-- Search: 1. Patient by id  2. Patient by name  3. Patient by age range"
                + "  4. Patient by keyword  5. Doctor by name  6. Doctor by keyword  0. Back");
        switch (readInt("Choose: ")) {
            case 1 -> printPatients(patients.searchPatient(readInt("Patient id: ")));
            case 2 -> printPatients(patients.searchPatient(readLine("Name: ")));
            case 3 -> printPatients(patients.searchPatient(readInt("Min age: "), readInt("Max age: ")));
            case 4 -> printPatients(patients.search(readLine("Keyword: ")));
            case 5 -> printDoctors(doctors.searchDoctorByName(readLine("Name: ")));
            case 6 -> printDoctors(doctors.search(readLine("Keyword: ")));
            case 0 -> { }
            default -> System.out.println("Invalid choice.");
        }
    }

    private static void reportsMenu() {
        System.out.println("-- Reports: 1. Doctors by specialization  2. Average doctor fee"
                + "  3. Appointments per doctor  0. Back");
        try {
            switch (readInt("Choose: ")) {
                case 1 -> printDoctors(doctors.getDoctorsBySpecialization(chooseSpecialization()));
                case 2 -> System.out.printf("Average fee: %.2f%n", doctors.getAverageFee());
                case 3 -> printAppointmentsPerDoctor();
                case 0 -> { }
                default -> System.out.println("Invalid choice.");
            }
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------- actions ----------

    private static void addPatient() throws InvalidDataException {
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String mobile = readLine("Mobile (10 digits): ");
        int age = readInt("Age: ");
        Patient p = new Patient(IdGenerator.getInstance().generateId(), name, email, mobile, age);
        String room = readLine("Room (Enter to skip): ");
        String problem = readLine("Problem (Enter to skip): ");
        if (!room.isBlank()) {
            p.setRoom(room);
        }
        if (!problem.isBlank()) {
            p.setProblem(problem);
        }
        patients.addPatient(p);
        System.out.println("Patient added with id " + p.getId());
    }

    private static void updatePatient() throws InvalidDataException {
        int id = readInt("Patient id: ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String mobile = readLine("Mobile (10 digits): ");
        int age = readInt("Age: ");
        patients.updatePatient(id, name, email, mobile, age);
        System.out.println("Patient updated.");
    }

    private static void addDoctor() throws InvalidDataException {
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String mobile = readLine("Mobile (10 digits): ");
        int age = readInt("Age: ");
        specializationEnum specialization = chooseSpecialization();
        Doctor d = new Doctor(IdGenerator.getInstance().generateId(), name, email, mobile, age, specialization);
        doctors.addDoctor(d);
        System.out.println("Doctor added with id " + d.getId());
    }

    private static void updateDoctor() throws InvalidDataException {
        int id = readInt("Doctor id: ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String mobile = readLine("Mobile (10 digits): ");
        int age = readInt("Age: ");
        specializationEnum specialization = chooseSpecialization();
        doctors.updateDoctor(id, name, email, mobile, age, specialization);
        System.out.println("Doctor updated.");
    }

    private static void createAppointment() throws InvalidDataException {
        int patientId = readInt("Patient id: ");
        int doctorId = readInt("Doctor id: ");
        LocalDateTime time = DateUtil.parseDateTime(readLine("Date and time (yyyy-MM-dd HH:mm): "));
        String duration = readLine("Duration (Enter for " + AppConfig.getInstance().getDefaultDuration() + "): ");
        if (duration.isBlank()) {
            duration = AppConfig.getInstance().getDefaultDuration();
        }
        Appointment a = appointments.createAppointment(patientId, doctorId, time, duration);
        System.out.println("Appointment created with id " + a.getId());
    }

    private static specializationEnum chooseSpecialization() throws InvalidDataException {
        specializationEnum[] all = specializationEnum.values();
        for (int i = 0; i < all.length; i++) {
            System.out.println((i + 1) + ". " + all[i].getSpecializationDesc() + " (fee " + all[i].getFees() + ")");
        }
        int choice = readInt("Specialization number: ");
        if (choice < 1 || choice > all.length) {
            throw new InvalidDataException("Specialization", "Choose a number from 1 to " + all.length);
        }
        return all[choice - 1];
    }

    // ---------- printing ----------

    private static void printPatients(List<Patient> list) {
        if (list.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        for (Patient p : list) {
            System.out.println(p.getId() + " | " + p.getPersonName() + " | age " + p.getAge() + " | "
                    + p.getPersonMobile() + " | room " + dash(p.getRoom()) + " | problem " + dash(p.getProblem()));
        }
    }

    private static void printDoctors(List<Doctor> list) {
        if (list.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        for (Doctor d : list) {
            System.out.println(d.getId() + " | " + d.getPersonName() + " | age " + d.getAge() + " | "
                    + d.getSpecialization().getSpecializationDesc() + " (fee " + d.getSpecialization().getFees() + ")");
        }
    }

    private static void printAppointments(List<Appointment> list) {
        if (list.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment a : list) {
            System.out.println(a.getId() + " | " + a.getPatientName().getPersonName() + " | "
                    + a.getDoctorName().getPersonName() + " | " + DateUtil.format(a.getTime()) + " | "
                    + a.getDuration() + " | " + a.getAppointmentStatus());
        }
    }

    private static void printAppointmentsPerDoctor() {
        Map<Doctor, Long> perDoctor = appointments.getAppointmentsPerDoctor();
        if (perDoctor.isEmpty()) {
            System.out.println("No active appointments.");
            return;
        }
        perDoctor.forEach((doctor, count) -> System.out.println(doctor.getPersonName() + ": " + count));
    }

    private static void printBill(BillSummary summary) {
        System.out.println(summary);
        for (String line : summary.getLineItems()) {
            System.out.println("    " + line);
        }
    }

    private static String dash(String text) {
        return text == null ? "-" : text;
    }

    // ---------- input ----------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    // ---------- demo data for --loadData ----------

    private static void loadSampleData() {
        try {
            Doctor rao = new Doctor(IdGenerator.getInstance().generateId(), "Dr. Rao", "rao@clinic.com",
                    "9876543210", 45, specializationEnum.CARDIOLOGY);
            Doctor iyer = new Doctor(IdGenerator.getInstance().generateId(), "Dr. Iyer", "iyer@clinic.com",
                    "9876543211", 38, specializationEnum.DERMATOLOGY);
            Patient asha = new Patient(IdGenerator.getInstance().generateId(), "Asha", "asha@mail.com",
                    "9123456780", 30, "R-12", "Cough");
            Patient ravi = new Patient(IdGenerator.getInstance().generateId(), "Ravi", "ravi@mail.com",
                    "9000000001", 52);
            doctors.addDoctor(rao);
            doctors.addDoctor(iyer);
            patients.addPatient(asha);
            patients.addPatient(ravi);
            appointments.createAppointment(asha.getId(), rao.getId(), LocalDateTime.of(2025, 3, 14, 9, 30), "30 min");
            System.out.println("Sample data loaded: 2 doctors, 2 patients, 1 appointment.");
        } catch (InvalidDataException e) {
            System.out.println("Could not load sample data: " + e.getMessage());
        }
    }
}

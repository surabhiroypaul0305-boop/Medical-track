package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.BillType;
import com.airtribe.meditrack.entity.ConsultationBill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.InsuredBill;
import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Person;
import com.airtribe.meditrack.entity.specializationEnum;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.BillFactory;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.AppConfig;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Manual test runner (no JUnit). Each check prints PASS or FAIL, and the program ends with a
 * summary. The exit code is 0 when every check passed and 1 otherwise.
 *
 * <p>Run it from the project root:
 * <pre>
 * javac -d out $(find src -name "*.java")
 * java -cp out com.airtribe.meditrack.test.TestRunner
 * </pre>
 */
public class TestRunner {

    /** A piece of test code that may throw. */
    private interface Action {
        void run() throws Exception;
    }

    private static int passed = 0;
    private static int failed = 0;

    private static final LocalDateTime NINE_THIRTY = LocalDateTime.of(2025, 3, 14, 9, 30);

    public static void main(String[] args) {
        long start = System.currentTimeMillis();

        section("Validator", TestRunner::testValidator);
        section("DateUtil and exception chaining", TestRunner::testDateUtil);
        section("Entities: encapsulation and inheritance", TestRunner::testEntities);
        section("equals and hashCode", TestRunner::testEqualsAndHashCode);
        section("DataStore", TestRunner::testDataStore);
        section("PatientService: overloaded search, CRUD", TestRunner::testPatientService);
        section("DoctorService: CRUD, search, streams", TestRunner::testDoctorService);
        section("AppointmentService: create, cancel, double booking", TestRunner::testAppointments);
        section("Billing: overriding and dynamic dispatch", TestRunner::testBilling);
        section("Payable and Searchable interfaces", TestRunner::testInterfaces);
        section("Cloning: deep copy and shallow copy", TestRunner::testCloning);
        section("BillSummary: immutability", TestRunner::testImmutability);
        section("Design patterns: Singleton and Factory", TestRunner::testPatterns);
        section("Streams: appointments per doctor", TestRunner::testStreams);
        section("Concurrency: ids from many threads", TestRunner::testConcurrency);

        long elapsed = System.currentTimeMillis() - start;
        System.out.println();
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        System.out.println("Total time: " + elapsed + " ms");
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ test groups

    private static void testValidator() throws Exception {
        checkRejected("requireNotBlank rejects null", "Name", () -> Validator.requireNotBlank(null, "Name"));
        checkRejected("requireNotBlank rejects blank text", "Name", () -> Validator.requireNotBlank("   ", "Name"));
        checkAccepted("requireNotBlank accepts text", () -> Validator.requireNotBlank("Asha", "Name"));
        checkAccepted("validateEmail accepts asha@clinic.com", () -> Validator.validateEmail("asha@clinic.com", "Email"));
        checkRejected("validateEmail rejects a@b", "Email", () -> Validator.validateEmail("a@b", "Email"));
        checkRejected("validateEmail rejects an empty value", "Email", () -> Validator.validateEmail("", "Email"));
        checkAccepted("validatePhone accepts 10 digits", () -> Validator.validatePhone("9876543210", "Phone"));
        checkRejected("validatePhone rejects 5 digits", "Phone", () -> Validator.validatePhone("98765", "Phone"));
        checkRejected("validatePhone rejects letters", "Phone", () -> Validator.validatePhone("98765abcde", "Phone"));
        checkAccepted("validateAge accepts 0 and 120", () -> {
            Validator.validateAge(0, "Age");
            Validator.validateAge(120, "Age");
        });
        checkRejected("validateAge rejects -1", "Age", () -> Validator.validateAge(-1, "Age"));
        checkRejected("validateAge rejects 121", "Age", () -> Validator.validateAge(121, "Age"));
        checkRejected("requireNonNull rejects null", "Item", () -> Validator.requireNonNull(null, "Item"));
        checkAccepted("requireNonNull accepts an object", () -> Validator.requireNonNull("x", "Item"));
        checkRejected("validatePercentage rejects 101", "Percent", () -> Validator.validatePercentage(101, "Percent"));
        checkRejected("validatePercentage rejects NaN", "Percent", () -> Validator.validatePercentage(Double.NaN, "Percent"));
        checkAccepted("validatePercentage accepts 0 and 100", () -> {
            Validator.validatePercentage(0, "Percent");
            Validator.validatePercentage(100, "Percent");
        });
    }

    private static void testDateUtil() throws Exception {
        check("a valid date and time parses", DateUtil.parseDateTime("2025-03-14 09:30").equals(NINE_THIRTY));
        checkEquals("format writes yyyy-MM-dd HH:mm", "2025-03-14 09:30", DateUtil.format(NINE_THIRTY));
        checkRejected("a single-digit month is rejected", "Date and time", () -> DateUtil.parseDateTime("2025-3-14 09:30"));
        checkRejected("February 30 is rejected (strict parsing)", "Date and time", () -> DateUtil.parseDateTime("2025-02-30 09:30"));
        checkRejected("hour 24 is rejected", "Date and time", () -> DateUtil.parseDateTime("2025-03-14 24:00"));
        checkRejected("a blank value is rejected", "Date and time", () -> DateUtil.parseDateTime(" "));
        InvalidDataException chained = null;
        try {
            DateUtil.parseDateTime("14/03/2025 09:30");
        } catch (InvalidDataException e) {
            chained = e;
        }
        check("exception chaining: the original DateTimeParseException is kept as the cause",
                chained != null && chained.getCause() instanceof DateTimeParseException);
    }

    private static void testEntities() throws Exception {
        Patient p = new Patient(1, "Asha", "asha@mail.com", "9123456780", 30);
        check("a valid patient is created", p.getPersonName().equals("Asha") && p.getAge() == 30);
        checkRejected("constructor rejects a blank name", "Name", () -> new Patient(2, " ", "a@b.com", "9123456780", 30));
        checkRejected("constructor rejects a bad email", "Email", () -> new Patient(2, "X", "nope", "9123456780", 30));
        checkRejected("constructor rejects a bad phone", "Phone Number", () -> new Patient(2, "X", "x@b.com", "12", 30));
        checkRejected("constructor rejects age 999", "Age", () -> new Patient(2, "X", "x@b.com", "9123456780", 999));
        checkRejected("setAge(200) is rejected", "Age", () -> p.setAge(200));
        check("a rejected setter leaves the value unchanged", p.getAge() == 30);
        p.setAge(31);
        check("a valid setter works", p.getAge() == 31);
        checkRejected("setRoom(blank) is rejected", "Room", () -> p.setRoom(" "));
        Patient withRoom = new Patient(3, "Ravi", "ravi@mail.com", "9000000001", 52, "R-12", "Chest pain");
        check("inheritance and constructor chaining: the 7-argument constructor sets room and problem",
                withRoom.getRoom().equals("R-12") && withRoom.getProblem().equals("Chest pain"));
        Doctor d = new Doctor(1, "Dr. Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.CARDIOLOGY);
        check("Doctor stores its specialization", d.getSpecialization() == specializationEnum.CARDIOLOGY);
        checkRejected("Doctor rejects a null specialization", "Specialization", () -> d.setSpecialization(null));
        check("class hierarchy: Patient and Doctor are Persons, Persons are MedicalEntities",
                Person.class.isAssignableFrom(Patient.class) && Person.class.isAssignableFrom(Doctor.class)
                        && MedicalEntity.class.isAssignableFrom(Person.class));
        check("MedicalEntity is abstract and has no setId",
                Modifier.isAbstract(MedicalEntity.class.getModifiers())
                        && Arrays.stream(MedicalEntity.class.getMethods()).noneMatch(m -> m.getName().equals("setId")));
        check("Specialization enum carries a description and a fee",
                specializationEnum.CARDIOLOGY.getSpecializationDesc().equals("Cardiology")
                        && specializationEnum.CARDIOLOGY.getFees() == 1500);
        check("AppointmentStatus has PENDING and CANCELLED",
                AppointmentStatus.valueOf("PENDING") == AppointmentStatus.PENDING
                        && AppointmentStatus.valueOf("CANCELLED") == AppointmentStatus.CANCELLED);
    }

    private static void testEqualsAndHashCode() throws Exception {
        Patient a = new Patient(1, "Asha", "asha@mail.com", "9123456780", 30);
        Patient sameId = new Patient(1, "Someone Else", "else@mail.com", "9123456781", 40);
        Patient other = new Patient(2, "Ravi", "ravi@mail.com", "9000000001", 52);
        Doctor doctorWithSameId = new Doctor(1, "Dr. Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.GENERAL);
        check("same class and same id are equal, with the same hashCode", a.equals(sameId) && a.hashCode() == sameId.hashCode());
        check("different ids are not equal", !a.equals(other));
        check("a Patient and a Doctor with the same id are not equal", !a.equals(doctorWithSameId));
        check("equals(null) is false", !a.equals(null));
        check("a clone equals its original", a.clone().equals(a));
        Set<Patient> set = new HashSet<>(List.of(a, other));
        set.add(sameId);
        check("a HashSet treats same-id patients as one", set.size() == 2);
    }

    private static void testDataStore() throws Exception {
        DataStore<Patient> store = new DataStore<>();
        Patient first = new Patient(1, "Asha", "asha@mail.com", "9123456780", 30);
        store.add(first);
        store.add(new Patient(2, "Ravi", "ravi@mail.com", "9000000001", 52));
        store.add(new Patient(3, "Kiran", "kiran@mail.com", "9123456782", 41));
        checkRejected("add rejects a duplicate id", "item", () -> store.add(new Patient(2, "Dup", "d@mail.com", "9000000002", 20)));
        checkRejected("add rejects null", "item", () -> store.add(null));
        check("findById returns the stored object", store.findById(1).get() == first);
        check("findById of an unknown id is empty", store.findById(99).isEmpty());
        List<Patient> copy = store.getAll();
        copy.clear();
        check("getAll returns a copy (clearing it does not empty the store)", store.size() == 3);
        check("findAll filters with a lambda", store.findAll(p -> p.getAge() > 35).size() == 2);
        StringBuilder order = new StringBuilder();
        for (Patient p : store) {
            order.append(p.getId());
        }
        checkEquals("for-each (Iterable) visits in insertion order", "123", order.toString());
        boolean threw = false;
        try {
            for (Patient p : store) {
                store.remove(p.getId());
            }
        } catch (ConcurrentModificationException e) {
            threw = true;
        }
        check("removing inside a for-each throws ConcurrentModificationException", threw);
        Iterator<Patient> it = store.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == 2) {
                it.remove();
            }
        }
        check("Iterator.remove removes from the store", store.findById(2).isEmpty());
        check("remove returns true, then false", store.remove(3) && !store.remove(3));
    }

    private static void testPatientService() throws Exception {
        PatientService ps = new PatientService();
        ps.addPatient(new Patient(1, "Asha", "asha@mail.com", "9123456780", 30));
        ps.addPatient(new Patient(2, "Ravi", "ravi@mail.com", "9000000001", 52, "R-12", "Chest pain"));
        ps.addPatient(new Patient(3, "Ashok", "ashok@mail.com", "9123456783", 65));
        checkEquals("overload searchPatient(int id)", "[Ravi]", names(ps.searchPatient(2)));
        checkEquals("overload searchPatient(String name), case-insensitive", "[Asha, Ashok]", names(ps.searchPatient("ASH")));
        checkEquals("overload searchPatient(int minAge, int maxAge)", "[Asha, Ravi]", names(ps.searchPatient(30, 60)));
        check("an unknown id, a blank name and min > max all give an empty list",
                ps.searchPatient(99).isEmpty() && ps.searchPatient(" ").isEmpty() && ps.searchPatient(60, 30).isEmpty());
        checkEquals("search(keyword) matches name, problem and room", "[Ravi]", names(ps.search("chest")));
        checkEquals("getAllPatients lists everyone in order", "[Asha, Ravi, Ashok]", names(ps.getAllPatients()));
        ps.updatePatient(1, "Asha Menon", "asha.menon@mail.com", "9123456789", 31);
        check("updatePatient changes the fields in place", ps.getPatient(1).getPersonName().equals("Asha Menon") && ps.getPatient(1).getAge() == 31);
        checkRejected("a bad value in updatePatient is rejected", "Email", () -> ps.updatePatient(1, "Zed", "nope", "9123456789", 31));
        check("... and nothing was changed (not even the name)", ps.getPatient(1).getPersonName().equals("Asha Menon"));
        checkRejected("updating an unknown patient is rejected", "Patient", () -> ps.updatePatient(99, "Z", "z@mail.com", "9123456789", 31));
        ps.deletePatient(3);
        check("deletePatient removes the patient", ps.searchPatient(3).isEmpty() && ps.getAllPatients().size() == 2);
        checkRejected("deleting an unknown patient is rejected", "Patient", () -> ps.deletePatient(3));
        checkRejected("duplicate patient id is rejected", "item", () -> ps.addPatient(new Patient(1, "Dup", "d@mail.com", "9000000009", 20)));
    }

    private static void testDoctorService() throws Exception {
        DoctorService ds = new DoctorService();
        ds.addDoctor(new Doctor(1, "Dr. Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.CARDIOLOGY));
        ds.addDoctor(new Doctor(2, "Dr. Iyer", "iyer@clinic.com", "9876543211", 38, specializationEnum.DERMATOLOGY));
        ds.addDoctor(new Doctor(3, "Dr. Mehta", "mehta@clinic.com", "9876543212", 50, specializationEnum.CARDIOLOGY));
        checkEquals("searchDoctor(id)", "[Dr. Iyer]", names(ds.searchDoctor(2)));
        checkEquals("searchDoctorByName", "[Dr. Rao]", names(ds.searchDoctorByName("rao")));
        checkEquals("search(keyword) also matches the specialization text", "[Dr. Iyer]", names(ds.search("derma")));
        checkEquals("stream: doctors filtered by specialization", "[Dr. Rao, Dr. Mehta]",
                names(ds.getDoctorsBySpecialization(specializationEnum.CARDIOLOGY)));
        check("stream: filter with no match gives an empty list", ds.getDoctorsBySpecialization(specializationEnum.PEDIATRICS).isEmpty());
        checkClose("stream: average fee = (1500 + 800 + 1500) / 3", 3800.0 / 3, ds.getAverageFee());
        checkClose("stream: average fee with no doctors is 0", 0.0, new DoctorService().getAverageFee());
        ds.updateDoctor(2, "Dr. Iyer Jr", "iyer.jr@clinic.com", "9876543299", 39, specializationEnum.ORTHOPEDICS);
        check("updateDoctor changes the fields and the specialization",
                ds.getDoctor(2).getPersonName().equals("Dr. Iyer Jr") && ds.getDoctor(2).getSpecialization() == specializationEnum.ORTHOPEDICS);
        checkRejected("updateDoctor rejects a null specialization", "Specialization",
                () -> ds.updateDoctor(2, "X", "x@clinic.com", "9876543299", 39, null));
        ds.deleteDoctor(3);
        check("deleteDoctor removes the doctor", ds.getAllDoctors().size() == 2);
        checkRejected("deleting an unknown doctor is rejected", "Doctor", () -> ds.deleteDoctor(3));
    }

    private static void testAppointments() throws Exception {
        PatientService ps = new PatientService();
        DoctorService ds = new DoctorService();
        ps.addPatient(new Patient(1, "Asha", "asha@mail.com", "9123456780", 30));
        ps.addPatient(new Patient(2, "Ravi", "ravi@mail.com", "9000000001", 52));
        ds.addDoctor(new Doctor(1, "Dr. Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.CARDIOLOGY));
        ds.addDoctor(new Doctor(2, "Dr. Iyer", "iyer@clinic.com", "9876543211", 38, specializationEnum.DERMATOLOGY));
        AppointmentService as = new AppointmentService(ps, ds);

        Appointment a1 = as.createAppointment(1, 1, NINE_THIRTY, "30 min");
        check("a new appointment starts as PENDING with the stored patient and doctor",
                a1.getAppointmentStatus() == AppointmentStatus.PENDING && a1.getPatientName() == ps.getPatient(1) && a1.getDoctorName() == ds.getDoctor(1));
        checkRejected("unknown patient is rejected", "Patient", () -> as.createAppointment(99, 1, NINE_THIRTY.plusHours(1), "30 min"));
        checkRejected("unknown doctor is rejected", "Doctor", () -> as.createAppointment(1, 99, NINE_THIRTY.plusHours(1), "30 min"));
        checkRejected("null time is rejected", "Appointment time", () -> as.createAppointment(1, 1, null, "30 min"));
        checkRejected("blank duration is rejected", "Duration", () -> as.createAppointment(1, 1, NINE_THIRTY.plusHours(1), " "));
        checkRejected("double booking: same doctor, same time", "Appointment time", () -> as.createAppointment(2, 1, NINE_THIRTY, "30 min"));
        checkAccepted("the same time with another doctor is fine", () -> as.createAppointment(2, 2, NINE_THIRTY, "20 min"));
        check("a rejected create stores nothing", as.getAllAppointments().size() == 2);
        check("getAppointment returns the stored object", as.getAppointment(a1.getId()) == a1);
        checkNotFound("unknown appointment id throws AppointmentNotFoundException", () -> as.getAppointment(-1));
        List<Appointment> all = as.getAllAppointments();
        all.clear();
        check("getAllAppointments returns a copy", as.getAllAppointments().size() == 2);

        as.cancelAppointment(a1.getId());
        check("cancel sets CANCELLED and keeps the appointment", a1.getAppointmentStatus() == AppointmentStatus.CANCELLED && as.getAllAppointments().contains(a1));
        checkRejected("cancelling twice is rejected", "Status", () -> as.cancelAppointment(a1.getId()));
        checkNotFound("cancelling an unknown id throws AppointmentNotFoundException", () -> as.cancelAppointment(-1));
        checkAccepted("a cancelled slot can be booked again", () -> as.createAppointment(2, 1, NINE_THIRTY, "30 min"));
        checkRejected("a cancelled appointment cannot be billed", "Status", () -> as.generateBill(a1.getId()));

        Appointment dermatology = as.getAllAppointments().get(1);
        BillSummary consultation = as.generateBill(dermatology.getId());
        checkClose("consultation bill uses the doctor's fee: 800 + 4% = 832", 832.0, consultation.getTotal());
        BillSummary insured = as.generateBill(dermatology.getId(), 80);
        checkClose("insured bill at 80%: patient share 160 + tax 6.40 = 166.40", 166.4, insured.getTotal());
        checkRejected("coverage 150 is rejected", "Coverage percent", () -> as.generateBill(dermatology.getId(), 150));
        checkNotFound("billing an unknown appointment throws AppointmentNotFoundException", () -> as.generateBill(-1));
    }

    private static void testBilling() throws Exception {
        // dynamic dispatch: one Bill variable, three different behaviours at run time
        List<Bill> bills = List.of(
                new ConsultationBill("Asha", 1500),
                new InsuredBill("Ravi", 1500, 80),
                new ConsultationBill("Kiran", 700));
        double[] expected = {1560.0, 312.0, 728.0};
        for (int i = 0; i < bills.size(); i++) {
            Bill bill = bills.get(i);
            checkClose(bill.getClass().getSimpleName() + " generateBill() total " + expected[i], expected[i], bill.generateBill().getTotal());
        }
        BillSummary insured = bills.get(1).generateBill();
        check("the insured bill covers 1200 and charges 12 tax", close(insured.getInsuranceCovered(), 1200) && close(insured.getTax(), 12));
        check("line items: 2 for a consultation bill, 3 for an insured bill",
                bills.get(0).generateBill().getLineItems().size() == 2 && insured.getLineItems().size() == 3);
    }

    private static void testInterfaces() throws Exception {
        check("getAmountWithTax is a default method on Payable", Payable.class.getMethod("getAmountWithTax").isDefault());
        List<Payable> payables = new ArrayList<>(List.of(new ConsultationBill("A", 1500), new InsuredBill("B", 1500, 80)));
        checkClose("Payable: consultation 1500 -> 1560", 1560.0, payables.get(0).getAmountWithTax());
        checkClose("Payable: insured 1500 at 80% -> 312 (the override changes getamount)", 312.0, payables.get(1).getAmountWithTax());
        check("getAmountWithTax equals generateBill().getTotal() for both bills",
                close(payables.get(0).getAmountWithTax(), ((Bill) payables.get(0)).generateBill().getTotal())
                        && close(payables.get(1).getAmountWithTax(), ((Bill) payables.get(1)).generateBill().getTotal()));

        PatientService ps = new PatientService();
        DoctorService ds = new DoctorService();
        ps.addPatient(new Patient(1, "Asha", "asha@mail.com", "9123456780", 30));
        ds.addDoctor(new Doctor(1, "Dr. Asha Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.GENERAL));
        check("both services implement Searchable",
                Searchable.class.isAssignableFrom(PatientService.class) && Searchable.class.isAssignableFrom(DoctorService.class));
        check("one generic method works with either service", countMatches(ps, "asha") == 1 && countMatches(ds, "asha") == 1);
        check("the default helper containsIgnoreCase is null-safe",
                ps.containsIgnoreCase("Hello", "ELL") && !ps.containsIgnoreCase(null, "x") && !ps.containsIgnoreCase("x", null));
    }

    private static void testCloning() throws Exception {
        Patient p = new Patient(1, "Asha", "asha@mail.com", "9123456780", 30, "R-12", "Cough");
        p.addMedicalHistory("asthma");
        Patient deep = p.clone();
        deep.addMedicalHistory("flu");
        check("Patient deep copy: changing the copy's history leaves the original alone", p.getMedicalHistory().size() == 1 && deep.getMedicalHistory().size() == 2);
        Patient shallow = p.shallowCopy();
        shallow.addMedicalHistory("diabetes");
        check("Patient shallow copy: the history list is shared, so the original changes", p.getMedicalHistory().contains("diabetes"));
        check("a clone is a different object with the same id", deep != p && deep.getId() == p.getId());
        checkRejected("addMedicalHistory rejects a blank entry", "Medical history entry", () -> p.addMedicalHistory(" "));
        boolean readOnly = false;
        try {
            p.getMedicalHistory().add("x");
        } catch (UnsupportedOperationException e) {
            readOnly = true;
        }
        check("getMedicalHistory() is read-only", readOnly);

        Doctor d = new Doctor(1, "Dr. Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.CARDIOLOGY);
        Appointment a = new Appointment(1, NINE_THIRTY, AppointmentStatus.PENDING, "30 min", p, d);
        Appointment deepCopy = a.clone();
        deepCopy.getPatientName().setPersonName("Changed");
        deepCopy.getDoctorName().setSpecialization(specializationEnum.PEDIATRICS);
        check("Appointment deep copy has its own Patient and Doctor, and the original is untouched",
                deepCopy.getPatientName() != a.getPatientName() && deepCopy.getDoctorName() != a.getDoctorName()
                        && a.getPatientName().getPersonName().equals("Asha") && a.getDoctorName().getSpecialization() == specializationEnum.CARDIOLOGY);
        Appointment shallowCopy = a.shallowCopy();
        shallowCopy.getDoctorName().setSpecialization(specializationEnum.GENERAL);
        check("Appointment shallow copy shares the Patient and Doctor, so the original changes",
                shallowCopy.getDoctorName() == a.getDoctorName() && a.getDoctorName().getSpecialization() == specializationEnum.GENERAL);
        DataStore<Appointment> store = new DataStore<>();
        store.add(a);
        checkRejected("a clone has the same id, so the DataStore rejects it", "item", () -> store.add(a.clone()));
    }

    private static void testImmutability() throws Exception {
        Class<?> type = BillSummary.class;
        check("BillSummary is final", Modifier.isFinal(type.getModifiers()));
        check("every field is private and final",
                Arrays.stream(type.getDeclaredFields()).allMatch(f -> Modifier.isPrivate(f.getModifiers()) && Modifier.isFinal(f.getModifiers())));
        check("there are no setters", Arrays.stream(type.getDeclaredMethods()).noneMatch(m -> m.getName().startsWith("set")));
        List<String> source = new ArrayList<>(List.of("line A", "line B"));
        BillSummary summary = new BillSummary("Test", "Asha", 100, 0, 4, source);
        source.add("line C");
        check("copy in: later changes to the caller's list do not reach the summary", summary.getLineItems().size() == 2);
        boolean blocked = false;
        try {
            summary.getLineItems().add("x");
        } catch (UnsupportedOperationException e) {
            blocked = true;
        }
        check("copy out: the list returned by getLineItems() cannot be changed", blocked);
        checkClose("the total is calculated inside the constructor: 100 - 0 + 4", 104.0, summary.getTotal());
    }

    private static void testPatterns() throws Exception {
        IdGenerator ids = IdGenerator.getInstance();
        int first = ids.generateId();
        int second = ids.generateId();
        check("IdGenerator (lazy Singleton): getInstance() always returns the same object", ids == IdGenerator.getInstance());
        check("IdGenerator: ids count up from 101 and never repeat", first >= 101 && second == first + 1);
        check("IdGenerator: the constructor is private", IdGenerator.class.getConstructors().length == 0);
        check("AppConfig (eager Singleton): one instance, private constructor",
                AppConfig.getInstance() == AppConfig.getInstance() && AppConfig.class.getConstructors().length == 0);
        check("AppConfig defaults: MediTrack, 30 min", AppConfig.getInstance().getAppName().equals("MediTrack") && AppConfig.getInstance().getDefaultDuration().equals("30 min"));
        boolean before = AppConfig.getInstance().isLoadDataOnStart();
        AppConfig.getInstance().setLoadDataOnStart(!before);
        check("a setting changed through getInstance() is visible everywhere", AppConfig.getInstance().isLoadDataOnStart() == !before);
        AppConfig.getInstance().setLoadDataOnStart(before);

        Bill consultation = BillFactory.createBill(BillType.CONSULTATION, "Asha", 1500, 0);
        Bill insured = BillFactory.createBill(BillType.INSURED, "Ravi", 1500, 80);
        check("BillFactory returns a ConsultationBill or an InsuredBill by type", consultation instanceof ConsultationBill && insured instanceof InsuredBill);
        checkClose("the factory-made bills calculate correctly (1560 and 312)", 1872.0, consultation.generateBill().getTotal() + insured.generateBill().getTotal());
        checkRejected("BillFactory rejects a null type", "Bill type", () -> BillFactory.createBill(null, "A", 100, 0));
        checkRejected("BillFactory rejects coverage 101 for an insured bill", "Coverage percent", () -> BillFactory.createBill(BillType.INSURED, "A", 100, 101));
    }

    private static void testStreams() throws Exception {
        PatientService ps = new PatientService();
        DoctorService ds = new DoctorService();
        ps.addPatient(new Patient(1, "Asha", "asha@mail.com", "9123456780", 30));
        ps.addPatient(new Patient(2, "Ravi", "ravi@mail.com", "9000000001", 52));
        Doctor rao = new Doctor(1, "Dr. Rao", "rao@clinic.com", "9876543210", 45, specializationEnum.CARDIOLOGY);
        Doctor iyer = new Doctor(2, "Dr. Iyer", "iyer@clinic.com", "9876543211", 38, specializationEnum.DERMATOLOGY);
        Doctor mehta = new Doctor(3, "Dr. Mehta", "mehta@clinic.com", "9876543212", 50, specializationEnum.GENERAL);
        ds.addDoctor(rao);
        ds.addDoctor(iyer);
        ds.addDoctor(mehta);
        AppointmentService as = new AppointmentService(ps, ds);
        as.createAppointment(1, 1, NINE_THIRTY, "30 min");
        as.createAppointment(2, 1, NINE_THIRTY.plusHours(1), "30 min");
        Appointment cancelled = as.createAppointment(1, 1, NINE_THIRTY.plusHours(2), "30 min");
        as.createAppointment(2, 2, NINE_THIRTY, "20 min");
        as.cancelAppointment(cancelled.getId());
        Map<Doctor, Long> perDoctor = as.getAppointmentsPerDoctor();
        check("Dr. Rao has 2 active appointments (3 booked, 1 cancelled)", perDoctor.get(rao) == 2L);
        check("Dr. Iyer has 1", perDoctor.get(iyer) == 1L);
        check("a doctor with no appointments is not in the map", !perDoctor.containsKey(mehta) && perDoctor.size() == 2);
    }

    private static void testConcurrency() throws Exception {
        // 10 threads each take 100,000 ids at the same time: with AtomicInteger no id repeats
        int threads = 10;
        int perThread = 100_000;
        int[][] results = new int[threads][perThread];
        Thread[] workers = new Thread[threads];
        for (int t = 0; t < threads; t++) {
            final int index = t;
            workers[t] = new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    results[index][i] = IdGenerator.getInstance().generateId();
                }
            });
        }
        for (Thread worker : workers) {
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int[] row : results) {
            for (int id : row) {
                min = Math.min(min, id);
                max = Math.max(max, id);
            }
        }
        boolean[] seen = new boolean[max - min + 1];
        int duplicates = 0;
        for (int[] row : results) {
            for (int id : row) {
                if (seen[id - min]) {
                    duplicates++;
                }
                seen[id - min] = true;
            }
        }
        check("10 threads x 100,000 ids: no duplicates (duplicates found: " + duplicates + ")", duplicates == 0);
        check("... and the ids form one unbroken range", max - min + 1 == threads * perThread);

        // 64 threads call getInstance() at the same moment: synchronized gives them all the same object
        ExecutorService pool = Executors.newFixedThreadPool(32);
        Set<IdGenerator> instances = ConcurrentHashMap.newKeySet();
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            futures.add(pool.submit(() -> {
                go.await();
                instances.add(IdGenerator.getInstance());
                return null;
            }));
        }
        go.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();
        check("64 threads calling getInstance() at once all get the same single instance", instances.size() == 1);
    }

    // ------------------------------------------------------------------ helpers

    /** Runs one group of checks. An unexpected exception is reported as a FAIL and the run continues. */
    private static void section(String title, Action body) {
        System.out.println();
        System.out.println("== " + title + " ==");
        try {
            body.run();
        } catch (Exception e) {
            check("unexpected exception in this group: " + e, false);
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((condition ? "PASS  " : "FAIL  ") + name);
    }

    private static void checkEquals(String name, Object expected, Object actual) {
        boolean same = expected.equals(actual);
        check(same ? name : name + "   (expected " + expected + " but got " + actual + ")", same);
    }

    private static void checkClose(String name, double expected, double actual) {
        boolean same = close(expected, actual);
        check(same ? name : name + "   (expected " + expected + " but got " + actual + ")", same);
    }

    private static boolean close(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    /** Passes when the action throws an InvalidDataException that names the expected field. */
    private static void checkRejected(String name, String expectedField, Action action) {
        try {
            action.run();
            check(name + "   (nothing was thrown)", false);
        } catch (InvalidDataException e) {
            check(name + "   [field: " + e.getField() + "]", expectedField.equals(e.getField()));
        } catch (Exception e) {
            check(name + "   (wrong exception: " + e + ")", false);
        }
    }

    /** Passes when the action throws an AppointmentNotFoundException. */
    private static void checkNotFound(String name, Action action) {
        try {
            action.run();
            check(name + "   (nothing was thrown)", false);
        } catch (AppointmentNotFoundException e) {
            check(name, true);
        } catch (Exception e) {
            check(name + "   (wrong exception: " + e + ")", false);
        }
    }

    /** Passes when the action throws nothing. */
    private static void checkAccepted(String name, Action action) {
        try {
            action.run();
            check(name, true);
        } catch (Exception e) {
            check(name + "   (unexpected: " + e + ")", false);
        }
    }

    private static String names(List<? extends Person> list) {
        StringBuilder text = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(list.get(i).getPersonName());
        }
        return text.append("]").toString();
    }

    private static <T> int countMatches(Searchable<T> searchable, String keyword) {
        return searchable.search(keyword).size();
    }
}

# MediTrack

A console application in Java for managing patients, doctors, appointments and bills in a small clinic.
It uses plain Java (no Maven, Gradle or external libraries) and is built to practise OOP, design patterns, exceptions, collections and streams.

## Requirements

- JDK 17 or later (developed with Azul Zulu 21). See [docs/Setup_Instructions.md](docs/Setup_Instructions.md).

## Build, run, test

Run from the project root (the folder that contains `src`).

```bash
javac -d out $(find src -name "*.java")                  # compile
java -cp out com.airtribe.meditrack.Main                 # run (empty data)
java -cp out com.airtribe.meditrack.Main --loadData      # run with built-in sample data
java -cp out com.airtribe.meditrack.test.TestRunner      # run tests, prints PASS/FAIL per check
javadoc -quiet -d docs/api -sourcepath src -subpackages com.airtribe.meditrack   # API docs
```

`--loadData` loads a fixed sample set (2 doctors, 2 patients, 1 appointment). It does not read a file.
`TestRunner` exits with code 1 if any check fails. Current result: `RESULT: 142 passed, 0 failed`.

## Features

The main menu has six sections:

| Menu | What you can do |
|---|---|
| Patients | Add, view all, update, delete |
| Doctors | Add, view all, update, delete (specialization sets the consultation fee) |
| Appointments | Create, view all, view one, cancel |
| Billing | Consultation bill, insured bill (tax and insurance coverage applied) |
| Search | Patient by id, name, age range or keyword; doctor by name or keyword |
| Reports | Doctors by specialization, average doctor fee, active appointments per doctor |

Rules enforced by the code:

- Input is validated (blank values, email, phone, age 0 to 120, date format `yyyy-MM-dd HH:mm`). Bad input raises `InvalidDataException` with the field name.
- A doctor cannot have two active appointments at the same start time. Cancelled appointments do not block a slot.
- A cancelled appointment stays in the list with status `CANCELLED` and cannot be billed.
- Updates check all new values first, so a failed update changes nothing.
- Tax rate is 4% (`Constants.TAX_RATE`).

## Project layout

```
src/com/airtribe/meditrack/
  Main.java              console menus
  constants/             Constants (tax rate, regex patterns, age limits)
  entity/                MedicalEntity > Person > Doctor, Patient; Appointment; Bill > ConsultationBill, InsuredBill;
                         BillSummary (immutable); enums AppointmentStatus, BillType, specializationEnum
  service/               PatientService, DoctorService, AppointmentService, BillFactory
  util/                  DataStore<T>, IdGenerator, AppConfig, Validator, DateUtil, CSVUtil (empty stub)
  interfaces/            Payable, Searchable<T>
  exception/             InvalidDataException, AppointmentNotFoundException
  test/                  TestRunner (manual PASS/FAIL checks)
docs/
  Setup_Instructions.md  JDK/JRE/JVM, install, JAVA_HOME, IntelliJ, build and run
  JVM_Report.md          class loading, memory areas, JIT vs interpreter, write once run anywhere
```

## Where each concept lives

| Concept | Where |
|---|---|
| Abstraction, inheritance | `MedicalEntity`, `Person`, `Doctor`, `Patient`; `Bill` and its subclasses |
| Encapsulation | Private fields with getters; `BillSummary` is final and copies its list |
| Polymorphism | Overloaded `searchPatient(...)` and `generateBill(...)`; overridden `generateBill()` and `displayDetails()` |
| Interfaces, default method | `Payable.getAmountWithTax()`, `Searchable<T>` |
| Generics | `DataStore<T extends MedicalEntity>`, `Searchable<T>` |
| Cloning (shallow and deep) | `Doctor`, `Patient`, `Appointment` |
| Custom exceptions | `exception/` package |
| Enums | `AppointmentStatus`, `BillType`, `specializationEnum` |
| Design patterns (bonus B) | Lazy Singleton `IdGenerator`, eager Singleton `AppConfig`, Factory `BillFactory` |
| Streams (bonus D) | `DoctorService.getDoctorsBySpecialization`, `getAverageFee`; `AppointmentService.getAppointmentsPerDoctor` |
| Tests | `test/TestRunner.java` |

## Known limitations

- Data is kept in memory only. Nothing is saved when the program exits (`CSVUtil` is an empty stub; bonus A was not done).
- Observer pattern and the AI helper (bonus C) were not implemented.
- Some names do not follow Java conventions: `specializationEnum`, `getamount()`, `Appointment.getPatientName()` returns a `Patient`.
- `DoctorService` implements `Searchable` as a raw type (compiles with an unchecked note).
- About 100 Javadoc "no comment" warnings remain.

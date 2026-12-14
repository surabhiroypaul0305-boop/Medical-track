# MediTrack: Step-by-Step Plan

Roadmap for the MediTrack assignment, based on the assignment spec and the skeleton in `src/`. Work through the steps in order. Where a step maps to graded items, the points are in its title.

## Progress

- [ ] Fix the skeleton (table below)
- [ ] Step 0: Housekeeping
- [ ] Step 1: `docs/Setup_Instructions.md`
- [ ] Step 2: Building blocks with no dependencies
- [ ] Step 3: Entities
- [ ] Step 4: `DataStore<T>` and services
- [ ] Step 5: `Main` menu
- [ ] Step 6: `TestRunner`
- [ ] Step 7: Bonus features (pick two)
- [ ] Step 8: `docs/JVM_Report.md`
- [ ] Step 9: JavaDocs, README, final check

## Fix these first

The skeleton conflicts with the spec in these places. Fix them before writing feature code.

| In the skeleton | Change |
|---|---|
| Packages `Exception` and `Interface` | Rename to `exception` and `interfaces`. Package names are lowercase by convention. `interface` is a reserved word, so `javac` rejects a package with that name. |
| `AppoinmentNotFoundException`; neither exception has a superclass | Fix the spelling and add `extends Exception` to both. |
| `Payable` and `Searchable` are declared as `class` | Declare them as `interface`. |
| `int` phone numbers in `Person` and `Doctor` | Use `String`. A 10-digit number overflows `int`. |
| `Doctor` and `Patient` don't extend `Person` and repeat its fields | Extend `Person` and delete the duplicates. |
| `Appointment` stores names as `String`, uses `java.util.Date`, and has a stray `javax.xml.crypto.Data` import | Hold `Patient` and `Doctor` objects, use `LocalDateTime`, and add an `AppointmentStatus` field. The deep-copy requirement needs the nested objects. |
| `Patient.doctorName` is an `int`, and there's no `age` field | Retype or remove `doctorName`. Add `age`, which the age search needs. |

## Steps

### Step 0: Housekeeping

- Make the renames above first. In IntelliJ, right-click the package and choose Refactor → Rename. macOS ignores filename case, and git can miss a case-only rename like `Exception` → `exception`. Rename before `git init`.
- Move the project out of OneDrive, for example to `~/dev/Meditrack`. Syncing a `.git` folder can create conflict copies or corrupt the repo.
- Pick one JDK. `.idea/misc.xml` points IntelliJ at Zulu 17, while the terminal's default `java` is Zulu 21. Both are installed, and everything in this assignment works on either. Make them match and record the choice in Step 1.
- Run `git init`, add `.idea/` and `*.iml` to `.gitignore` (`out/` is already there), commit, and push to GitHub. After that, use one branch per step (`feature/entities`) and merge through pull requests. Write commit messages like `feat: add Patient deep clone`.

### Step 1: `docs/Setup_Instructions.md`

- Take screenshots of `java -version`, `javac -version`, IntelliJ's Project Structure → SDK page, and a compile-and-run in the terminal.
- `JAVA_HOME` was unset when I checked. If you set it, add `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` to `~/.zshrc` (use `-v 17` if you chose 17) and screenshot `echo $JAVA_HOME`.
- Add a short JDK vs JRE vs JVM explanation. Do this now while the setup is fresh.

### Step 2: Building blocks with no dependencies

Write these in order so each file compiles as you go.

1. `Specialization` and `AppointmentStatus` enums, in `entity`. Give `Specialization` a constructor and a field, such as a display name or base fee.
2. `Constants`: `TAX_RATE` and file paths as `public static final`, plus a `static {}` block.
3. `InvalidDataException` and `AppointmentNotFoundException`, each with a message constructor and a message-plus-cause constructor (exception chaining).
4. `Payable` (an amount method plus a `default` method that adds tax) and `Searchable<T>` (`search(String keyword)` plus a `default` case-insensitive match helper).
5. `Validator` (static checks that throw `InvalidDataException`), `IdGenerator` (a static `AtomicInteger`), and `DateUtil` (`DateTimeFormatter` parse and format).

### Step 3: Entities (Core OOP 35 pts, Basics 10 pts)

- **Hierarchy:** abstract `MedicalEntity` (id, an abstract `displayDetails()`, one concrete shared method) → `Person` (name, email, phone) → `Doctor` (specialization, fee) and `Patient` (age, a `List<String>` medical history). Make `Appointment` extend `MedicalEntity` too, so one `DataStore<T extends MedicalEntity>` can hold all three.
- **Encapsulation (8):** private fields and getters/setters, with every setter calling `Validator`.
- **Inheritance (10):** `super(...)` calls plus at least one `this(...)` overload for constructor chaining.
- **Polymorphism (7):**
  - Overload `searchPatient(int id)`, `searchPatient(String name)` and `searchPatient(int minAge, int maxAge)`. An id search and an age search can't both take a single `int`, because the signatures would be identical. That's why age takes a range.
  - For overriding, use a `Bill` base class whose `generateBill()` returns a `BillSummary`. Subclasses such as `ConsultationBill` and `InsuredBill` override it. Call it through a `Bill` variable in a loop to show dynamic dispatch.
- **Cloneable:** `Patient` needs a mutable nested field (the history list), or there's nothing to deep-copy. `Appointment.clone()` must clone its `Patient` (and `Doctor`) instead of copying references. Test it: clone, change the clone's list, and check the original is untouched. Show the shallow version failing the same check.
- **`BillSummary`:** a `final` class with `private final` fields, no setters, and any list copied on the way in and out. A `record` is shorter, but it hides what the rubric checks, so write it by hand.
- **Supporting methods:** `equals` and `hashCode` by id, `toString`, and `Comparable` or `Comparator`s for sorting later.
- **Basics:** make each item easy for a grader to find.
  - Show all four access levels: `private` fields, `protected` in `MedicalEntity`, a package-private helper, and the `public` API.
  - Show static vs instance state, such as the `IdGenerator` counter vs a per-object field.
  - Show the static block.
  - Show a primitive cast, such as `(double) total / count` in an average.

### Step 4: `DataStore<T>` and services (15 pts)

- **`DataStore<T extends MedicalEntity>`:** a `HashMap<Integer, T>` inside, with `add`, `get`, `remove`, and `getAll` (returning a new `ArrayList`). Implement `Iterable<T>` so you practice writing an `Iterator`.
- **`PatientService` and `DoctorService`:** CRUD plus search, implementing `Searchable`.
- **`AppointmentService`:** create (both ids must exist, and a doctor's slot can't be double-booked), view, and cancel. Cancel sets `CANCELLED` and throws `AppointmentNotFoundException` for an unknown id.
- **Billing:** tax comes from `Constants.TAX_RATE` and the result is a `BillSummary`. For the Strategy bonus, put the discount or insurance calculation behind a `BillingStrategy` interface.
- **Rule:** services throw exceptions and never print. Only `Main` catches and prints.

### Step 5: `Main` menu

- Use a loop with a `switch` over Patients, Doctors, Appointments, Billing, Search and Exit.
- Read input with `Scanner.nextLine()` and parse it with `Integer.parseInt` inside `try/catch`. `nextInt()` leaves the newline in the buffer and breaks the next `nextLine()`, and bad input crashes the program.
- Handle `args` for `--loadData` now with a placeholder message. Fill in the real loading in bonus A.
- Seed a few sample doctors and patients at startup so the demo isn't empty.

### Step 6: `test/TestRunner`

- Write a `main` with helpers `assertEquals`, `assertTrue` and `assertThrows`. Wrap each test in `try/catch` and print PASS or FAIL. Print a final count and call `System.exit(1)` if anything failed.
- Cover validator rejections, store CRUD, the three searches, shallow vs deep clone, `BillSummary` immutability, the cancel flow, and the unknown-id exception.
- **Concurrency test:** start 10 threads that each call `IdGenerator` 100,000 times, and assert 1,000,000 unique ids. Run it once with a plain `int` counter to see the race, then switch to `AtomicInteger`. Use 100,000 calls per thread. With 1,000, a plain `int` counter produced duplicates in only 8 of 10 test runs, because each thread can finish before the next one starts.
- Write each test right after the class it covers, and run the suite before every commit.

### Step 7: Bonus features (pick two, 20 pts)

| Bonus | Effort (estimate) | Learning objectives it covers |
|---|---|---|
| A. File I/O | Medium | CSV parsing, serialization, try-with-resources |
| B. Design patterns | Medium to high | Singleton, Factory, Observer, `TimerTask`, `AtomicInteger` |
| C. AI helper | Low to medium | None of the listed objectives |
| D. Streams | Low | Streams and lambdas |

Suggested pick: A and D. Both build directly on the finished services, and D is the cheapest 10 points. Swap D for B if you want practice with patterns and `TimerTask`. C fits the learning objectives least.

- **A:**
  - Use `split(",", -1)` in `CSVUtil`. The `-1` keeps trailing empty fields, which plain `split(",")` drops.
  - A comma inside a name breaks the parsing, so reject commas in `Validator`.
  - Use try-with-resources for every reader and writer.
  - Add `Serializable` with `ObjectOutputStream` as a second format.
  - Load on `--loadData` and save on exit.
- **D:**
  - Filter doctors by `Specialization`.
  - Compute the average fee with `mapToDouble(...).average()`.
  - Count appointments per doctor with `Collectors.groupingBy(..., Collectors.counting())`.
  - Expose these under a "Reports" menu item.
- **B:**
  - Use a lazy Singleton for `IdGenerator` and an eager Singleton for config.
  - Add a `BillFactory` that returns your `Bill` subclasses.
  - Add an observer interface that `AppointmentService` notifies on create and cancel, optionally with a `TimerTask` reminder.
- **C:**
  - `AIHelper` holds a keyword → `Specialization` map for `recommendDoctor(symptoms)`.
  - `suggestSlots(doctorId, date)` skips hours that are already booked.

### Step 8: `docs/JVM_Report.md`

Write it after your code runs, so each section can show evidence from your own classes.

- **Class loader:** `java -Xlog:class+load -cp out com.airtribe.meditrack.Main` shows each class as it loads and where it came from.
- **Runtime data areas:** describe the heap, per-thread stack, method area, PC register and native method stack. Tie each to your code, for example `new Patient()` on the heap and local variables in a stack frame. `-Xmx` and `-Xss` set heap and stack sizes.
- **Execution engine:** `javap -c -p -cp out com.airtribe.meditrack.entity.Person` prints the bytecode the engine runs.
- **JIT vs interpreter:** time a loop-heavy method with `-Xint` (interpreter only) and without it. `-XX:+PrintCompilation` lists what the JIT compiles.
- **Write Once, Run Anywhere:** `.java` compiles to `.class` bytecode, which any platform's JVM runs. Run your `out/` folder on a second machine or JDK if you can.

### Step 9: JavaDocs, README, final check

- Add `/** ... */` with `@param`, `@return` and `@throws` to every public class and method. Generate the docs with `javadoc -d docs/api -sourcepath src -subpackages com.airtribe.meditrack`.
- In `README.md`, give the build and run commands, explain `--loadData`, name the bonuses you chose, and say where each rubric item lives in the code.
- From a fresh clone, all three of these must work:

  ```bash
  javac -d out $(find src -name "*.java")
  java -cp out com.airtribe.meditrack.test.TestRunner
  java -cp out com.airtribe.meditrack.Main --loadData
  ```

- Merge the last pull request and tag it `v1.0`.

## Notes

- The point values in the assignment add up to 90 (10 + 10 + 35 + 15 + 20). Testing, JavaDocs and Git have no points listed, even though they are in the learning objectives. Ask your mentor whether another 10 points cover them. The plan includes them either way.
- The compile, `javap`, `-Xint`, `-XX:+PrintCompilation`, `-Xlog:class+load` and `javadoc` commands above were checked against the skeleton on JDK 21.

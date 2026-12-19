# JVM Report: how MediTrack runs on the Java Virtual Machine

All outputs below were produced on the development machine:
macOS (x86_64 JDKs), Azul Zulu 21.0.11 as the default `java`, Zulu 17.0.18 as a second JDK, 64 GB RAM.
Source: the MediTrack project in this repository.

## 1. Big picture

```
 .java source ──javac──▶ .class bytecode ──▶ JVM
                                              ├─ Class Loader subsystem   (find, load, link, initialise classes)
                                              ├─ Runtime Data Areas       (Heap, Stacks, Metaspace, PC registers)
                                              └─ Execution Engine         (Interpreter, JIT compiler, Garbage Collector)
```

`javac` does not produce machine code. It produces bytecode, which the JVM executes.
For example, `Bill.calculateTax(double)` (`return amount * Constants.TAX_RATE;`) compiles to this
(`javap -c -p Bill.class`):

```
dload_1          // push the parameter 'amount'
ldc2_w #19       // double 0.04d   (TAX_RATE is a compile-time constant, so it is inlined)
dmul             // multiply
dreturn          // return the double
```

## 2. Class Loader subsystem

### 2.1 The three built-in loaders and parent delegation

| Loader | Loads | Seen in MediTrack |
|---|---|---|
| Bootstrap (shown as `null` in Java) | Core `java.base` classes | `String`, `List`, `LocalDateTime`, `Scanner` |
| Platform | Other JDK modules | `java.sql.Driver` (used only as a demo) |
| Application (System) | Classes on `-cp` | `Main`, `Patient`, `ConsultationBill`, ... |

Delegation rule: a loader first asks its parent to load a class. It loads the class itself only when the parent cannot.
So a project class can never replace `java.lang.String`.

Evidence (a small throw-away class, run with `-cp out:bench`):

```
Bench loader        : jdk.internal.loader.ClassLoaders$AppClassLoader@2c854dc5
ConsultationBill    : jdk.internal.loader.ClassLoaders$AppClassLoader@2c854dc5
String loader       : null
java.sql.Driver     : jdk.internal.loader.ClassLoaders$PlatformClassLoader@330bedb4
App parent          : jdk.internal.loader.ClassLoaders$PlatformClassLoader@330bedb4
Platform parent     : null
```

`null` means the bootstrap loader. The chain is Application → Platform → Bootstrap.

`-Xlog:class+load` shows where each class came from:

```
java.lang.String   source: shared objects file          (JDK class cache, CDS archive)
java.util.Scanner  source: jrt:/java.base                (read from the JDK runtime image)
com.airtribe.meditrack...  source: file:/.../out/        (our compiled classes)
```

### 2.2 Load, link, initialise

1. **Load.** Read the `.class` bytes and create the class in Metaspace.
2. **Link.** *Verify* the bytecode is well formed, *prepare* static fields with default values, *resolve* symbolic references.
3. **Initialise.** Run static initialisers, top to bottom.

MediTrack makes the initialisation step visible through its two singletons:

- `AppConfig` is an eager singleton. Its instance is created in a static block, so it is built when the class is first used (initialised).
- `IdGenerator` is a lazy singleton. Its instance is created on the first call to `getInstance()`. The method is `synchronized`, so concurrent callers get one instance. `TestRunner` checks this with 64 threads.

Classes are loaded lazily: `BillFactory` is not loaded until the first bill is created.

## 3. Runtime Data Areas

| Area | Shared by | Holds | MediTrack example |
|---|---|---|---|
| Heap | All threads | Objects and arrays | Every `Patient`, `Doctor`, `Appointment`, `BillSummary`; the lists inside `DataStore`; `String`s |
| Java Stack | One per thread; one frame per method call | Local variables, operands, return address | In `ConsultationBill.generateBill()`: the local `fee`, `tax`, `lines` (references only; the `List` is on the heap) |
| Method Area (Metaspace) | All threads | Class metadata, method bytecode, constant pool | Structure of `Bill`, `Patient`, `specializationEnum`, `Constants` |
| PC Register | One per thread | Address of the bytecode instruction being run | Each thread has its own; the `main` thread and the 64 test threads do not interfere |
| Native Method Stack | One per thread | Frames for native (C/C++) methods | Reading `System.in` for `Scanner`; `System.nanoTime()` |

Notes tied to the project:

- **Heap vs stack.** `Patient p = new Patient(...)` puts the reference `p` on the stack and the object on the heap. When the method returns, the frame is gone. The `Patient` stays alive while `PatientService`'s `DataStore` still references it.
- **Immutability.** `BillSummary` is `final` and copies its `lineItems` list in. Callers cannot change a bill after it is built. This is safe to share between threads.
- **Metaspace.** In Java 8 and later, Metaspace replaced PermGen. It uses native memory, so it is not limited by the `-Xmx` heap size.
- **Garbage collection.** Objects that nothing references become garbage, for example the old values after an update. The collector reclaims them. We never free memory by hand.

JVM defaults on this machine (`java -XX:+PrintFlagsFinal -version`):

| Flag | Value | Meaning |
|---|---|---|
| `InitialHeapSize` | 1073741824 | 1 GB (1/64 of RAM) |
| `MaxHeapSize` | 17179869184 | 16 GB (1/4 of RAM) |
| `MetaspaceSize` | 22020096 | About 21 MB, point at which the first Metaspace GC triggers |
| `MaxMetaspaceSize` | unlimited | Grows with native memory |
| `ThreadStackSize` | 1024 | 1 MB stack per thread |
| `UseG1GC` | true | Default collector |

## 4. Execution Engine

The engine runs the bytecode. It has three parts:

1. **Interpreter.** Executes bytecode one instruction at a time. It starts at once and is slow.
2. **JIT compiler.** Watches for "hot" methods (called or looped many times) and compiles them to native machine code.
3. **Garbage collector.** Frees unreachable heap objects (G1 here).

### 4.1 JIT versus interpreter

HotSpot uses tiered compilation. Methods start interpreted. Warm methods are compiled quickly by C1 (tier 3, with profiling). Hot methods are recompiled by C2 (tier 4, heavily optimised).

Evidence from `-XX:+PrintCompilation` on MediTrack's `IdGenerator.generateId()`, which `TestRunner` calls many times:

```
360  582  3  com.airtribe.meditrack.util.IdGenerator::generateId (8 bytes)      <- C1, tier 3
364  586  4  com.airtribe.meditrack.util.IdGenerator::generateId (8 bytes)      <- C2, tier 4
366  582  3  com.airtribe.meditrack.util.IdGenerator::generateId (8 bytes)  made not entrant   <- C1 version retired
```

The exact numbers differ per run, but the order (tier 3, then tier 4, then tier 3 retired) was the same in three repeated runs. The first column is milliseconds since JVM start. The third is the tier. Once the tier 4 version is ready, the tier 3 version is retired ("made not entrant").

Benchmark. `TestRunner` is too short to show the effect (about 450 ms with or without the JIT, mostly JVM start-up). So I used a throw-away loop that creates 200,000 `ConsultationBill` objects and calls `generateBill()` on each. This is CPU-bound work.

| Mode | Command | Run 1 | Run 2 | Run 3 |
|---|---|---|---|---|
| Default (interpreter + JIT) | `java -cp out:bench Bench` | 564 ms | 554 ms | 552 ms |
| Interpreter only | `java -Xint -cp out:bench Bench` | 14747 ms | 13980 ms | 13304 ms |

The JIT-enabled runs were about 25 times faster. The benchmark is rough (no warm-up harness, one machine, `String.format` dominates the loop). The size of the gap is what matters here, not the exact numbers.

## 5. Write Once, Run Anywhere (WORA)

The same compiled `.class` files, built once with `javac --release 17`, ran unchanged on two different JVMs:

```
java 21  (Zulu 21.0.11):  RESULT: 142 passed, 0 failed
java 17  (Zulu 17.0.18):  RESULT: 142 passed, 0 failed
```

The bytecode is platform neutral. Each platform has its own JVM that turns it into native instructions. The same files would run on Windows or Linux with a JVM for that system.

The limit is the class file version. Classes compiled by JDK 21 (class file version 65) do not run on JDK 17:

```
Error: LinkageError occurred while loading main class com.airtribe.meditrack.test.TestRunner
	java.lang.UnsupportedClassVersionError: com/airtribe/meditrack/test/TestRunner has been compiled by a more recent version of the Java Runtime (class file version 65.0), this version of the Java Runtime only recognizes class file versions up to 61.0
```

Compiled with `--release 17` the class files carry version 61 and run on both JVMs. This matters here because IntelliJ in this project is set to JDK 17 (`zulu-17`), while the terminal default is JDK 21.

## 6. How to reproduce

```bash
# Build and run tests
javac -d out $(find src -name "*.java")
java -cp out com.airtribe.meditrack.test.TestRunner

# Class loading log
echo 0 | java -Xlog:class+load -cp out com.airtribe.meditrack.Main | grep -E "java.lang.String |java.util.Scanner|meditrack.Main "

# JIT activity
java -XX:+PrintCompilation -cp out com.airtribe.meditrack.test.TestRunner | grep IdGenerator

# JVM defaults
java -XX:+PrintFlagsFinal -version | grep -E "InitialHeapSize|MaxHeapSize|MetaspaceSize|ThreadStackSize|UseG1GC"

# Bytecode
javap -c -p -cp out com.airtribe.meditrack.entity.Bill

# Build for an older JVM
javac --release 17 -d out17 $(find src -name "*.java")
```

The `Bench` class used in sections 2 and 4 is not part of the project. It is a short main method that prints
`getClassLoader()` for several classes and times a loop of `new ConsultationBill("P", 500).generateBill()`.

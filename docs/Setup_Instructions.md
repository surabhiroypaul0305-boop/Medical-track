# MediTrack: Java setup instructions

These steps were run on macOS with Azul Zulu JDK 21 and IntelliJ IDEA.
Commands marked "verified" were run on this machine and the output shown is real.

## 1. JDK, JRE and JVM

| Term | What it is | Contains |
|---|---|---|
| **JVM** (Java Virtual Machine) | The program that loads and runs bytecode (`.class` files). One implementation per OS and CPU. | Class loader, runtime memory areas, interpreter, JIT compiler, garbage collector |
| **JRE** (Java Runtime Environment) | What you need to run Java programs | JVM + the standard class library (`java.base`, ...) |
| **JDK** (Java Development Kit) | What you need to write and build Java programs | JRE + the compiler `javac`, `javadoc`, `javap`, `jshell`, `jar`, and other tools |

JDK ⊃ JRE ⊃ JVM. To build MediTrack you need a JDK, not only a JRE.
Since Java 11 Oracle no longer ships a separate JRE download, and the JDK is the normal install.

## 2. Install a JDK

1. Open <https://www.azul.com/downloads/> and choose **Java 21 (LTS)**, **JDK** package, your OS and CPU (Apple silicon = `arm64`, Intel = `x86_64`). Other vendors (Temurin, Oracle JDK, Corretto) work the same way.
2. Download the `.pkg` (macOS), `.msi` (Windows) or `.deb`/`.rpm`/`.tar.gz` (Linux) and run the installer.
3. On macOS the JDK lands in `/Library/Java/JavaVirtualMachines/zulu-21.jdk`.

JDKs installed on this machine (verified, `/usr/libexec/java_home -V`):

```
Matching Java Virtual Machines (3):
    21.0.11 (x86_64) "Azul Systems, Inc." - "Zulu 21.50.19" /Library/Java/JavaVirtualMachines/zulu-21.jdk/Contents/Home
    17.0.18 (x86_64) "Azul Systems, Inc." - "Zulu 17.64.17" /Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home
    1.7.0_352 (x86_64) "Azul Systems, Inc." - "Zulu 7.56.0.11" /Library/Java/JavaVirtualMachines/zulu-7.jdk/Contents/Home
```

MediTrack needs Java 17 or later (it uses `switch` arrow cases, `List.of`, and streams).

## 3. Set `JAVA_HOME`

`JAVA_HOME` tells build tools and some IDEs which JDK to use.

**macOS (zsh).** Add this line to `~/.zshrc`:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

Then reload the shell and check:

```bash
source ~/.zshrc
echo $JAVA_HOME
```

Verified result of the command with `-v 21`:

```
/Library/Java/JavaVirtualMachines/zulu-21.jdk/Contents/Home
```

Use `-v 17` to select JDK 17 instead. On this machine `JAVA_HOME` was **not set** before this step. `java` still worked, because `/usr/bin/java` on macOS finds the newest installed JDK.

**Windows.** System Properties > Environment Variables > New (system variable): `JAVA_HOME` = `C:\Program Files\Zulu\zulu-21`. Add `%JAVA_HOME%\bin` to `Path`.

**Linux.** Add `export JAVA_HOME=/usr/lib/jvm/<your-jdk>` and `export PATH=$JAVA_HOME/bin:$PATH` to `~/.bashrc`.

## 4. Verify the installation

```bash
java -version
javac -version
```

Verified output on this machine:

```
openjdk version "21.0.11" 2026-04-21 LTS
OpenJDK Runtime Environment Zulu21.50+19-CA (build 21.0.11+10-LTS)
OpenJDK 64-Bit Server VM Zulu21.50+19-CA (build 21.0.11+10-LTS, mixed mode, sharing)
javac 21.0.11
```

If `javac` says "command not found" you have only a JRE, or `PATH` points to the wrong place. Install a JDK and check `which java`.

## 5. Build, run and test from the terminal

Run from the project root (the folder that contains `src`).

```bash
# compile all sources into the out/ folder
javac -d out $(find src -name "*.java")

# run the console app
java -cp out com.airtribe.meditrack.Main

# run with built-in sample data (2 doctors, 2 patients, 1 appointment)
java -cp out com.airtribe.meditrack.Main --loadData

# run the manual test suite (prints PASS/FAIL per check and a RESULT line)
java -cp out com.airtribe.meditrack.test.TestRunner
```

Verified: the build has no errors, and the test run ends with:

```
RESULT: 142 passed, 0 failed
```

The Java command-line options `-cp` (class path) and the fully qualified class name are required, because the classes live in packages under `com.airtribe.meditrack`.

Generate the API documentation (optional):

```bash
javadoc -quiet -d docs/api -sourcepath src -subpackages com.airtribe.meditrack
```

This works but prints about 100 "no comment" warnings, because not every public member has a Javadoc comment yet.

## 6. IntelliJ IDEA setup

1. **Open the project.** File > Open, choose the `Meditrack` folder.
2. **Set the SDK.** File > Project Structure (`Cmd ;` on macOS, `Ctrl+Alt+Shift+S` on Windows/Linux) > Project > SDK.
   - Pick an installed JDK (for example `zulu-21`), or choose **Add SDK > Download JDK** and select Azul Zulu 21.
   - Set **Language level** to match, or to 17 if you pick 17.
3. **Mark the source folder.** In Project Structure > Modules > Sources, `src` must be blue (Sources). Right-click `src` > Mark Directory as > Sources Root if it is not.
4. **Run the app.** Open `Main.java` and click the green arrow next to `main`.
   To pass `--loadData`: Run > Edit Configurations > select `Main` > Program arguments > `--loadData`.
5. **Run the tests.** Open `test/TestRunner.java` and click the green arrow next to `main`.

Note for this project: its saved IntelliJ settings (`.idea/misc.xml`) say `project-jdk-name="zulu-17"` and `languageLevel="JDK_17"`, while the terminal default JDK is 21. Both work. If you compile in the terminal with JDK 21 and run with JDK 17, you get `UnsupportedClassVersionError`. Compile with `javac --release 17 ...`, or use the same JDK for both. See `JVM_Report.md`, section 5.

## 7. Screenshots

The commands and outputs above are real. Screenshots **must be taken by you** on your machine; I cannot capture them.
Save each image into `docs/images/` with the file name below, and the links will work.

| # | What to capture | File name |
|---|---|---|
| 1 | Terminal: `java -version` and `javac -version` | `docs/images/01-java-version.png` |
| 2 | Terminal: `echo $JAVA_HOME` | `docs/images/02-java-home.png` |
| 3 | IntelliJ: File > Project Structure > Project (SDK and language level visible) | `docs/images/03-intellij-sdk.png` |
| 4 | Terminal: compile command and app running with a menu | `docs/images/04-compile-run.png` |
| 5 | Terminal or IntelliJ: `TestRunner` output ending in `RESULT: 142 passed, 0 failed` | `docs/images/05-testrunner.png` |

Embedded once the files exist:

![java -version and javac -version](images/01-java-version.png)
![JAVA_HOME](images/02-java-home.png)
![IntelliJ SDK settings](images/03-intellij-sdk.png)
![Compile and run](images/04-compile-run.png)
![TestRunner result](images/05-testrunner.png)

## 8. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `javac: command not found` | Only a JRE is installed, or `PATH` is wrong. Install a JDK; check `which javac`. |
| `Error: Could not find or load main class ...` | Wrong class path or missing package name. Run from the project root and use `-cp out` and the full name `com.airtribe.meditrack.Main`. |
| `UnsupportedClassVersionError` | Classes were compiled by a newer JDK than the one running them. Use the same JDK, or compile with `--release 17`. |
| IntelliJ shows red `import` lines | `src` is not marked as Sources Root, or no SDK is selected (step 6). |
| `error: invalid source release` | The `--release` value is higher than the JDK that is running `javac`. |

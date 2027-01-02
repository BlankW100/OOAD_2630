# Industrial Training Management System (ITMS)

**Course:** CCP6224 Object-Oriented Analysis and Design (MMU, 2026/2027 Trimester 2630)
**Type:** Java Swing desktop prototype

---

## 1. Introduction / Summary

ITMS is a desktop prototype that manages the full industrial-training (internship)
lifecycle for four actors. A student applies to internship opportunities; a
coordinator approves/rejects applications and creates placements; an academic
supervisor reviews weekly reports; and a company supervisor submits a final
evaluation.

The system starts on a **Role Selection** screen (no login/password — pick a
sample account) and opens the matching dashboard. All data is pre-seeded in
memory on startup so every workflow and edge case can be demonstrated
immediately.

### Core features by role
| Role | What they can do |
| :--- | :--- |
| **Student** | Browse opportunities (with remaining slots), apply, track application statuses, submit weekly reports (duplicate-week rule enforced). |
| **Coordinator** | Create/edit companies/opportunities, approve/reject applications, assign academic supervisors, view a summary dashboard. |
| **Academic Supervisor** | View their assigned placements + weekly reports, mark Pending / Reviewed / Revision Required with feedback, record the company supervisor by name and email. |
| **Company Supervisor** | View assigned interns, submit a one-time final evaluation (3 scores 1–5 + comment), view the result. |

### Architecture (BCE)
The code is strictly layered — **Boundary** (Swing UI) → **Control** (business
logic) → **Entity** (data). UI classes contain no business rules and
control/entity classes contain no Swing imports.

- **Inheritance + polymorphism:** abstract `User` → `Student`, `Coordinator`,
  `AcademicSupervisor`, `CompanySupervisor`, each overriding `getRole()`.
- **Design pattern — Strategy** (in `PlacementController`): approval rules are
  encapsulated as `ApprovalPolicy` strategies
  (`CapacityValidationPolicy`, `SinglePlacementPolicy`) that the controller
  runs before approving an application.

---

## 2. Dependencies

This project is intentionally **zero-dependency** — it uses only the standard
JDK. Nothing to download beyond Java itself.

| Requirement | Version | Notes |
| :--- | :--- | :--- |
| **JDK** | **21 (LTS)** | Compiled with `--release 21`. Any JDK 21+ works (Temurin, Oracle, Zulu, Microsoft Build of OpenJDK). |
| GUI toolkit | Java Swing (`javax.swing`) | Bundled with the JDK — no install. |
| External libraries | **None** | No frameworks, no database, no build tool (Maven/Gradle not required). |
| OS | Windows / Linux / macOS | Any OS with a JDK and a graphical display. |

> A graphical desktop environment is required because the UI is Swing (it will
> not run on a headless server without a virtual display such as `Xvfb`).

### Check your Java version
```bash
java -version      # must report 21 or higher
javac -version
```
If you don't have a JDK, install one (examples):
- **Windows:** `winget install EclipseAdoptium.Temurin.21.JDK`
- **Debian/Ubuntu:** `sudo apt install openjdk-21-jdk`
- **macOS (Homebrew):** `brew install temurin@21`

---

## 3. How to run (works on any device)

The program is a plain `javac` / `java` project — no IDE or build tool needed.
`.java` filenames match their public class names, and there are no
OS-specific paths, so the same commands work on Linux, macOS, and Windows.

### Linux / macOS
```bash
mkdir -p out
find src -name '*.java' > sources.txt
javac --release 21 -encoding UTF-8 -d out @sources.txt
java -cp out itms.Main
```

### Windows (PowerShell)
```powershell
if (Test-Path out) { Remove-Item out -Recurse -Force }
New-Item -ItemType Directory out | Out-Null
$sources = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac --release 21 -encoding UTF-8 -d out $sources
java -cp out itms.Main
```

### Windows (Command Prompt)
```bat
mkdir out
javac --release 21 -encoding UTF-8 -d out -sourcepath src src/itms/Main.java
java -cp out itms.Main
```

On launch, the **Role Selection** window appears. Pick any sample account and
click **Open Dashboard**. Use **Back to Role Selection** in any dashboard to
switch accounts.

---

## 4. Sample accounts (pre-loaded)

| Role | Name | ID | Notes |
| :--- | :--- | :--- | :--- |
| Student | Alice Tan | S001 | Two pending applications (demo approval + auto-cancel). |
| Student | Bob Lim | S002 | Approved placement at InnoData (other application auto-cancelled) with a company supervisor (demo evaluation). |
| Student | Chen Wei | S003 | Approved placement at TechSol; mixed-status weekly reports; no company supervisor yet. |
| Student | Devi Raman | S004 | Pending application for the capacity-1 opportunity (demo capacity rejection). |
| Coordinator | Dr. Maria Gomez | C001 | Approvals, company/opportunity editing, summary. |
| Academic Supervisor | Prof. Raj Kumar | A001 | Supervises Chen's placement. |
| Academic Supervisor | Dr. Siti Aminah | A002 | Supervises Bob's placement. |
| Company Supervisor | Mr. David Ng | M001 | TechSol. |
| Company Supervisor | Ms. Priya Nair | M002 | InnoData — assigned to Bob (demo evaluation + duplicate block). |

There is one opportunity with **capacity = 1** (`OPP003`, DevOps Trainee) so the
capacity-rejection rule is easy to demonstrate: as Alice, apply to OPP003; then as
the Coordinator approve Devi's application and try to approve Alice's.

---

## 5. Project layout
```
OOAD_2630/
├── src/itms/
│   ├── Main.java                  # entry point (seeds data, launches on EDT)
│   ├── boundary/                  # <<boundary>> Swing UIs
│   ├── control/                   # <<control>> logic + Strategy pattern
│   └── entity/                    # <<entity>> data + DataStore
├── test/SmokeTest.java            # headless check of the 5 mandatory tests + extra rules
└── README.md
```

---

## 6. Testing

A headless `test/SmokeTest.java` exercises the controllers to verify the five
mandatory functional tests (spec §7) without opening the GUI:

```bash
# after compiling src into out/ (see section 3)
javac --release 21 -encoding UTF-8 -cp out -d out test/SmokeTest.java
java -cp out SmokeTest
```
Expected result: `PASSED=36 FAILED=0`, covering:
1. Successful approval creates a placement and auto-cancels the student's other applications.
2. Capacity rejection blocks approval when the opportunity is full (app stays Pending).
3. Report review + feedback rules, and the duplicate-week rule (blocked unless *Revision Required*).
4. Valid final evaluation submitted and viewable (+ authorization and score-range checks).
5. Duplicate final evaluation blocked.
6. Company/opportunity editing, including the capacity and company-change limits.
7. Only the assigned academic supervisor can read or review reports or record a company supervisor.
8. Company supervisor recorded by name and email: account reused or created, wrong company blocked.
9. A placed student cannot apply again, the summary counts only Reviewed reports, and a report can be set back to Pending.

---

## 7. Company Supervisor Role 4 Usage Guide

1. On the **Role Selection** screen, choose **Ms. Priya Nair (M002)** to demonstrate the pre-loaded final-evaluation workflow.
2. Open the **Company Supervisor Dashboard**. The table lists only placements assigned to the selected company supervisor.
3. Select **Bob Lim's PLC002 placement**.
4. Set **Work Performance**, **Professionalism**, and **Communication** to any integer from 1 to 5, enter a short comment, and click **Submit Final Evaluation**.
5. The first submission creates and displays a `FinalEvaluation` with an average score and timestamp.
6. Attempt a second submission for the same placement. The system shows a warning: a final evaluation already exists and duplicate submissions are blocked.

### Role 4 architecture

| Class | Layer | Responsibility |
| :--- | :--- | :--- |
| `CompanySupervisorUI` | Boundary | Displays assigned interns and the evaluation form; forwards actions to the controller. |
| `EvaluationController` | Control | Loads assigned placements and validates placement authorization, score range, comment, and duplicate evaluation. |
| `CompanySupervisor` | Entity | Represents a company-supervisor account and its company ID. |
| `FinalEvaluation` | Entity | Stores placement ID, three 1–5 scores, comment, and timestamp. |
| `Placement` | Entity | Links the assigned company supervisor to the approved placement. |
| `DataStore` | Entity | Stores evaluations and provides placement/evaluation lookup helpers. |

The strict evaluation rules are implemented in `EvaluationController.submitEvaluation(...)`: the placement must exist, must have an assigned company supervisor, must belong to the current supervisor, scores must be 1–5, a comment is required, and a placement may have only one evaluation.

### Role 4 test evidence

The headless `SmokeTest` verifies the following Role 4 cases:

- Valid evaluation submission for Bob / `PLC002`.
- The submitted evaluation is retrievable and visible afterward.
- A different company supervisor cannot evaluate another supervisor's placement.
- Scores outside 1–5 are rejected.
- A second evaluation for `PLC002` is rejected with a clear duplicate-submission warning.

Current result: `PASSED=36 FAILED=0`.

The corresponding UML artifact is `docs/diagrams/Sequence_Final_Evaluation.drawio`; it shows the `CompanySupervisorUI` → `EvaluationController` → `DataStore` interaction, authorization alternatives, score validation, and duplicate-prevention alternative.

### Role 4 sequence diagram

The following sequence diagram shows the final-evaluation submission flow, including authorization failure and duplicate-evaluation prevention:

![Sequence Diagram 2: Submit Final Evaluation](docs/diagrams/Sequence_Final_Evaluation.png)

Source: `docs/diagrams/Sequence_Final_Evaluation.drawio`

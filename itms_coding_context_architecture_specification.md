# ITMS Coding Context & Architecture Specification
**Course:** CCP6224 Object-Oriented Analysis and Design (2026/2027 Trimester 2630, MMU)
**Project:** Industrial Training Management System (ITMS) — Desktop Prototype
**Repository:** `https://github.com/BlankW100/OOAD_2630.git`
**Deadline:** 17 January 2027, 11:59 pm (Internal Target: 16 January 2027)


---

## 1. Tech Stack & Non-Negotiable Technical Constraints
* **Language & JDK:** Java 21 LTS (standard JDK only; no external frameworks or libraries).
* **GUI:** Java Swing (`javax.swing`) — zero external dependencies for clean CLI compilation.
* **Data Storage:** In-memory collections (`ArrayList`/`HashMap`) or local `.csv`/`.txt` files via `DataStore`. No external database, email service, or real authentication/passwords.
* **Linux & CLI Portability (Strict):**
  * Must compile and run via command line (`javac` / `java`) on Linux without any IDE.
  * No Windows-specific paths (`\\`, drive letters) or IDE-only config dependencies.
  * `.java` filenames **must strictly match** public class name casing (e.g., `Student.java`, `WeeklyReport.java`).
* **OO & Architecture Rules:**
  * Strictly separate **Boundary (`<<boundary>>` UI)**, **Control (`<<control>>` Logic)**, and **Entity (`<<entity>>` Data)** layers. No Swing imports in Control/Entity classes; no business rules in Boundary classes.
  * Demonstrate **inheritance, delegation, and polymorphism** (all 4 role entities inherit from abstract `User` and override `getRole()`).
  * Implement **at least ONE justified Design Pattern** inside `PlacementController` (Role 2).

---

## 2. Locked Class Directory (21 Core Classes + Entry Point)

All classes follow the team's locked BCE architecture and ownership:

| Layer / Stereotype | Class Name | File Name | Owner | Inheritance / Pattern | Primary Responsibility |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Entry** | `Main` | `Main.java` | Role 1 | — | Loads sample data into `DataStore` and launches `RoleSelectionUI` on Swing EDT. |
| `<<boundary>>` | `RoleSelectionUI` | `RoleSelectionUI.java` | Role 1 | — | Entry screen to pick a sample user account and open the matching role UI. |
| `<<boundary>>` | `StudentUI` | `StudentUI.java` | Role 1 | — | Student dashboard: browse/apply, view statuses, submit weekly reports (and handle duplicate-week validation unless `Revision Required`). |
| `<<control>>` | `ApplicationController` | `ApplicationController.java` | Role 1 | — | Handles applying for opportunities, viewing application statuses, and student weekly report submission/resubmission. |
| `<<entity>>` | `User` | `User.java` | Role 1 | `abstract` base class | Common `userId`, `name`, `email`, and abstract `getRole()`. |
| `<<entity>>` | `Student` | `Student.java` | Role 1 | `extends User` | Student profile details (`studentId`, `programme`). |
| `<<entity>>` | `Application` | `Application.java` | Role 1 | — | Tracks student applications and status (`Pending`, `Approved`, `Rejected`, `Cancelled`). |
| `<<boundary>>` | `CoordinatorUI` | `CoordinatorUI.java` | Role 2 | — | Coordinator dashboard: CRUD companies/opportunities, approve/reject applications, assign academic supervisor, view summary. |
| `<<control>>` | `PlacementController` | `PlacementController.java` | Role 2 | **Uses Design Pattern** | Manages companies/opportunities, capacity validation, approvals, auto-cancelling other apps, academic supervisor assignment, and summary counts. |
| `<<entity>>` | `Coordinator` | `Coordinator.java` | Role 2 | `extends User` | Industrial Training Coordinator account. |
| `<<entity>>` | `Company` | `Company.java` | Role 2 | — | Company record (`companyId`, `name`, `address`/`industry`). |
| `<<entity>>` | `Opportunity` | `Opportunity.java` | Role 2 | — | Internship position (`opportunityId`, `companyId`, `position`, `capacity`). |
| `<<entity>>` | `Placement` | `Placement.java` | Role 2 | — | Approved placement linking student, opportunity, academic supervisor, company supervisor, weekly reports, and final evaluation. |
| `<<boundary>>` | `AcademicSupervisorUI` | `AcademicSupervisorUI.java` | Role 3 | — | Academic supervisor dashboard: view approved students/reports, review/give feedback, assign company supervisor. |
| `<<control>>` | `ReportController` | `ReportController.java` | Role 3 | — | Handles weekly report retrieval, review status updates, feedback, and recording company supervisors. |
| `<<entity>>` | `AcademicSupervisor` | `AcademicSupervisor.java` | Role 3 | `extends User` | Academic supervisor profile (`staffId`, `department`). |
| `<<entity>>` | `WeeklyReport` | `WeeklyReport.java` | Role 3 | — | Weekly progress report (`reportId`, `placementId`, `weekNumber`, `activitySummary`, `status`, `feedback`). |
| `<<boundary>>` | `CompanySupervisorUI` | `CompanySupervisorUI.java` | Role 4 | — | Company supervisor dashboard: view assigned interns, submit & view final evaluation. |
| `<<control>>` | `EvaluationController` | `EvaluationController.java` | Role 4 | — | Loads assigned placements, validates scores/authorization, blocks duplicates, saves evaluation. |
| `<<entity>>` | `CompanySupervisor` | `CompanySupervisor.java` | Role 4 | `extends User` | Industry supervisor linked to a `companyId`. |
| `<<entity>>` | `FinalEvaluation` | `FinalEvaluation.java` | Role 4 | — | One-time evaluation per placement (3 scores 1–5 + comment + timestamp). |
| `<<entity>>` | `DataStore` | `DataStore.java` | Shared | Shared Data | Holds in-memory lists/CSV persistence for all entities and lookup helpers. |

*(Optional supporting enums/classes such as `ReportStatus`, `ApplicationStatus`, or the Design Pattern interface/concrete classes must be added to the Master Class Diagram so UML stays 100% synced with the final codebase.)*

---

## 3. Mandatory Functional Requirements & Strict Business Rules

### 3.1 Role Selection (Shared Entry)
* Simple starting screen listing sample accounts for all 4 roles (Student, Coordinator, Academic Supervisor, Company Supervisor).
* No password or secure authentication required; selecting an account opens that role's dashboard and allows switching back to Role Selection.

### 3.2 Student Workflow (Role 1)
* Browse available placement opportunities (showing company, position, capacity, and remaining slots) and apply to one or more opportunities.
* View all own applications and their statuses (`Pending`, `Approved`, `Rejected`, `Cancelled`).
* Submit a weekly progress report (`weekNumber`, `activitySummary`) **ONLY** if the student holds an approved `Placement`.
* **Duplicate Week Rule:** Reject a duplicate `weekNumber` for the same placement **UNLESS** the existing report for that week has status `Revision Required` (in which case the student submits a revision, resetting status to `Pending`).

### 3.3 Industrial Training Coordinator Workflow (Role 2)
* Create and edit sample `Company` records (`companyId`, `name`, `address`/`industry`) and `Opportunity` records (`opportunityId`, `companyId`, `position`, `capacity`).
* Approve or reject student applications:
  * **Pending-Only Rule:** Only `Pending` applications can be approved or rejected.
  * **Capacity Validation Rule:** Reject approval when the opportunity has reached capacity (`approvedCount >= opportunity.capacity`).
  * **One-Placement-Per-Student Rule:** Each student may hold **at most one** approved placement at a time. When one application is approved, create the `Placement` and **automatically set all of that student's other applications to `Cancelled`**.
* Assign one `AcademicSupervisor` to an approved `Placement`.
* View a **Summary Dashboard** displaying counts of:
  1. Total applications (and/or breakdown by status)
  2. Approved placements
  3. Reviewed weekly reports
  4. Submitted final company evaluations

### 3.4 Academic Supervisor Workflow (Role 3)
* View only students with approved placements assigned to this `AcademicSupervisor`, along with their submitted weekly reports.
* Review a weekly report:
  * Update status to `Reviewed` or `Revision Required` (cannot revert to `Pending`; only student resubmission resets to `Pending`).
  * Add a short feedback note (mandatory if `Revision Required`; optional if `Reviewed`).
* Record/assign the `CompanySupervisor` for each of their approved placements (based on what the student reports).
  * **Visibility Rule:** Recording the `CompanySupervisor` against the `Placement` links it so that placement immediately becomes visible in that `CompanySupervisor`'s sample account.

### 3.5 Company Supervisor Workflow (Role 4)
* View assigned interns and their approved placements at the company (only placements where this `CompanySupervisor` is assigned).
* Submit **one** final evaluation per intern:
  * Three criteria scored **1–5** (integers): **Work Performance**, **Professionalism**, and **Communication**, plus a short **comment** (and timestamp).
* View the submitted evaluation afterward.
* **Strict Evaluation Rules:** Allowed **ONLY** for an approved placement, **ONLY** by its assigned `CompanySupervisor`, and **ONLY ONCE** per placement (duplicate submissions must be blocked with a clear error message).

---

## 4. Recommended Design Pattern (Role 2 — `PlacementController`)
To satisfy the rubric cleanly without over-engineering, implement **Strategy Pattern** in `PlacementController`:
* **Interface:** `ApprovalPolicy` (or `PlacementValidationStrategy`) with method `validate(Application app, DataStore store)`.
* **Concrete Strategies:**
  * `CapacityValidationPolicy` — checks `approvedCount < opportunity.getCapacity()`.
  * `SinglePlacementPolicy` — checks the student does not already hold an approved placement.
* **Context:** `PlacementController` delegates approval checks to its configured policies before approving an application and cancelling the student's other applications.
* **Why it works:** Directly tied to `PlacementController` as locked in the Class Directory, demonstrates interface-based polymorphism and delegation, and maps cleanly into the Design Pattern table in `Readme.docx`.

---

## 5. Package Structure & Linux CLI Build Commands

### 5.1 Folder Layout
```text
OOAD_2630/
├── src/
│   └── itms/
│       ├── Main.java
│       ├── boundary/
│       │   ├── RoleSelectionUI.java
│       │   ├── StudentUI.java
│       │   ├── CoordinatorUI.java
│       │   ├── AcademicSupervisorUI.java
│       │   └── CompanySupervisorUI.java
│       ├── control/
│       │   ├── ApplicationController.java
│       │   ├── PlacementController.java
│       │   ├── ReportController.java
│       │   └── EvaluationController.java
│       └── entity/
│           ├── DataStore.java
│           ├── User.java
│           ├── Student.java
│           ├── Coordinator.java
│           ├── AcademicSupervisor.java
│           ├── CompanySupervisor.java
│           ├── Company.java
│           ├── Opportunity.java
│           ├── Application.java
│           ├── Placement.java
│           ├── WeeklyReport.java
│           └── FinalEvaluation.java
└── Readme.docx
```

### 5.2 Standard Linux CLI Compile & Run Commands
```bash
mkdir -p out
find src -name '*.java' > sources.txt
javac --release 21 -encoding UTF-8 -d out @sources.txt
java -cp out itms.Main
```

---

## 6. Sample Data Requirements (Pre-loaded on Startup)
Seed `DataStore` with realistic sample records so every workflow and edge case can be demonstrated immediately:
* **Users:** ≥ 3 Students, 1 Coordinator, ≥ 2 Academic Supervisors, ≥ 2 Company Supervisors.
* **Companies & Opportunities:** ≥ 2 Companies, ≥ 3 Opportunities — include **at least one opportunity with `capacity = 1`** so capacity rejection is easy to test.
* **Applications & Placements:**
  * At least 1 student with multiple `Pending` applications (to test approval + automatic cancellation of other applications).
  * At least 1 `Approved` placement assigned to an Academic Supervisor with sample weekly reports (`Pending`, `Reviewed`, `Revision Required`) and one placement without a Company Supervisor yet.
  * At least 1 `Approved` placement with a Company Supervisor already linked (to test final evaluation submission & duplicate rejection).

---

## 7. Mandatory Functional Tests (Must Pass & Be Documented)
1. **Successful Approval:** Approving a `Pending` application creates a `Placement` and automatically sets all other applications by that student to `Cancelled`.
2. **Capacity Rejection:** Attempting to approve an application when `approvedCount >= capacity` is blocked with an error message; application remains `Pending`.
3. **Report Reviewed:** Academic Supervisor reviews a student's weekly report, updates status (`Reviewed` or `Revision Required`), and saves feedback; duplicate week submission by student is blocked unless `Revision Required`.
4. **Evaluation Submitted:** Assigned Company Supervisor submits a valid final evaluation (three 1–5 scores + comment) for an approved placement and can view it.
5. **Duplicate Evaluation Rejected:** Attempting to submit a second final evaluation for the same placement is blocked with an error message.

---

## 8. Final Submission Checklist (`TutorialGroup_GroupID.zip`)
* Complete, Linux-compilable Java source code (`src/`).
* Sample data (pre-loaded in code or local CSV/TXT).
* UML Diagrams (PDF or PNG, 100% synced with final code):
  1. **Use Case Diagram** (4 actors, ≥1 `<<include>>` and `<<extend>>` with 1-sentence justifications, consistent `Select Role` handling).
  2. **Master Class Diagram** (all classes, attributes, methods, multiplicities, BCE stereotypes, Design Pattern annotation).
  3. **Sequence Diagram 1:** Apply for Placement + Approve/Reject (with full-capacity `alt` block).
  4. **Sequence Diagram 2:** Submit Final Evaluation (with duplicate-prevention `alt` block).
* **`Readme.docx`** (following official template: Team Details table, unlisted 10–15 min YouTube link, embedded UML diagrams, Work Breakdown table summing to 100%, Design Pattern mapping table, Linux CLI compile/run commands, Usage Documentation, and Results of Testing).
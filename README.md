# Trip Management System (TMS)

**NUCES Peshawar — SDA Assignment | Section CS-4A**  
Instructor: Engnr. Muhammad Haroon

---

## Team Members
- Syed Ammad Hussain Shah
- Muhammad Haseeb
- Uzair Shoaib

---

## Project Overview

A Java Swing desktop application implementing a university Trip Management System.
Covers the following core use cases from Assignment 1:

| # | Use Case | Dashboard |
|---|----------|-----------|
| UC01 | User Registration & Role-Based Access | LoginFrame / RegistrationFrame |
| UC02 | Trip Proposal Submission | TeacherDashboard |
| UC02 | Multi-level Approval (HOD → Admin) | HODDashboard / AdminDashboard |
| UC03 | Student Trip Registration with Eligibility & Seat Management | StudentDashboard |
| UC04 | Fee Payment & Receipt Generation | StudentDashboard |
| UC06 | Trip Cancellation & Refund Policy | AdminDashboard / StudentDashboard |

---

## Project Structure

```
TMS/
├── src/
│   ├── Main.java                 ← Entry point
│   ├── User.java                 ← Abstract base class (inheritance)
│   ├── Student.java              ← extends User
│   ├── Teacher.java              ← extends User
│   ├── HOD.java                  ← extends User
│   ├── Admin.java                ← extends User
│   ├── Trip.java                 ← Trip entity
│   ├── TripProposal.java         ← Proposal entity
│   ├── Registration.java         ← Student-Trip registration
│   ├── DataStore.java            ← Singleton in-memory data store
│   ├── LoginFrame.java           ← Login UI
│   ├── RegistrationFrame.java    ← New user registration UI
│   ├── TeacherDashboard.java     ← Submit proposals, view status
│   ├── HODDashboard.java         ← Review & approve HOD-level proposals
│   ├── AdminDashboard.java       ← Final approval, manage trips & users
│   └── StudentDashboard.java     ← Browse trips, register, manage bookings
└── README.md
```

---

## Requirements

- Java 17 or higher (Java 21 recommended)
- No external libraries — uses only standard Java SE (Swing, AWT)

---

## Compile & Run

### Step 1 — Compile

```bash
cd TMS/src
javac *.java
```

### Step 2 — Run

```bash
java Main
```

---

## Demo Login Credentials

| Role    | Email                  | Password    |
|---------|------------------------|-------------|
| Admin   | admin@nu.edu.pk        | Admin@123   |
| HOD     | hod.cs@nu.edu.pk       | Hod@1234    |
| Teacher | teacher@nu.edu.pk      | Teacher@123 |
| Student | student@nu.edu.pk      | Student@123 |
| Student | ali@nu.edu.pk          | Ali@12345   |

---

## Typical Demo Workflow

1. **Login as Teacher** → Submit Trip Proposal → view it as PENDING_HOD
2. **Login as HOD** → Approve the proposal → status becomes PENDING_ADMIN
3. **Login as Admin** → Approve the proposal → Trip is created and listed
4. **Login as Student** → Browse trips → Register → Pay → Get QR confirmation
5. **Admin** can also Cancel trips or Mark them Completed

---

## Design Patterns Used (Part 2 Reference)

| Pattern | Where Used |
|---------|-----------|
| Singleton | `DataStore.getInstance()` — single shared data store |
| Template Method | `User` abstract class with concrete subclasses |
| Observer (manual) | Status changes propagate to dashboards via `refreshTable()` |
| Strategy | `calculateRefund()` — refund strategy based on days |

---

## OOP Design Mapping

- **Inheritance**: `Student`, `Teacher`, `HOD`, `Admin` all extend `User`
- **Association**: `Registration` links `Student` ↔ `Trip`
- **Aggregation**: `DataStore` holds collections of all entities
- **Encapsulation**: All fields private with getters/setters

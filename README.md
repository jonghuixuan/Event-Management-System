# 📅 Event Management System
**Academic Project | Diploma in Computer Science**

A full-stack Object-Oriented Java desktop application built using **Java Swing** for the user interface and pure **Java OOP** for the backend architecture. Features role-based access control (**Organizer**, **Speaker**, and **Attendee**), multi-session conference mapping, full CRUD data operations, and a 6-digit PIN attendance verification engine.

---

## 💻 Full-Stack Architecture & Features

### 🖥️ Front-End (Java Swing GUI)
* **Role-Based Views:** Custom GUI dashboards tailored for Organizers, Speakers, and Attendees.
* **Dynamic Layout Management:** Built responsive forms and navigation using `CardLayout`, `BorderLayout`, and `GridBagLayout`.
* **Interactive Controls:** Integrated event listeners (`ActionListener`, `DocumentListener`) for real-time form validation and smooth view transitions.

### ⚙️ Back-End & Business Logic
* **Full CRUD Operations:** Complete backend logic to Create, Read, Update, and Delete event listings, session schedules, and user records.
* **Conference & Session Mapping:** Relational logic that maps single events (Webinars) vs. complex parent-child structures (Conferences containing multiple `Session` objects).
* **PIN Generation & Verification:** 6-digit security PIN engine linked to specific event IDs for event-day check-ins.
* **Attendance Tracking System:** Real-time state updates verifying speaker and attendee presence upon valid PIN entry.

---

## 🏗️ Object-Oriented Software Design (OOP)

* **Inheritance & Polymorphism:** Base `User` class extended by `Organizer`, `Speaker`, and `Attendee` models, encapsulating role-specific methods and GUI panels.
* **Composition:** `Conference` objects manage aggregated `Session` instances with dynamic `Speaker` assignments.
* **Data Encapsulation:** Protected class attributes with getter/setter routines and input validation to secure user data and check-in PINs.
* **Data Persistence:** File I/O / storage handling to maintain user profiles, event schedules, and attendance logs across sessions.

---

## 🛠️ Technical Stack
* **Language:** Java (JDK 8+)
* **GUI Framework:** Java Swing (`javax.swing`), AWT (`java.awt`)
* **Core Concepts:** Full-Stack Architecture, OOP (Inheritance, Polymorphism, Composition), Event-Driven Programming, File I/O, Data Validation
* **IDE:** NetBeans / Eclipse / IntelliJ IDEA / VS Code

---

## 🚀 How to Run the Application

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/jonghuixuan/Event-Management-System.git](https://github.com/jonghuixuan/Event-Management-System.git)
   cd Event-Management-System

# Exam Scheduling System

A standalone Java Swing desktop application developed for the **SE 302 Software Engineering** course at İzmir University of Economics. The system automates the generation of conflict-free university exam schedules without requiring any external database setup.

## Key Features

* **CSV Data Import:** Easily import courses, students, classrooms, and attendance lists directly from CSV files.
* **Automated Conflict-Free Scheduling:** Generates optimized exam schedules while preventing student and classroom conflicts.
* **Responsive UI:** Uses background processing (`SwingWorker`) to keep the interface smooth and non-blocking during schedule generation.
* **Schedule Management:** Save generated schedules and reload them anytime via the **Load Schedule** tab.
* **Student Search:** Quickly look up individual student exam schedules, dates, times, and assigned classrooms.
* **Built-in User Manual:** Access complete usage instructions directly inside the app via `Help -> User Manual`.

## Installation

1. Go to the [**Releases**](../../releases) section of this repository.
2. Download `ExamScheduler_Setup.exe` from the latest release (`v1.0`).
3. Run the installer and follow the setup wizard instructions.
4. Launch **Exam Scheduling System** from the Desktop shortcut or Start Menu.

> **Note:** The installer packages all required components, so no external database or manual configuration is needed.

## Usage

1. **Import Data:** Load your CSV files (courses, students, classrooms, attendance) into the application.
2. **Generate Schedule:** Configure the exam period parameters and start the automated scheduling process.
3. **View & Search:** Browse the generated timetable, filter by student using the **Student Search** feature, or save the schedule for later use.
4. **Load Saved Schedules:** Use the **Load Schedule** tab to reopen previously saved exam schedules.

## Tech Stack

* **Language:** Java
* **GUI Framework:** Java Swing
* **Packaging & Distribution:** `jpackage` & Inno Setup

## Team

Developed by **SE 302 Team #7** (İzmir University of Economics):
* Mehmet Kerem Saman
* Mustafa Şen
* Mehmet İnci
* Umut Berk Şanlı
* Furkan Bayrak
* Abdullah Şamil Turan

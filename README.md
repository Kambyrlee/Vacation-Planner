# My Vacation Planner – Android Travel Management Application

**My Vacation Planner** is an Android application designed to help users organize vacations and associated excursions through a clean, intuitive interface. Built using Java, Room Database, and activity-based navigation, the app enables users to efficiently manage travel details, set reminders, and maintain data integrity through built-in validation rules.

This project demonstrates comprehensive Android development skills including local data persistence, multi-screen workflows, input validation, threading, RecyclerView usage, and Android notifications.

---

## Overview

My Vacation Planner provides a streamlined way to store and manage vacations and excursions. Users can create vacations, add excursions with detailed information, and receive notifications based on scheduled travel dates.

The application emphasizes correctness, usability, and maintainability through:

- Structured Room database schema  
- DAO and repository abstraction  
- ExecutorService-based threading  
- Material Design UI  
- Form validation and relational integrity  
- Android notification scheduling  

---

## Tech Specs

- **Java (Android)**
- **Android Studio**
- **Room Database (SQLite)**
- **DAO + Repository Pattern**
- **ExecutorService for background threading**
- **RecyclerView for list rendering**
- **Activity-based navigation**
- **Android Notification Manager / AlarmManager**
- **Material Design Components**

---

## Features

### Vacation Management
- Create, edit, and delete vacations  
- Store trip details including title, dates, and destination  
- RecyclerView-based vacation list  
- Validation to ensure meaningful entries  
- **Relational integrity rule:** vacations cannot be deleted while associated excursions exist  

### Excursion Management
- Add excursions linked to a specific vacation  
- Capture excursion titles, dates, details, and optional notes  
- Edit and remove excursions safely  
- Prevent inconsistent state through validation and dependency checks  

### Notification System
- Schedule notifications for vacations and excursions  
- Alerts remind users of upcoming travel dates  
- Uses AlarmManager and Notification Manager for reliable, timed reminders  
- Demonstrates asynchronous system scheduling and pending intents  

### Background Processing
- All database operations executed on background threads  
- Prevents UI freezes and keeps interactions responsive  
- Thread-safety using ExecutorService  

### User Interface
- Activity-based navigation for clarity and simplicity  
- Clean layouts following Material Design patterns  
- Organized screens for vacations, excursions, and creation/editing workflows  

### Data Integrity & Validation
- Required-field validation for vacations and excursions  
- Guards against illegal actions (e.g., deleting parent records when dependents exist)  
- Room-level constraints to maintain relational consistency  

---

## Future Enhancements

- Calendar view for visualizing vacations and excursions  
- Map integration for destinations  
- Export vacations as PDF itineraries  
- Cloud sync to allow multi-device access  
- Image attachments for excursions  
- Enhanced notification options (recurring reminders, snooze functionality)

---


## Author

**Kambyrlee Heath**  
*Software Engineer • Android Developer*  
Developed as part of a professional software engineering portfolio.

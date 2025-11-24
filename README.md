V-Academia: University Course Management System

1. Overview

V-Academia is a desktop-based Course Management application developed in Java. It is designed to assist university administrators in managing course listings and tracking course metrics. This project demonstrates core Object-Oriented Programming (OOP) principles and GUI development using Java Swing.

This project was built for the "Programming in Java" course evaluation.

2. Features

User Authentication: Secure login system for Administrators and Students.

Course Management (CRUD): Add, View, and Delete university courses.

Data Persistence: Uses File I/O (Serialization) to save data to disk (users.dat, courses.dat), ensuring data isn't lost when the app closes.

Visual Analytics: A custom-drawn graphical chart showing the distribution of courses by credit value.

Interactive GUI: Built using Java Swing (JFrame, JPanel, JTable) for a rich user experience.

3. Technologies & Concepts Used

Language: Java (JDK 8+)

GUI Library: Java Swing & AWT

Key Concepts:

OOP: Inheritance (User -> Student), Polymorphism, Encapsulation.

Collections: ArrayList, HashMap for data manipulation.

Streams API: Used for filtering login credentials and analytics.

Exception Handling: try-catch blocks for robust input validation.

File I/O: ObjectOutputStream for saving application state.

4. How to Run

Prerequisites: Ensure you have Java Development Kit (JDK) installed.

Compile:

javac CourseManagementSystem.java


Run:

java CourseManagementSystem


Login Credentials (Default):

Username: admin

Password: admin123

5. Testing Instructions

Test Login: Try entering invalid credentials to see the Error Dialog. Use admin/admin123 to enter.

Test Add Course: Navigate to the "Manage Courses" tab. Enter details (e.g., Code: CS101, Name: Java Basics, Credits: 4) and click Add.

Test Persistence: Close the application and restart it. The course you added should still be there.

Test Analytics: Go to the "Analytics" tab and click "Refresh Charts" to see the dynamic bar chart.
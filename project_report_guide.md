1. Introduction

V-Academia is a Java-based desktop application designed to streamline the management of university course catalogs. Leveraging the power of the Java Swing framework and Object-Oriented Programming, it provides a user-friendly interface for administrators to maintain accurate academic records.

2. Problem Statement

University administrators often struggle with manual methods of tracking course curriculums, such as spreadsheets or paper records. These methods are prone to data loss and lack immediate visual feedback on curriculum distribution (e.g., how many courses are 4-credit vs 2-credit).

There is a need for a centralized, desktop-based software solution built on robust object-oriented principles to manage these records securely and efficiently.

3. Functional Requirements

The system is built around three core functional modules:

Authentication Module: validates user credentials against stored records.

Course Management Module: Provides forms and tables to Create, Read, and Delete course data.

Reporting Module: Uses Java 2D Graphics to render a bar chart representing course credit distribution.

4. Non-Functional Requirements

Usability: The application uses standard Swing components (Buttons, Tables) familiar to Windows/Mac users.

Reliability: Implements Exception Handling (try-catch) to prevent crashes during invalid input.

Maintainability: Code is structured using OOP principles, with separate classes for Data (Course, User) and UI (CourseManagementSystem).

Security: User data is encapsulated, and basic validation is performed before granting access.

5. System Architecture

Description: The app follows a Monolithic Desktop Architecture.

Presentation Layer: Java Swing (JFrame, JPanel).

Logic Layer: Java Classes (DataManager class handling logic).

Data Layer: Serialized Files (users.dat, courses.dat).

6. Design Diagrams (You must draw these)

A. Use Case Diagram

Actor: Administrator

Use Cases: Login, Add Course, View Course List, Delete Course, View Analytics.

B. Class Diagram (Crucial for Java)

Class: CourseManagementSystem (extends JFrame)

Class: DataManager (Handles ArrayList<Course>)

Class: User (Abstract) -> Extends to Admin, Student

Class: Course (Attributes: code, name, credits)

Relationship: CourseManagementSystem uses DataManager. DataManager has-many Course.

C. Sequence Diagram (Add Course)

User clicks "Add Course".

GUI reads text fields.

GUI calls DataManager.addCourse().

DataManager adds to ArrayList.

DataManager calls saveCourses() to write to file.

GUI refreshes JTable.

7. Implementation Details

OOPs Implementation: The project uses an abstract class User to demonstrate inheritance.

Collections: An ArrayList is used to store courses in memory for fast access.

Streams: Java 8 Streams are used in the Analytics module to filter and count course credits.

8. Testing Approach

Input Validation Testing: Entered "ABC" in the Credits field (which requires an Integer) to verify that the NumberFormatException was caught and a popup error was shown.

Persistence Testing: Verified that courses.dat is created in the project folder after adding a course.

9. Challenges Faced

File I/O Issues: Initially, the app would crash if courses.dat didn't exist. I resolved this by adding a try-catch block in the loadData() method to handle FileNotFoundException.

Layout Management: Aligning the login form was difficult. I used GridBagLayout to center the components precisely.

10. Future Enhancements

Integrate a SQL Database (MySQL) instead of File I/O.

Add Student Enrollment features.

11. References

Oracle Java Documentation (docs.oracle.com)

"Java: The Complete Reference" by Herbert Schildt
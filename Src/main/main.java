package main;

import Model.*;
import Service.GradingSystem;
import Service.AuthenticationService;
import Service.AuthorizationService;
import enums.*;
import Exceptions.*;
import java.util.Scanner;
import java.util.List;

public class Main {

    static Scanner input = new Scanner(System.in);
    static GradingSystem system = new GradingSystem();

    static AuthenticationService authentication =
            new AuthenticationService(system);

    static AuthorizationService authorization =
            new AuthorizationService(system);

    static Person loggedInUser;

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("     STUDENT GRADING SYSTEM");
        System.out.println("======================================");

        boolean running = true;

        while (running) {
            try {
                loggedInUser = login();

                if (loggedInUser == null) {
                    System.out.println("Login cancelled. Goodbye!");
                    break;
                }

                System.out.println("\nWelcome, " + loggedInUser.getName()+ " (" + loggedInUser.getRole() + ")");

                if (loggedInUser instanceof Student) {
                    studentDashboard((Student) loggedInUser);
                } else if (loggedInUser instanceof Instructor) {
                    instructorDashboard((Instructor) loggedInUser);
                } else if (loggedInUser instanceof Administration) {
                    administratorDashboard();
                }

                System.out.println("\nYou have been logged out.");

                String answer = readText("Would you like to log in as another user? (Y/N): ");
                running = answer.equalsIgnoreCase("Y");

            } catch (AuthenticationException | UnauthorizedAccessException e) {
                System.out.println("Access error: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("The operation could not be completed: " + e.getMessage());
                System.out.println("The program is still running. Please try again.");
            }
        }

        System.out.println("Thank you for using the Student Grading System!");
        // Do not close the Scanner here if this class is reused in another menu.
    }

    private static Person login() {

        System.out.println("\n============== LOGIN ==============");
        System.out.println("1. Student");
        System.out.println("2. Instructor");
        System.out.println("3. Administrator");
        System.out.println("0. Exit");

        int choice = readInt("Choose your role: ");

        if (choice == 0) {
            return null;
        }

        UserRole role;

        switch (choice) {
            case 1:
                role = UserRole.STUDENT;
                break;
            case 2:
                role = UserRole.INSTRUCTOR;
                break;
            case 3:
                role = UserRole.ADMINSTRATION;
                break;
            default:
                System.out.println("Invalid role selection.");
                return null;
        }

        String name = readText("Enter your name: ");
        String id = readText("Enter your ID: ");

        Person user = authentication.authenticate(role, name, id);

        if (user == null) {
            throw new AuthenticationException(
                    "The selected role, name, and ID do not match a saved record.");
        }

        return user;
    }

    // studnet access


    private static void studentDashboard(Student student) {

        boolean back = false;

        while (!back) {
            System.out.println("\n========== STUDENT DASHBOARD ==========");
            System.out.println("1. View My Profile");
            System.out.println("2. View My Registered Courses");
            System.out.println("3. View My Course Grades");
            System.out.println("4. View My GPA");
            System.out.println("5. View My Transcript");
            System.out.println("6. Register for a Course");
            System.out.println("7. Withdraw from a Course");
            System.out.println("0. Log Out");

            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        System.out.println("ID: " + student.getId());
                        System.out.println("Name: " + student.getName());
                        System.out.println("Email: " + student.getEmail());
                        System.out.println("Phone: " + student.getPhone());
                        break;

                    case 2:
                        requirePermission(authorization.canViewOwnGrades(student));
                        List<Enrollment> enrollments =
                                system.getEnrollmentsByStudent(student.getId());

                        if (enrollments.isEmpty()) {
                            System.out.println("You are not registered in any courses.");
                        } else {
                            for (Enrollment e : enrollments) {
                                printEnrollment(e);
                            }
                        }
                        break;

                    case 3:
                        requirePermission(authorization.canViewOwnGrades(student));
                        for (Enrollment e : system.getEnrollmentsByStudent(student.getId())) {
                            double grade = system.getCourseGrade(
                                    student.getId(), e.getCourse().getCourseCode());

                            System.out.println(e.getCourse().getCourseCode() + " - "
                                    + e.getCourse().getTitle() + ": "
                                    + (grade < 0 ? "Grade not complete"
                                    : String.format("%.2f%%", grade)));
                        }
                        break;

                    case 4:
                        System.out.printf("Your GPA: %.2f / 4.00%n",
                                system.getGPA(student.getId()));
                        break;

                    case 5:
                        Transcript transcript =
                                system.getStudentTranscript(student.getId());

                        if (transcript == null) {
                            throw new StudentNotFoundException("Student record was not found.");
                        }

                        System.out.println(transcript);
                        break;

                    case 6:
                        requirePermission(authorization.canRegisterForCourse(student));
                        String courseToRegister = readText("Course code: ");
                        if (system.getCourseById(courseToRegister) == null) {
                            throw new CourseNotFoundException(
                                    "Course " + courseToRegister + " was not found.");
                        }
                        String enrollmentId = readText("New enrollment ID: ");
                        if (system.enrollStudent(student.getId(),
                                courseToRegister, enrollmentId)) {
                            System.out.println("You have been registered successfully.");
                        } else {
                            System.out.println(
                                    "Registration failed. Check the course and enrollment ID.");
                        }
                        break;

                    case 7:
                        requirePermission(authorization.canWithdrawFromCourse(student));
                        String courseToWithdraw = readText("Course code: ");
                        if (system.getCourseById(courseToWithdraw) == null) {
                            throw new CourseNotFoundException(
                                    "Course " + courseToWithdraw + " was not found.");
                        }
                        if (system.withdrawStudent(student.getId(), courseToWithdraw)) {
                            System.out.println("You have withdrawn from the course.");
                        } else {
                            System.out.println(
                                    "Withdrawal failed. You may not have an active enrollment.");
                        }
                        break;

                    case 0:
                        back = true;
                        break;

                    default:
                        System.out.println("Invalid option.");
                }
            } catch (StudentNotFoundException | UnauthorizedAccessException e) {
                System.out.println("Unable to complete request: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Operation failed safely: " + e.getMessage());
            }
        }
    }

    // INSTRUCTOR DASHBOARD

    private static void instructorDashboard(Instructor instructor) {

        boolean back = false;

        while (!back) {
            System.out.println("\n========= INSTRUCTOR DASHBOARD =========");
            System.out.println("1. View My Profile");
            System.out.println("2. View My Assigned Courses");
            System.out.println("3. View Students in My Course");
            System.out.println("4. Record a Mark");
            System.out.println("5. View Course Statistics");
            System.out.println("0. Log Out");

            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        System.out.println("ID: " + instructor.getId());
                        System.out.println("Name: " + instructor.getName());
                        System.out.println("Department: " + instructor.getDepartment());
                        System.out.println("Academic title: " + instructor.getAcademicTitle());
                        break;

                    case 2:
                        List<Courses> courses =
                                system.getCoursesByInstructor(instructor.getId());

                        if (courses.isEmpty()) {
                            System.out.println("No courses are assigned to you.");
                        } else {
                            for (Courses c : courses) {
                                System.out.println(c.getCourseCode() + " - " + c.getTitle());
                            }
                        }
                        break;

                    case 3: {
                        String courseCode = readText("Course code: ");
                        requireCoursePermission(instructor, courseCode);

                        List<Student> students = system.getStudentsInInstructorCourse(
                                instructor.getId(), courseCode);

                        if (students.isEmpty()) {
                            System.out.println("No students are registered in this course.");
                        } else {
                            for (Student s : students) {
                                System.out.println(s.getId() + " - " + s.getName());
                            }
                        }
                        break;
                    }

                    case 4:
                        recordInstructorMark(instructor);
                        break;

                    case 5: {
                        String courseCode = readText("Course code: ");
                        requireCoursePermission(instructor, courseCode);
                        CourseStatistics statistics = system.getCourseStatistics(courseCode);
                        System.out.println(statistics);
                        break;
                    }

                    case 0:
                        back = true;
                        break;

                    default:
                        System.out.println("Invalid option.");
                }
            } catch (UnauthorizedAccessException | CourseNotFoundException e) {
                System.out.println("Access denied: " + e.getMessage());
            } catch (InvalidMarkException e) {
                System.out.println("Invalid mark: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Operation failed safely: " + e.getMessage());
            }
        }
    }

    private static void recordInstructorMark(Instructor instructor) {

        String enrollmentId = readText("Enrollment ID: ");
        Enrollment enrollment = system.getEnrollmentById(enrollmentId);

        if (enrollment == null) {
            throw new CourseNotFoundException("Enrollment was not found.");
        }

        String courseCode = enrollment.getCourse().getCourseCode();
        requireCoursePermission(instructor, courseCode);

        AssessmentType type = chooseAssessmentType();
        double mark = readDouble("Enter mark (0-100): ");

        if (!Double.isFinite(mark) || mark < 0 || mark > 100) {
            throw new InvalidMarkException("Mark must be a finite number between 0 and 100.");
        }

        if (system.recordMark(enrollmentId, type, mark)) {
            System.out.println("Mark recorded successfully.");
        } else {
            throw new InvalidMarkException(
                    "The mark could not be recorded. It may already exist.");
        }
    }

    private static AssessmentType chooseAssessmentType() {
        System.out.println("1. Exam");
        System.out.println("2. Assignment");
        System.out.println("3. Project");

        int choice = readInt("Choose assessment: ");

        switch (choice) {
            case 1:
                return AssessmentType.EXAM;
            case 2:
                return AssessmentType.ASSIGNMENT;
            case 3:
                return AssessmentType.PROJECT;
            default:
                throw new InvalidMarkException("Invalid assessment selection.");
        }
    }

    // Admin


    private static void administratorDashboard() {
        requirePermission(authorization.canManageStudents(loggedInUser));

        boolean back = false;

        while (!back) {
            System.out.println("\n======== ADMINISTRATOR DASHBOARD ========");
            System.out.println("1. Student Management");
            System.out.println("2. Instructor Management");
            System.out.println("3. Course Management");
            System.out.println("4. Enrollment Management");
            System.out.println("5. Grading Management");
            System.out.println("6. Reports");
            System.out.println("0. Log Out");

            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        requirePermission(authorization.canManageStudents(loggedInUser));
                        studentMenu();
                        break;
                    case 2:
                        requirePermission(authorization.canManageInstructors(loggedInUser));
                        instructorMenu();
                        break;
                    case 3:
                        requirePermission(authorization.canManageCourses(loggedInUser));
                        courseMenu();
                        break;
                    case 4:
                        requirePermission(authorization.canManageEnrollments(loggedInUser));
                        enrollmentMenu();
                        break;
                    case 5:
                        gradingMenu();
                        break;
                    case 6:
                        reportsMenu();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("Operation failed safely: " + e.getMessage());
            }
        }
    }

    private static void requirePermission(boolean allowed) {
        if (!allowed) {
            throw new UnauthorizedAccessException(
                    "Your role does not have permission to perform this action.");
        }
    }

    private static void requireCoursePermission(Person user, String courseCode) {
        if (system.getCourseById(courseCode) == null) {
            throw new CourseNotFoundException("Course " + courseCode + " was not found.");
        }

        requirePermission(authorization.canRecordMarks(user, courseCode));
    }

    // Student access


    public static void studentMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== STUDENT MANAGEMENT ==========");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Edit Student");
            System.out.println("5. Delete Student");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    searchStudent();
                    break;

                case 4:
                    editStudent();
                    break;

                case 5:
                    deleteStudent();
                    break;

                case 0:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void addStudent() {

        System.out.println("\n--- Add Student ---");

        String id = readText("Student ID: ");
        String name = readText("Name: ");
        String email = readText("Email: ");
        String phone = readText("Phone: ");

        Student student = new Student(id, name, email, phone);

        if (system.addStudent(student)) {
            System.out.println("Student added successfully.");
        } else {
            System.out.println("Could not add student. Check the ID.");
        }
    }

    public static void viewStudents() {

        System.out.println("\n--- All Students ---");

        for (Student s : system.getAllStudents()) {

            System.out.println(
                s.getId() + " | " +
                s.getName() + " | " +
                s.getEmail() + " | " +
                s.getPhone()
            );
        }
    }

    public static void searchStudent() {

        String id = readText("Enter Student ID: ");

        Student s = system.getStudentById(id);

        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("ID: " + s.getId());
        System.out.println("Name: " + s.getName());
        System.out.println("Email: " + s.getEmail());
        System.out.println("Phone: " + s.getPhone());
    }

    public static void editStudent() {

        String id = readText("Enter Student ID to edit: ");

        Student old = system.getStudentById(id);

        if (old == null) {
            System.out.println("Student not found.");
            return;
        }

        String name = readText("New Name: ");
        String email = readText("New Email: ");
        String phone = readText("New Phone: ");

        Student updated = new Student(id, name, email, phone);

        if (system.editStudent(id, updated)) {
            System.out.println("Student updated successfully.");
        } else {
            System.out.println("Could not update student.");
        }
    }

    public static void deleteStudent() {

        String id = readText("Enter Student ID to delete: ");

        if (system.deleteStudent(id)) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println(
                "Could not delete student. Student may not exist or may have enrollments."
            );
        }
    }

    //  instructor access


    public static void instructorMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== INSTRUCTOR MANAGEMENT ==========");
            System.out.println("1. Add Instructor");
            System.out.println("2. View All Instructors");
            System.out.println("3. Search Instructor");
            System.out.println("4. Edit Instructor");
            System.out.println("5. Delete Instructor");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            switch (choice) {

                case 1:
                    addInstructor();
                    break;

                case 2:
                    viewInstructors();
                    break;

                case 3:
                    searchInstructor();
                    break;

                case 4:
                    editInstructor();
                    break;

                case 5:
                    deleteInstructor();
                    break;

                case 0:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void addInstructor() {

        String id = readText("Instructor ID: ");
        String name = readText("Name: ");
        String email = readText("Email: ");
        String phone = readText("Phone: ");

        AcademicTitle title = chooseAcademicTitle();

        String department = readText("Department: ");

        Instructor instructor = new Instructor(
            id, name, email, phone, title, department
        );

        if (system.addInstructor(instructor)) {
            System.out.println("Instructor added successfully.");
        } else {
            System.out.println("Could not add instructor.");
        }
    }

    public static void viewInstructors() {

        System.out.println("\n--- All Instructors ---");

        for (Instructor i : system.getAllInstructors()) {

            System.out.println(
                i.getId() + " | " +
                i.getName() + " | " +
                i.getAcademicTitle() + " | " +
                i.getDepartment()
            );
        }
    }

    public static void searchInstructor() {

        String id = readText("Enter Instructor ID: ");

        Instructor i = system.getInstructorById(id);

        if (i == null) {
            System.out.println("Instructor not found.");
            return;
        }

        System.out.println("ID: " + i.getId());
        System.out.println("Name: " + i.getName());
        System.out.println("Email: " + i.getEmail());
        System.out.println("Phone: " + i.getPhone());
        System.out.println("Title: " + i.getAcademicTitle());
        System.out.println("Department: " + i.getDepartment());

        System.out.println("Courses:");

        for (Courses c : system.getCoursesByInstructor(id)) {
            System.out.println(c.getCourseCode() + " - " + c.getTitle());
        }
    }

    public static void editInstructor() {

        String id = readText("Instructor ID to edit: ");

        Instructor old = system.getInstructorById(id);

        if (old == null) {
            System.out.println("Instructor not found.");
            return;
        }

        String name = readText("New Name: ");
        String email = readText("New Email: ");
        String phone = readText("New Phone: ");
        AcademicTitle title = chooseAcademicTitle();
        String department = readText("New Department: ");

        Instructor updated = new Instructor(
            id, name, email, phone, title, department
        );

        if (system.editInstructor(id, updated)) {
            System.out.println("Instructor updated successfully.");
        } else {
            System.out.println("Could not update instructor.");
        }
    }

    public static void deleteInstructor() {

        String id = readText("Instructor ID to delete: ");

        if (system.deleteInstructor(id)) {
            System.out.println("Instructor deleted successfully.");
        } else {
            System.out.println(
                "Could not delete instructor. Check whether courses are assigned."
            );
        }
    }

    // courses

    public static void courseMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== COURSE MANAGEMENT ==========");
            System.out.println("1. Add Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Search Course");
            System.out.println("4. Edit Course");
            System.out.println("5. Delete Course");
            System.out.println("6. Assign Instructor");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            switch (choice) {

                case 1:
                    addCourse();
                    break;

                case 2:
                    viewCourses();
                    break;

                case 3:
                    searchCourse();
                    break;

                case 4:
                    editCourse();
                    break;

                case 5:
                    deleteCourse();
                    break;

                case 6:
                    assignInstructor();
                    break;

                case 0:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void addCourse() {

        String code = readText("Course Code: ");
        String title = readText("Course Title: ");
        int credits = readInt("Credit Hours: ");
        String instructorId = readText("Instructor ID: ");

        Instructor instructor =
            system.getInstructorById(instructorId);

        if (instructor == null) {
            System.out.println("Instructor not found.");
            return;
        }

        Courses course = new Courses(code, title, instructor, credits);

        if (system.addCourse(course)) {
            System.out.println("Course added successfully.");
        } else {
            System.out.println("Could not add course.");
        }
    }

    public static void viewCourses() {

        System.out.println("\n--- All Courses ---");

        for (Courses c : system.getAllCourses()) {

            String instructorName = "Not assigned";

            if (c.getInstructor() != null) {
                instructorName = c.getInstructor().getName();
            }

            System.out.println(
                c.getCourseCode() + " | " +
                c.getTitle() + " | " +
                c.getCreditHours() + " credits | " +
                instructorName
            );
        }
    }

    public static void searchCourse() {

        String code = readText("Course Code: ");

        Courses c = system.getCourseById(code);

        if (c == null) {
            System.out.println("Course not found.");
            return;
        }

        System.out.println("Code: " + c.getCourseCode());
        System.out.println("Title: " + c.getTitle());
        System.out.println("Credits: " + c.getCreditHours());

        if (c.getInstructor() != null) {
            System.out.println("Instructor: " + c.getInstructor().getName());
        } else {
            System.out.println("Instructor: Not assigned");
        }
    }

    public static void editCourse() {

        String code = readText("Course Code to edit: ");

        Courses old = system.getCourseById(code);

        if (old == null) {
            System.out.println("Course not found.");
            return;
        }

        String title = readText("New Title: ");
        int credits = readInt("New Credit Hours: ");
        String instructorId = readText("Instructor ID: ");

        Instructor instructor =
            system.getInstructorById(instructorId);

        if (instructor == null) {
            System.out.println("Instructor not found.");
            return;
        }

        Courses updated = new Courses(
            code, title, instructor, credits
        );

        if (system.editCourse(code, updated)) {
            System.out.println("Course updated successfully.");
        } else {
            System.out.println("Could not update course.");
        }
    }

    public static void deleteCourse() {

        String code = readText("Course Code to delete: ");

        if (system.deleteCourse(code)) {
            System.out.println("Course deleted successfully.");
        } else {
            System.out.println(
                "Could not delete course. It may have active enrollments."
            );
        }
    }

    public static void assignInstructor() {

        String code = readText("Course Code: ");
        String instructorId = readText("Instructor ID: ");

        if (system.assignInstructor(code, instructorId)) {
            System.out.println("Instructor assigned successfully.");
        } else {
            System.out.println("Could not assign instructor.");
        }
    }


    // enrollment


    public static void enrollmentMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== ENROLLMENT MANAGEMENT ==========");
            System.out.println("1. Enroll Student");
            System.out.println("2. View All Enrollments");
            System.out.println("3. Search Enrollment");
            System.out.println("4. View Student Enrollments");
            System.out.println("5. View Course Enrollments");
            System.out.println("6. Withdraw Student");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            switch (choice) {

                case 1:
                    enrollStudent();
                    break;

                case 2:
                    viewEnrollments();
                    break;

                case 3:
                    searchEnrollment();
                    break;

                case 4:
                    viewStudentEnrollments();
                    break;

                case 5:
                    viewCourseEnrollments();
                    break;

                case 6:
                    withdrawStudent();
                    break;

                case 0:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void enrollStudent() {

        String studentId = readText("Student ID: ");
        String courseCode = readText("Course Code: ");
        String enrollmentId = readText("Enrollment ID: ");

        if (system.enrollStudent(studentId, courseCode, enrollmentId)) {
            System.out.println("Student enrolled successfully.");
        } else {
            System.out.println(
                "Enrollment failed. Check IDs, instructor assignment, " +
                "and duplicate active enrollment."
            );
        }
    }

    public static void viewEnrollments() {

        System.out.println("\n--- All Enrollments ---");

        for (Enrollment e : system.getAllEnrollments()) {
            printEnrollment(e);
        }
    }

    public static void searchEnrollment() {

        String id = readText("Enrollment ID: ");

        Enrollment e = system.getEnrollmentById(id);

        if (e == null) {
            System.out.println("Enrollment not found.");
            return;
        }

        printEnrollment(e);
    }

    public static void viewStudentEnrollments() {

        String id = readText("Student ID: ");

        for (Enrollment e : system.getEnrollmentsByStudent(id)) {
            printEnrollment(e);
        }
    }

    public static void viewCourseEnrollments() {

        String code = readText("Course Code: ");

        for (Enrollment e : system.getEnrollmentsByCourse(code)) {
            printEnrollment(e);
        }
    }

    public static void withdrawStudent() {

        String studentId = readText("Student ID: ");
        String courseCode = readText("Course Code: ");

        if (system.withdrawStudent(studentId, courseCode)) {
            System.out.println("Student withdrawn successfully.");
        } else {
            System.out.println("Could not withdraw student.");
        }
    }

    public static void printEnrollment(Enrollment e) {

        System.out.println(
            "Enrollment: " + e.getEnrollmentId() +
            " | Student: " + e.getStudent().getName() +
            " (" + e.getStudent().getId() + ")" +
            " | Course: " + e.getCourse().getTitle() +
            " (" + e.getCourse().getCourseCode() + ")" +
            " | Status: " + e.getStatus()
        );
    }


    //  grading service
  

    public static void gradingMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== GRADING MANAGEMENT ==========");
            System.out.println("1. Record Mark");
            System.out.println("2. View Course Grade");
            System.out.println("3. View Student GPA");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            switch (choice) {

                case 1:
                    recordMark();
                    break;

                case 2:
                    viewCourseGrade();
                    break;

                case 3:
                    viewGPA();
                    break;

                case 0:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void recordMark() {

        String enrollmentId = readText("Enrollment ID: ");

        Enrollment enrollment =
            system.getEnrollmentById(enrollmentId);

        if (enrollment == null) {
            System.out.println("Enrollment not found.");
            return;
        }

        AssessmentType type = chooseAssessmentType();

        double mark = readDouble("Enter mark (0-100): ");

        if (!Double.isFinite(mark) || mark < 0 || mark > 100) {
            throw new InvalidMarkException("Mark must be a finite number between 0 and 100.");
        }

        if (system.recordMark(enrollmentId, type, mark)) {
            System.out.println("Mark recorded successfully.");
        } else {
            System.out.println(
                "Could not record mark. It may already exist or the enrollment is invalid."
            );
        }
    }

    public static void viewCourseGrade() {

        String studentId = readText("Student ID: ");
        String courseCode = readText("Course Code: ");

        double grade = system.getCourseGrade(studentId, courseCode);

        if (grade == -1) {
            System.out.println("No complete active grade found.");
            return;
        }

        System.out.printf("Final Grade: %.2f%%%n", grade);
        System.out.printf(
            "Grade Points: %.2f / 4.00%n",
            system.gradePoints(grade)
        );
    }

    public static void viewGPA() {

        String studentId = readText("Student ID: ");

        if (system.getStudentById(studentId) == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.printf(
            "Student GPA: %.2f / 4.00%n",
            system.getGPA(studentId)
        );
    }


    // reports


    public static void reportsMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n=============== REPORTS ===============");
            System.out.println("1. Student GPA");
            System.out.println("2. Top Students in a Course");
            System.out.println("3. Students at Risk");
            System.out.println("4. Student Transcript");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            switch (choice) {

                case 1:
                    viewGPA();
                    break;

                case 2:
                    topStudents();
                    break;

                case 3:
                    studentsAtRisk();
                    break;

                case 4:
                    studentTranscript();
                    break;

                case 0:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static void topStudents() {

        String code = readText("Course Code: ");
        int number = readInt("Number of students: ");

        for (Student s : system.getTopStudents(code, number)) {

            System.out.println(
                s.getId() + " - " + s.getName()
            );
        }
    }

    public static void studentsAtRisk() {

        System.out.println("\n--- Students At Risk ---");

        for (Student s : system.getStudentsAtRisk()) {

            System.out.println(
                s.getId() + " - " + s.getName() 
            );
        }
    }
    // logicail error
    public static void studentTranscript() {

        String id = readText("Student ID: ");

        Transcript transcript = system.getStudentTranscript(id);

        if (transcript == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println(transcript);
    }


    // Input Excenption headler

    public static String readText(String message) {

        System.out.print(message);
        return input.nextLine().trim();
    }

    public static int readInt(String message) {

        while (true) {

            try {
                System.out.print(message);
                return Integer.parseInt(input.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public static double readDouble(String message) {

        while (true) {

            try {
                System.out.print(message);
                return Double.parseDouble(input.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static AcademicTitle chooseAcademicTitle() {

        AcademicTitle[] titles = AcademicTitle.values();

        System.out.println("\nAvailable Academic Titles:");

        for (int i = 0; i < titles.length; i++) {
            System.out.println((i + 1) + ". " + titles[i]);
        }

        while (true) {

            int choice = readInt("Choose title: ");

            if (choice >= 1 && choice <= titles.length) {
                return titles[choice - 1];
            }

            System.out.println("Invalid title option.");
        }
    }
}

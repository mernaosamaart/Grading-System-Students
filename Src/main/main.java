package main;

import Model.Instructor;
import Model.Student;
import Model.Administration;
import Service.GradingSystem;
import enums.AcademicTitle;
import enums.Assessment;
import enums.EnrollmentStatus;
import Data.*;
import java.util.*;
import java.util.List;
import java.util.Scanner;
import Repository.InstructorRepository;
import Repository.StudentRepository;

public class main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final GradingSystem gradingSystem = new GradingSystem();

    public static void main (String[] args) {

        int choice;

        do {
            System.out.println("\n===== STUDENT GRADING SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. Search Student");
            System.out.println("3. Edit Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Display All Students");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addStudent();
                    break;

                case 2:
                    searchStudent();
                    break;

                case 3:
                    editStudent();
                    break;

                case 4:
                    deleteStudent();
                    break;

                case 5:
                    displayAllStudents();
                    break;

                case 0:
                    System.out.println("Exiting Student Grading System...");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 0);

        scanner.close();
    }

    private static void addStudent() {
        System.out.println("\n--- Add Student ---");

        System.out.print("Enter ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();

        Student student = new Student(id, name, email, phone);

        gradingSystem.addStudent(student);

        System.out.println("Student added successfully.");
    }

    private static void getStudentById() {
        System.out.println("\n--- Search Student ---");

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        Student student = gradingSystem.getStudentById(id);

        if (student != null) {
            displayStudent(student);
        } else {
            System.out.println("Student not found.");
        }
    }

        System.out.println("\n--- Edit Student ---");

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        Student existingStudent = gradingSystem.getStudentById(id);

        if (existingStudent == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Enter New Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter New Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter New Phone: ");
        String phone = scanner.nextLine();

        Student updatedStudent =
                new Student(id, name, email, phone);

        if (gradingSystem.editStudent(id, updatedStudent)) {
            System.out.println("Student updated successfully.");
        } else {
            System.out.println("Could not update student.");
        }
    }

    private static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        if (gradingSystem.deleteStudent(id)) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private static Void displayAllStudents() {
        System.out.println("\n--- All Students ---");

        List<Student> students = gradingSystem.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return null;
        }

        for (Student student : students) {
            displayStudent(student);
        }
    }

    private static void displayStudent(Student student) {
        System.out.println("------------------------------");
        System.out.println("ID: " + student.getId());
        System.out.println("Name: " + student.getName());
        System.out.println("Email: " + student.getEmail());
        System.out.println("Phone: " + student.getPhone());
    }

    private static int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    int choice;

        do {
            System.out.println("\n===== STUDENT GRADING SYSTEM =====");
            System.out.println("1. Student Management");
            System.out.println("2. Instructor Management");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    studentMenu();
                    break;

                case 2:
                    instructorMenu();
                    break;

                case 0:
                    System.out.println("Exiting system...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);

        scanner.close();
    }

    // ================= STUDENT MENU =================

    private static Void studentMenu() {

        int choice;

        do {
            System.out.println("\n===== STUDENT MANAGEMENT =====");
            System.out.println("1. Add Student");
            System.out.println("2. Search Student");
            System.out.println("3. Edit Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Display All Students");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    searchStudent();
                    break;
                case 3:
                    editStudent();
                    break;
                case 4:
                    deleteStudent();
                    break;
                case 5:
                    displayAllStudents();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    private static Void addStudent() {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();

        Student student = new Student(id, name, email, phone);

        gradingSystem.addStudent(student);

        System.out.println("Student added successfully.");
    }

    private static Void searchStudent() {

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        Student student = gradingSystem.getStudentById(id);

        if (student != null) {
            displayStudent(student);
        } else {
            System.out.println("Student not found.");
        }
        return null;
    }

    private static Void editStudent() {

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        Student existingStudent = gradingSystem.getStudentById(id);

        if (existingStudent == null) {
            System.out.println("Student not found.");
            return null;
        }

        System.out.print("Enter New Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter New Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter New Phone: ");
        String phone = scanner.nextLine();

        Student updatedStudent = new Student(id, name, email, phone);

        if (gradingSystem.editStudent(id, updatedStudent)) {
            System.out.println("Student updated successfully.");
        } else {
            System.out.println("Could not update student.");
        }
    }

    private static Void deleteStudent() {

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine();

        if (gradingSystem.deleteStudent(id)) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("Student not found.");
        }
        return null;
    }

    private static Void getAllStudents() {

        List<Student> students = gradingSystem.getAllStudents();

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return null;
        }

        for (Student student : students) {
            getAllStudents(student);
        }
    }

    private static Void getAllStudents(Student student) {

        System.out.println("------------------------------");
        System.out.println("ID: " + student.getId());
        System.out.println("Name: " + student.getName());
        System.out.println("Email: " + student.getEmail());
        System.out.println("Phone: " + student.getPhone());
    }

    // ================= INSTRUCTOR MENU =================

    private static Void instructorMenu() {

        int choice;

        do {
            System.out.println("\n===== INSTRUCTOR MANAGEMENT =====");
            System.out.println("1. Add Instructor");
            System.out.println("2. Search Instructor");
            System.out.println("3. Edit Instructor");
            System.out.println("4. Delete Instructor");
            System.out.println("5. Display All Instructors");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    addInstructor();
                    break;
                case 2:
                    searchInstructor();
                    break;
                case 3:
                    editInstructor();
                    break;
                case 4:
                    deleteInstructor();
                    break;
                case 5:
                    displayAllInstructors();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);
    }

    private static Void addInstructor() {

        System.out.print("Enter ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine();

        Instructor instructor =
                new Instructor(id, name, email, phone);

        gradingSystem.addInstructor(instructor);

        System.out.println("Instructor added successfully.");
    }

    private static Void searchInstructor() {

        System.out.print("Enter Instructor ID: ");
        String id = scanner.nextLine();

        Instructor instructor = gradingSystem.getInstructorById(id);

        if (instructor != null) {
            displayInstructor(instructor);
        } else {
            System.out.println("Instructor not found.");
        }
    }

    private static Void editInstructor() {

        System.out.print("Enter Instructor ID: ");
        String id = scanner.nextLine();

        Instructor existingInstructor =
                gradingSystem.getInstructorById(id);

        if (existingInstructor == null) {
            System.out.println("Instructor not found.");
            return;
        }

        System.out.print("Enter New Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter New Email: ");
        String email = scanner.nextLine();

        System.out.print("Enter New Phone: ");
        String phone = scanner.nextLine();

        Instructor updatedInstructor =
                new Instructor(id, name, email, phone);

        if (gradingSystem.editInstructor(id, updatedInstructor)) {
            System.out.println("Instructor updated successfully.");
        } else {
            System.out.println("Could not update instructor.");
        }
    }

    private static void deleteInstructor() {

        System.out.print("Enter Instructor ID: ");
        String id = scanner.nextLine();

        if (gradingSystem.deleteInstructor(id)) {
            System.out.println("Instructor deleted successfully.");
        } else {
            System.out.println("Instructor not found.");
        }
    }

    private static Void displayAllInstructors() {

        List<Instructor> instructors =
                gradingSystem.getAllInstructors();

        if (instructors.isEmpty()) {
            System.out.println("No instructors found.");
            return null;
        }

        for (Instructor instructor : instructors) {
            displayInstructor(instructor);
        }
        return null;
    }

    private static Void displayInstructor(Instructor instructor) {

        System.out.println("------------------------------");
        System.out.println("ID: " + instructor.getId());
        System.out.println("Name: " + instructor.getName());
        System.out.println("Email: " + instructor.getEmail());
        System.out.println("Phone: " + instructor.getPhone());
        return null;
    }

    // ================= INPUT =================

    private static int readInt() {

        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

// public boolean assignInstructor(String courseId, String instructorId) {

//     Course course = courseRepository.getCourseById(courseId);

//     Instructor instructor =
//             instructorRepository.getInstructorById(instructorId);

//     if (course == null || instructor == null) {
//         return false;
//     }

//     course.setInstructor(instructor);

//     return true;
// }


}





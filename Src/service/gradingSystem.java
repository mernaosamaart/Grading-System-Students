
package Service;
import Model.Instructor;
import Model.Student;
import Repository.StudentRepository;
import Repository.InstructorRepository;

import java.util.List;

public class GradingSystem {

    private StudentRepository studentRepository;
    private InstructorRepository instructorRepository;

    public GradingSystem() {
        studentRepository = new StudentRepository();
        instructorRepository = new InstructorRepository();
    }

    // Add a student
    public void addStudent(Student student) {
        studentRepository.addStudent(student);
    }

    // Get a student by ID
    public Student getStudentById(String id) {
        return studentRepository.getStudentById(id);
    }

    // Edit student information
    public boolean editStudent(String id, Student updatedStudent) {
        return studentRepository.editStudent(id, updatedStudent);
    }

    // Delete a student
    public boolean deleteStudent(String id) {
        return studentRepository.deleteStudent(id);
    }

    // Get all students
    public List<Student> getAllStudents() {
        return studentRepository.getAllStudents();

        }
            // ========== INSTRUCTOR MANAGEMENT ==========

    public void addInstructor(Instructor instructor) {
        instructorRepository.addInstructor(instructor);
    }

    public Instructor getInstructorById(String id) {
        return instructorRepository.getInstructorById(id);
    }

    public boolean editInstructor(String id, Instructor updatedInstructor) {
        return instructorRepository.editInstructor(id, updatedInstructor);
    }

    public boolean deleteInstructor(String id) {
        return instructorRepository.deleteInstructor(id);
    }

    public List<Instructor> getAllInstructors() {
        return instructorRepository.getAllInstructors();
    }

    

}


    



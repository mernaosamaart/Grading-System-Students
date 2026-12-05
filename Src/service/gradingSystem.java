
package Service;

import Model.Student;
import Repository.StudentRepository;

import java.util.List;

public class GradingSystem {

    private StudentRepository studentRepository;

    public GradingSystem() {
        studentRepository = new StudentRepository();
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
}

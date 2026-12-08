
package Service;
import Model.Courses;
import Model.Instructor;
import Model.Student;
import Repository.StudentRepository;
import Repository.InstructorRepository;
import Repository.CoursesRepository;

import java.util.ArrayList;
import java.util.List;

public class GradingSystem {

    private StudentRepository studentRepository;
    private InstructorRepository instructorRepository;
    private CoursesRepository coursesRepository;
    public GradingSystem() {
        studentRepository = new StudentRepository();
        instructorRepository = new InstructorRepository();
        coursesRepository = new CoursesRepository(instructorRepository);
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
    // Add Course
    public boolean addCourse(Courses course) {

    return coursesRepository.addCourse(course);
    }


    // Get Course
    public Courses getCourseById(String courseId) {

    return coursesRepository.getCourseById(courseId);
    }


    // Edit Course
    public boolean editCourse(String courseId, Courses updatedCourse) {

    return coursesRepository.editCourse(courseId, updatedCourse);
    }


    // Delete Course
    public boolean deleteCourse(String courseId) {

    return coursesRepository.deleteCourse(courseId);
    }


    // Get All Courses
    public ArrayList<Courses> getAllCourses() {

    return coursesRepository.getAllCourses();
    }


    // Assign Instructor to Course
    public boolean assignInstructor(String courseId, String instructorId) {

    Courses course = coursesRepository.getCourseById(courseId);

    Instructor instructor =
            instructorRepository.getInstructorById(instructorId);

    if (course == null || instructor == null) {
        return false;
    }

    course.setInstructor(instructor);

    return true;
}
    

}


    



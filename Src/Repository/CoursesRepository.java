package Repository;

import Model.Courses;

import java.util.HashMap;
import java.util.ArrayList;

public class CoursesRepository {

    private HashMap<String, Courses> courses;

    
    public CoursesRepository() {
        courses = new HashMap<>();
    }

    // Add course
    public boolean addCourse(Courses course) {

        if (courses.containsKey(course.getCourseId())) {
            return false;
        }

        courses.put(course.getCourseId(), course);

        return true;
    }

    // Get course by ID
    public Courses getCourseById(String courseId) {

        return courses.get(courseId);
    }

    // Edit course
    public boolean editCourse(String courseId, Courses updatedCourse) {

        if (!courses.containsKey(courseId)) {
            return false;
        }

        if (!courseId.equals(updatedCourse.getCourseId())) {
            return false;
        }

        courses.put(courseId, updatedCourse);

        return true;
    }

    // Delete course
    public boolean deleteCourse(String courseId) {

        if (!courses.containsKey(courseId)) {
            return false;
        }

        courses.remove(courseId);

        return true;
    }

    // Get all courses
    public ArrayList<Courses> getAllCourses() {

        return new ArrayList<>(courses.values());
    }
}
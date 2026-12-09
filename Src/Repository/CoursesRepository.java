package Repository;
import Model.Courses;
import Model.Instructor;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CoursesRepository {

    private final Map<String, Courses> courses = new LinkedHashMap<>();

    private final InstructorRepository instructors;

    private static final String FILE = "Data/courses.csv";

    // Constructor
    public CoursesRepository(InstructorRepository instructors) {
        this.instructors = instructors;
        loadFromCSV();
    }

    // Add course
    public boolean addCourse(Courses course) {

        if (course == null ||
            courses.containsKey(course.getCourseCode())) {
            return false;
        }

        courses.put(course.getCourseCode(), course);

        // Add course to instructor's courses
        if (course.getInstructor() != null) {
            course.getInstructor().addCourse(course);
        }

        saveToCSV();

        return true;
    }

    // Get course by ID
    public Courses getCourseById(String code) {
        return courses.get(code);
    }

    // Edit course
    public boolean editCourse(String code, Courses updatedCourse) {

        if (updatedCourse == null ||
            !courses.containsKey(code) ||
            !code.equals(updatedCourse.getCourseCode())) {
            return false;
        }

        Courses oldCourse = courses.put(code, updatedCourse);

        // Update instructor course relationships
        if (oldCourse.getInstructor() != null) {
            oldCourse.getInstructor().removeCourse(oldCourse);
        }

        if (updatedCourse.getInstructor() != null) {
            updatedCourse.getInstructor().addCourse(updatedCourse);
        }

        saveToCSV();

        return true;
    }

    // Delete course
    public boolean deleteCourse(String code) {

        Courses course = courses.remove(code);

        if (course == null) {
            return false;
        }

        // Remove course from instructor
        if (course.getInstructor() != null) {
            course.getInstructor().removeCourse(course);
        }

        saveToCSV();

        return true;
    }

    // Get all courses
    public ArrayList<Courses> getAllCourses() {
        return new ArrayList<>(courses.values());
    }

    // Save courses to CSV
    private void saveToCSV() {

        try {
            Path path = Path.of(FILE);
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {

                writer.write("courseCode,title,instructorId,creditHours");
                writer.newLine();

                for (Courses course : courses.values()) {

                    String instructorId =
                        course.getInstructor() == null
                        ? ""
                        : course.getInstructor().getId();

                    writer.write(String.join(",",
                        CsvUtil.field(course.getCourseCode()),
                        CsvUtil.field(course.getTitle()),
                        CsvUtil.field(instructorId),
                        String.valueOf(course.getCreditHours())
                    ));

                    writer.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Could not save courses: " + e.getMessage());
        }
    }

    // Load courses from CSV
    private void loadFromCSV() {

        Path path = Path.of(FILE).toAbsolutePath().normalize();

        System.out.println("Courses CSV path: " + path);

        if (!Files.exists(path)) {
            System.out.println("ERROR: courses.csv was not found!");
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {

            String line;
            int count = 0;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = CsvUtil.parse(line);

                // Skip CSV header
                if (data.length > 0 &&
                    data[0].trim().replace("\uFEFF", "").equalsIgnoreCase("courseCode")) {
                    continue;
                }

                if (data.length == 4) {

                    // Find instructor
                    Instructor instructor = data[2].isBlank()
                        ? null
                        : instructors.getInstructorById(data[2]);

                    // Read credit hours
                    try {

                        int credits = Integer.parseInt(data[3].trim());

                        Courses course = new Courses(
                            data[0],
                            data[1],
                            instructor,
                            credits
                        );

                        courses.put(course.getCourseCode(), course);

                        // Restore instructor-course relationship
                        if (instructor != null) {
                            instructor.addCourse(course);
                        }

                        count++;

                    } catch (NumberFormatException e) {
                        System.out.println(
                            "Invalid credit hours for course: " + data[0]
                        );
                    }

                } else {
                    System.out.println("Invalid course row: " + line);
                }
            }

            System.out.println("Courses successfully loaded: " + count);

        } catch (IOException e) {
            System.out.println("Could not load courses: " + e.getMessage());
        }
    }
}

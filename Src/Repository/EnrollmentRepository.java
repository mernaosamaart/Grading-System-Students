
package Repository;
import Model.*;
import enums.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class EnrollmentRepository {

    private final Map<String, Enrollment> enrollments = new LinkedHashMap<>();

    private final StudentRepository students;
    private final CoursesRepository courses;

    private static final String FILE = "Data/enrollments.csv";

    // Constructor
    public EnrollmentRepository(StudentRepository students, CoursesRepository courses) {
        this.students = students;
        this.courses = courses;
        loadFromCSV();
    }

    // Add enrollment
    public boolean addEnrollment(Enrollment enrollment) {

        if (enrollment == null ||
            enrollments.containsKey(enrollment.getEnrollmentId())) {
            return false;
        }

        // Prevent duplicate active enrollment
        for (Enrollment old : enrollments.values()) {

            if (old.getStudent().getId().equals(enrollment.getStudent().getId()) &&
                old.getCourse().getCourseCode().equals(enrollment.getCourse().getCourseCode()) &&
                old.getStatus() == EnrollmentStatus.ACTIVE) {

                return false;
            }
        }

        enrollments.put(enrollment.getEnrollmentId(), enrollment);

        enrollment.getStudent().addEnrollment(enrollment);

        saveToCSV();

        return true;
    }

    // Get enrollment by ID
    public Enrollment getEnrollmentById(String id) {
        return enrollments.get(id);
    }

    // Edit enrollment
    public boolean editEnrollment(String id, Enrollment updatedEnrollment) {

        if (updatedEnrollment == null ||
            !enrollments.containsKey(id) ||
            !id.equals(updatedEnrollment.getEnrollmentId())) {
            return false;
        }

        Enrollment oldEnrollment = enrollments.put(id, updatedEnrollment);

        // Update student enrollment lists
        oldEnrollment.getStudent().removeEnrollment(oldEnrollment);
        updatedEnrollment.getStudent().addEnrollment(updatedEnrollment);

        saveToCSV();

        return true;
    }

    // Delete enrollment
    public boolean deleteEnrollment(String id) {

        Enrollment enrollment = enrollments.remove(id);

        if (enrollment == null) {
            return false;
        }

        enrollment.getStudent().removeEnrollment(enrollment);

        saveToCSV();

        return true;
    }

    // Get all enrollments
    public List<Enrollment> getAllEnrollments() {
        return new ArrayList<>(enrollments.values());
    }

    // Get enrollments by student ID
    public List<Enrollment> getByStudent(String id) {

        List<Enrollment> result = new ArrayList<>();

        for (Enrollment enrollment : enrollments.values()) {

            if (enrollment.getStudent().getId().equals(id)) {
                result.add(enrollment);
            }
        }

        return result;
    }

    // Get enrollments by course code
    public List<Enrollment> getByCourse(String code) {

        List<Enrollment> result = new ArrayList<>();

        for (Enrollment enrollment : enrollments.values()) {

            if (enrollment.getCourse().getCourseCode().equals(code)) {
                result.add(enrollment);
            }
        }

        return result;
    }

    // Save enrollments to CSV
    private void saveToCSV() {

        try {
            Path path = Path.of(FILE);
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {

                writer.write(
                    "enrollmentId,studentId,courseCode,enrollmentDate,status,exam,assignment,project"
                );

                writer.newLine();

                for (Enrollment enrollment : enrollments.values()) {

                    writer.write(String.join(",",
                        CsvUtil.field(enrollment.getEnrollmentId()),
                        CsvUtil.field(enrollment.getStudent().getId()),
                        CsvUtil.field(enrollment.getCourse().getCourseCode()),
                        enrollment.getEnrollmentDate().toString(),
                        enrollment.getStatus().name(),
                        mark(enrollment, AssessmentType.EXAM),
                        mark(enrollment, AssessmentType.ASSIGNMENT),
                        mark(enrollment, AssessmentType.PROJECT)
                    ));

                    writer.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Could not save enrollments: " + e.getMessage());
        }
    }

    // Get assessment mark
    private String mark(Enrollment enrollment, AssessmentType type) {

        Double value = enrollment.getMark(type);

        return value == null ? "" : value.toString();
    }

    // Load enrollments from CSV
    private void loadFromCSV() {

        Path path = Path.of(FILE).toAbsolutePath().normalize();

        System.out.println("Enrollments CSV path: " + path);

        if (!Files.exists(path)) {
            System.out.println("ERROR: enrollments.csv was not found!");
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
                    data[0].trim().replace("\uFEFF", "").equalsIgnoreCase("enrollmentId")) {
                    continue;
                }

                if (data.length != 8) {
                    System.out.println("Invalid enrollment row: " + line);
                    continue;
                }

                // Find related student and course
                Student student = students.getStudentById(data[1]);
                Courses course = courses.getCourseById(data[2]);

                if (student == null || course == null) {
                    System.out.println(
                        "Skipped enrollment with missing student/course: " + data[0]
                    );
                    continue;
                }

                try {

                    Enrollment enrollment = new Enrollment(
                        data[0],
                        student,
                        course,
                        LocalDate.parse(data[3])
                    );

                    // Load assessment marks
                    if (!data[5].isBlank()) {
                        enrollment.addMark(
                            AssessmentType.EXAM,
                            Double.parseDouble(data[5])
                        );
                    }

                    if (!data[6].isBlank()) {
                        enrollment.addMark(
                            AssessmentType.ASSIGNMENT,
                            Double.parseDouble(data[6])
                        );
                    }

                    if (!data[7].isBlank()) {
                        enrollment.addMark(
                            AssessmentType.PROJECT,
                            Double.parseDouble(data[7])
                        );
                    }

                    // Restore enrollment status
                    enrollment.setStatusFromRepository(
                        EnrollmentStatus.valueOf(data[4].trim().toUpperCase())
                    );

                    enrollments.put(enrollment.getEnrollmentId(), enrollment);

                    // Restore student's registered courses
                     student.addEnrollment(enrollment);

                    count++;

                } catch (IllegalArgumentException e) {

                    System.out.println(
                        "Invalid enrollment data for ID "
                        + data[0] + ": " + e.getMessage()
                    );
                }
            }

            System.out.println("Enrollments successfully loaded: " + count);

        } catch (IOException e) {
            System.out.println("Could not load enrollments: " + e.getMessage());
        }
    }
}

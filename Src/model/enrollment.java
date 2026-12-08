package Model;
import enums.AssessmentType;
import enums.EnrollmentStatus;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
public class Enrollment {
    private String enrollmentId;
    private Student student;
    private Courses course;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private final Map<AssessmentType, Double> marks = new EnumMap<>(AssessmentType.class);

    public Enrollment(String enrollmentId, Student student, Courses course, LocalDate enrollmentDate) {
        this.enrollmentId = enrollmentId;
        this.student = student;
        this.course = course;
        this.enrollmentDate = enrollmentDate;
        this.status = EnrollmentStatus.ACTIVE;
    }

    public String getEnrollmentId() { return enrollmentId; }
    public Student getStudent() { return student; }
    public Courses getCourse() { return course; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public EnrollmentStatus getStatus() { return status; }

    public boolean isWithdrawn() {
        return status == EnrollmentStatus.WITHDRAWN;
    }

    public void withdraw() {
        status = EnrollmentStatus.WITHDRAWN;
    }

    public void addMark(AssessmentType assessmentType, double mark) {
        if (assessmentType == null) {
            throw new IllegalArgumentException("Assessment type cannot be null.");
        }
        if (mark < 0 || mark > 100) {
            throw new IllegalArgumentException("Mark must be between 0 and 100.");
        }
        marks.put(assessmentType, mark);
    }

    public Map<Assessment, Double> getMarks() {
        return Collections.unmodifiableMap(marks);
    }

    // The current project does not define assessment weights, so entered marks are averaged equally.
    public double calculateFinalGrade() {
        if (marks.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (double mark : marks.values()) {
            total += mark;
        }
        return total / marks.size();
    }
}


package Repository;

import Model.Student;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import Repository.*;


public class StudentRepository {

    private final Map<String, Student> students = new LinkedHashMap<>();

    private static final String FILE = "Data/students.csv";

    // Constructor
    public StudentRepository() {
        loadFromCSV();
    }

    // Add student
    public boolean addStudent(Student student) {

        if (student == null || students.containsKey(student.getId())) {
            return false;
        }

        students.put(student.getId(), student);
        saveToCSV();

        return true;
    }

    // Get student by ID
    public Student getStudentById(String id) {
        return students.get(id);
    }

    // Edit student
    public boolean editStudent(String id, Student updatedStudent) {

        if (updatedStudent == null ||
            !students.containsKey(id) ||
            !id.equals(updatedStudent.getId())) {

            return false;
        }

        students.put(id, updatedStudent);
        saveToCSV();

        return true;
    }

    // Delete student
    public boolean deleteStudent(String id) {

        if (students.remove(id) == null) {
            return false;
        }

        saveToCSV();

        return true;
    }

    // Get all students
    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    // Save students to CSV
    private void saveToCSV() {

        try {
            Path path = Path.of(FILE);
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {

                writer.write("id,name,email,phone");
                writer.newLine();

                for (Student student : students.values()) {

                    writer.write(
                        CsvUtil.field(student.getId()) + "," +
                        CsvUtil.field(student.getName()) + "," +
                        CsvUtil.field(student.getEmail()) + "," +
                        CsvUtil.field(student.getPhone())
                    );

                    writer.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Could not save students: " + e.getMessage());
        }
    }

    // Load students from CSV
    private void loadFromCSV() {

        Path path = Path.of(FILE).toAbsolutePath().normalize();

        System.out.println("Students CSV path: " + path);

        if (!Files.exists(path)) {
            System.out.println("ERROR: students.csv was not found!");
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
                    data[0].trim().replace("\uFEFF", "").equalsIgnoreCase("id")) {
                    continue;
                }

                // Read student data
                if (data.length == 4) {

                    Student student = new Student(
                        data[0],
                        data[1],
                        data[2],
                        data[3]
                    );

                    students.put(student.getId(), student);
                    count++;

                } else {
                    System.out.println("Invalid CSV row: " + line);
                }
            }

            System.out.println("Students successfully loaded: " + count);

        } catch (IOException e) {
            System.out.println("Could not load students: " + e.getMessage());
        }
    }
}

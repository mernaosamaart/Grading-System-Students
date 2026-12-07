
package Repository;

import Model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentRepository {

    private final Map<String, Student> students = new HashMap<>();

    private static final String FILE_PATH = "Data/students.csv";

    public StudentRepository() {
        loadFromCSV();
    }

    public void addStudent(Student student) {
        students.put(student.getId(), student);
        saveToCSV();
    }

    public Student getStudentById(String id) {
        return students.get(id);
    }

    public boolean editStudent(String id, Student updatedStudent) {
        if (!students.containsKey(id)) {
            return false;
        }

        students.put(id, updatedStudent);
        saveToCSV();
        return true;
    }

    public boolean deleteStudent(String id) {
        if (!students.containsKey(id)) {
            return false;
        }

        students.remove(id);
        saveToCSV();
        return true;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    private void saveToCSV() {
        try {
            Path path = Path.of(FILE_PATH);
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                for (Student student : students.values()) {
                    writer.write(
                        student.getId() + "," +
                        student.getName() + "," +
                        student.getEmail() + "," +
                        student.getPhone()
                    );
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Error saving students: " + e.getMessage());
        }
    }

    private void loadFromCSV() {
        Path path = Path.of(FILE_PATH);

        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length == 4) {
                    Student student = new Student(
                        data[0],
                        data[1],
                        data[2],
                        data[3]
                    );

                    students.put(student.getId(), student);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading students: " + e.getMessage());
        }
    }
}

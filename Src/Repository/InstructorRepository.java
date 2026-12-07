
package Repository;

import Model.Instructor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InstructorRepository {

    private final Map<String, Instructor> instructors = new HashMap<>();

    private static final String FILE_PATH = "data/instructors.csv";

    public InstructorRepository() {
        loadFromCSV();
    }

    public void addInstructor(Instructor instructor) {
        instructors.put(instructor.getId(), instructor);
        saveToCSV();
    }

    public Instructor getInstructorById(String id) {
        return instructors.get(id);
    }

    public boolean editInstructor(String id, Instructor updatedInstructor) {

        if (!instructors.containsKey(id)) {
            return false;
        }

        instructors.put(id, updatedInstructor);
        saveToCSV();

        return true;
    }

    public boolean deleteInstructor(String id) {

        if (!instructors.containsKey(id)) {
            return false;
        }

        instructors.remove(id);
        saveToCSV();

        return true;
    }

    public List<Instructor> getAllInstructors() {
        return new ArrayList<>(instructors.values());
    }

    private void saveToCSV() {

        try {
            Path path = Path.of(FILE_PATH);
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {

                for (Instructor instructor : instructors.values()) {

                    writer.write(
                        instructor.getId() + "," +
                        instructor.getName() + "," +
                        instructor.getEmail() + "," +
                        instructor.getPhone() + "," +
                        instructor.getAcademicTitle() + "," +
                        instructor.getDepartment()
                    );

                    writer.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Error saving instructors: " + e.getMessage());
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

                if (data.length == 6) {

                    Instructor instructor = new Instructor(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5]
                    );

                    instructors.put(instructor.getId(), instructor);
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading instructors: " + e.getMessage());
        }
    }
}

package Repository;
import Model.Instructor;
import enums.AcademicTitle;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class InstructorRepository {

    private final Map<String, Instructor> instructors = new LinkedHashMap<>();

    private static final String FILE = "Data/instructors.csv";

    // Constructor
    public InstructorRepository() {
        loadFromCSV();
    }

    // Add instructor
    public boolean addInstructor(Instructor instructor) {

        if (instructor == null ||
            instructors.containsKey(instructor.getId())) {
            return false;
        }

        instructors.put(instructor.getId(), instructor);
        saveToCSV();

        return true;
    }

    // Get instructor by ID
    public Instructor getInstructorById(String id) {
        return instructors.get(id);
    }

    // Edit instructor
    public boolean editInstructor(String id, Instructor updatedInstructor) {

        if (updatedInstructor == null ||
            !instructors.containsKey(id) ||
            !id.equals(updatedInstructor.getId())) {
            return false;
        }

        instructors.put(id, updatedInstructor);
        saveToCSV();

        return true;
    }

    // Delete instructor
    public boolean deleteInstructor(String id) {

        if (instructors.remove(id) == null) {
            return false;
        }

        saveToCSV();

        return true;
    }

    // Get all instructors
    public List<Instructor> getAllInstructors() {
        return new ArrayList<>(instructors.values());
    }

    // Save instructors to CSV
    private void saveToCSV() {

        try {
            Path path = Path.of(FILE);
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {

                writer.write("id,name,email,phone,academicTitle,department");
                writer.newLine();

                for (Instructor instructor : instructors.values()) {

                    writer.write(String.join(",",
                        CsvUtil.field(instructor.getId()),
                        CsvUtil.field(instructor.getName()),
                        CsvUtil.field(instructor.getEmail()),
                        CsvUtil.field(instructor.getPhone()),
                        CsvUtil.field(instructor.getAcademicTitle().name()),
                        CsvUtil.field(instructor.getDepartment())
                    ));

                    writer.newLine();
                }
            }

        } catch (IOException e) {
            System.out.println("Could not save instructors: " + e.getMessage());
        }
    }

    // Load instructors from CSV
    private void loadFromCSV() {

        Path path = Path.of(FILE).toAbsolutePath().normalize();

        System.out.println("Instructors CSV path: " + path);

        if (!Files.exists(path)) {
            System.out.println("ERROR: instructors.csv was not found!");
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

                // Read instructor data
                if (data.length == 6) {

                    String title = data[4].trim()
                         .trim()
                        .toUpperCase()
                        .replace(' ', '_');

                    try {
                        AcademicTitle academicTitle =
                            AcademicTitle.valueOf(title);

                        Instructor instructor = new Instructor(
                            data[0],
                            data[1],
                            data[2],
                            data[3],
                            academicTitle,
                            data[5]
                        );

                        instructors.put(instructor.getId(), instructor);
                        count++;

                    } catch (IllegalArgumentException e) {
                        System.out.println(
                            "Unknown academic title for instructor "
                            + data[0] + ": " + data[4]
                        );
                    }

                } else {
                    System.out.println("Invalid CSV row: " + line);
                }
            }

            System.out.println("Instructors successfully loaded: " + count);

        } catch (IOException e) {
            System.out.println("Could not load instructors: " + e.getMessage());
        }
    }
}

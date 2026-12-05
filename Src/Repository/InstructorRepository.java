package Repository;


import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class InstructorRepository {
    
    // Store instructors using their IDs as keys
    private Map<String, Instructor> instructors = new HashMap<>();

    // CSV file location
    private final String FILE_PATH = "data/instructors.csv";
    
}

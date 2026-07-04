package filehandling;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Utility class for basic file operations (CRUD on text files)
public class FileManager {

    private FileManager() {} // Prevent instantiation

    // Ensures file and its directories exist
    public static void fileExists(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not create file: " + filePath, e);
        }
    }

    // Appends a record to file
    public static void saveRecord(String filePath, String record) {
        fileExists(filePath);
        try {
            Files.writeString(Paths.get(filePath), record + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException("Save failed for file: " + filePath, e);
        }
    }

    // Reads all lines from file
    public static List<String> readAll(String filePath) {
        fileExists(filePath);
        try {
            return Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Read failed for file: " + filePath, e);
        }
    }

    // Finds a record by ID (line starts with id|)
    public static Optional<String> findById(String filePath, String id) {
        return readAll(filePath).stream()
                .filter(line -> line.startsWith(id + "|"))
                .findFirst();
    }

    // Updates a record in file
    public static boolean updateRecord(String filePath, String id, String newRecord) {
        List<String> lines = new ArrayList<>(readAll(filePath));
        boolean updated = false;

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(id + "|")) {
                lines.set(i, newRecord);
                updated = true;
                break;
            }
        }

        if (updated) {
            writeAll(filePath, lines);
        }
        return updated;
    }

    // Deletes a record from file
    public static boolean deleteRecord(String filePath, String id) {
        List<String> lines = new ArrayList<>(readAll(filePath));
        boolean removed = lines.removeIf(line -> line.startsWith(id + "|"));

        if (removed) {
            writeAll(filePath, lines);
        }
        return removed;
    }

    // Overwrites entire file content
    private static void writeAll(String filePath, List<String> lines) {
        try {
            Files.write(Paths.get(filePath), lines, StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.CREATE);
        } catch (IOException e) {
            throw new RuntimeException("Write failed for file: " + filePath, e);
        }
    }
}
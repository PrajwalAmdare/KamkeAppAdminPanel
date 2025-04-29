package com.KAMKEAPP.util;

import java.nio.file.*;
import java.io.File;

public class FileNameUtils {

    // Sanitize the file name and remove any special characters
    public static String sanitize(String filename) {
        filename = filename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");  // Allow only alphanumeric, dots, and hyphens
        return Paths.get(filename).getFileName().toString();  // Prevent path traversal
    }

    // Ensure the file name is unique by adding a counter if necessary
    public static String getUniqueFileName(String originalFilename, String uploadDirectory) {
        String sanitizedFilename = sanitize(originalFilename);
        String fileNameWithTimestamp = System.currentTimeMillis() + "_" + sanitizedFilename;
        Path filePath = Paths.get(uploadDirectory, fileNameWithTimestamp);

        // Check if file already exists, and append a counter if so
        int counter = 1;
        while (Files.exists(filePath)) {
            String newFileName = addCounterToFilename(fileNameWithTimestamp, counter++);
            filePath = Paths.get(uploadDirectory, newFileName);
        }

        return filePath.getFileName().toString();
    }

    // Add a counter to the filename if the file already exists
    private static String addCounterToFilename(String filename, int counter) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            return filename + "_" + counter;  // No extension
        }
        String name = filename.substring(0, dotIndex);
        String extension = filename.substring(dotIndex);
        return name + "_" + counter + extension;
    }
}

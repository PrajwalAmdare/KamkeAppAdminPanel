/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.util;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileNameUtils {
    public static String sanitize(String filename) {
        filename = filename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        return Paths.get(filename, new String[0]).getFileName().toString();
    }

    public static String getUniqueFileName(String originalFilename, String uploadDirectory) {
        String sanitizedFilename = FileNameUtils.sanitize(originalFilename);
        String fileNameWithTimestamp = System.currentTimeMillis() + "_" + sanitizedFilename;
        Path filePath = Paths.get(uploadDirectory, fileNameWithTimestamp);
        int counter = 1;
        while (Files.exists(filePath, new LinkOption[0])) {
            String newFileName = FileNameUtils.addCounterToFilename(fileNameWithTimestamp, counter++);
            filePath = Paths.get(uploadDirectory, newFileName);
        }
        return filePath.getFileName().toString();
    }

    private static String addCounterToFilename(String filename, int counter) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            return filename + "_" + counter;
        }
        String name = filename.substring(0, dotIndex);
        String extension = filename.substring(dotIndex);
        return name + "_" + counter + extension;
    }
}


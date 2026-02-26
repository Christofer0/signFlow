package com.brillian.signflow.util;

public class FileUtils {

    // Helper: convert 10MB → bytes
    public static long parseSizeToBytes(String size) {
        size = size.toUpperCase();

        if (size.endsWith("MB")) {
            return Long.parseLong(size.replace("MB", "").trim()) * 1024 * 1024;
        } else if (size.endsWith("KB")) {
            return Long.parseLong(size.replace("KB", "").trim()) * 1024;
        } else {
            return Long.parseLong(size);
        }
    }

    // Helper: get extension
    public static String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            throw new RuntimeException("Invalid file name");
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}

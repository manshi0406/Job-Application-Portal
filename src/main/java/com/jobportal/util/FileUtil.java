package com.jobportal.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class FileUtil {

    private static final String RESUME_DIR = "resumes";

    public static String saveResume(File sourceFile, String newFileName) throws IOException {
        File dir = new File(RESUME_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File destFile = new File(dir, newFileName);
        Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return destFile.getAbsolutePath();
    }
}

package org.nhatdang;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.File;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public class FileHandler {
    private static final Logger logger = LogManager.getLogger(GeminiService.class);

    public FileHandler() {

    }

    public void MoveFileByExtension(String fromDir, String toDir, String fileExtension) throws InterruptedException, IOException {
        File fromFileDir = new File(fromDir);
        File file = null;
        int attempts = 0;
        String ext = fileExtension.startsWith(".") ? fileExtension.toLowerCase() : "." + fileExtension.toLowerCase();

        File[] files = fromFileDir.listFiles();
        if (files != null && files.length > 0) {
            file = Arrays.stream(files)
                    .filter(f -> f.getName().toLowerCase().endsWith(ext))
                    .max(Comparator.comparingLong(File::lastModified))
                    .orElse(null);
        }

        if (file == null) {
            logger.error("Failed to find any file with extension '{}' in directory '{}'", ext, fromDir);
            throw new IOException("No file found with extension " + ext + " in " + fromDir);
        }

        Path targetFolder = Paths.get(toDir);
        Files.createDirectories(targetFolder);

        Path targetFile = targetFolder.resolve(file.getName());
        Files.move(file.toPath(), targetFile, StandardCopyOption.REPLACE_EXISTING);

        logger.info("Successfully moved file '{}' to '{}'", file.getName(), targetFile.toString());
    }

    public Path GetLastModifiedFile(String dir){
        Path dirPath = Paths.get(dir);
        try (Stream<Path> stream = Files.list(dirPath)){
            Optional<Path> latestFile = stream
                    .filter(Files::isRegularFile)
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified()));

            if (latestFile.isPresent()) {
                Path absolutePath = latestFile.get().toAbsolutePath();
                logger.info("Found latest file '{}'", absolutePath);
                return absolutePath;
            } else {
                logger.warn("The folder is empty or contains no files.");
                return null;
            }
        } catch (IOException e) {
            logger.error("Error reading directory: {}", e.getMessage());
            throw new RuntimeException("Failed to get last modified file in directory: " + dir, e);
        }
    }
}

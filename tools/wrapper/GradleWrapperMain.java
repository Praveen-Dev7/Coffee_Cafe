package org.gradle.wrapper;

import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Small bootstrapper for this sample project: downloads the official Gradle distribution if absent. */
public final class GradleWrapperMain {
    private GradleWrapperMain() {}

    public static void main(String[] args) throws Exception {
        Path projectDir = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        Path propertiesFile = projectDir.resolve("gradle/wrapper/gradle-wrapper.properties");
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(propertiesFile)) {
            properties.load(input);
        }

        String distributionUrl = properties.getProperty("distributionUrl")
                .replace("\\:", ":").replace("\\/", "/");
        String fileName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
        String distributionName = fileName.replace("-bin.zip", "").replace("-all.zip", "");
        String version = distributionName.replaceFirst("^gradle-", "");

        Path gradleHome = Paths.get(System.getProperty("user.home"), ".gradle", "wrapper", "dists",
                "coffeeapp-bootstrap", version, distributionName);
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        Path gradleExecutable = gradleHome.resolve("bin").resolve(windows ? "gradle.bat" : "gradle");

        if (!Files.exists(gradleExecutable)) {
            Files.createDirectories(gradleHome.getParent());
            Path archive = gradleHome.getParent().resolve(fileName);
            System.out.println("Gradle " + version + " is not cached. Downloading official distribution...");
            URLConnection connection = new URL(distributionUrl).openConnection();
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            try (InputStream input = connection.getInputStream()) {
                Files.copy(input, archive, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception error) {
                System.err.println("Could not download Gradle. Check your internet connection and try Sync again.");
                throw error;
            }
            Files.createDirectories(gradleHome.getParent());
            extractZipSafely(archive, gradleHome.getParent());
            Files.deleteIfExists(archive);
        }

        if (!windows) {
            gradleExecutable.toFile().setExecutable(true);
        }

        List<String> command = new ArrayList<>();
        if (windows) {
            command.add("cmd.exe");
            command.add("/c");
        }
        command.add(gradleExecutable.toString());
        for (String arg : args) command.add(arg);

        Process process = new ProcessBuilder(command).directory(projectDir.toFile()).inheritIO().start();
        System.exit(process.waitFor());
    }

    private static void extractZipSafely(Path archive, Path destination) throws Exception {
        try (ZipInputStream zip = new ZipInputStream(Files.newInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                Path target = destination.resolve(entry.getName()).normalize();
                if (!target.startsWith(destination.normalize())) {
                    throw new SecurityException("Blocked unsafe zip entry: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                } else {
                    Files.createDirectories(target.getParent());
                    Files.copy(zip, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                zip.closeEntry();
            }
        }
    }
}

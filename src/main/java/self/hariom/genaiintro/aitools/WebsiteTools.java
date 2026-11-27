package self.hariom.genaiintro.aitools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

@Component
public class WebsiteTools {

    private final Path workspace = Path.of("generated-sites")
            .toAbsolutePath()
            .normalize();

    public WebsiteTools() {
        try {
            Files.createDirectories(workspace);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create directory: " + workspace, e);
        }
    }

    @Tool(description = "Create a new directory inside workspace")
    public String createDirectory(
            @ToolParam(description = "Relative directory path. For Example: codebrew")
            String path
    ) {
        try {
            Path dir = safePath(path);
            Files.createDirectories(dir);

            return "Directory created: " + dir;
        } catch (SecurityException e) {
            return "Access denied: " + e.getMessage();
        } catch (IOException e) {
            return "Failed to create directory " + e.getMessage();
        }
    }

    @Tool(description = """
        Creates or overwrites a text file inside workspace.
        Use this to create HTML, CSS and JavaScript files.
    """)
    public String writeFile(
            @ToolParam(description = "Relative file path. For example: index.html")
            String path,
            @ToolParam(description = "Complete content that should be written in file")
            String content
    ) {
        try {
            Path file = safePath(path);
            Files.createDirectories(file.getParent());
            Files.writeString(file, content, StandardCharsets.UTF_8);

            return "File written: " + path;
        } catch (SecurityException e) {
            return "Access denied: " + e.getMessage();
        } catch (IOException e) {
            return "Failed to write file: " + e.getMessage();
        }
    }

    @Tool(description = """
        Reads the content from the existing file from the workspace
    """)
    public String readFile(
            @ToolParam(description = "Relative file path to read")
            String path
    ) {
        try {
            return Files.readString(safePath(path), StandardCharsets.UTF_8);
        } catch (SecurityException e) {
            return "Access denied: " + e.getMessage();
        } catch (IOException e) {
            return "Failed to read file: " + e.getMessage();
        }
    }

    @Tool(description = """
        List all files and directories inside a website project.
    """)
    public String listFiles(
            @ToolParam(description = "Relative directory path. For example: codebrew")
            String path
    ) {
        try {
            Path dir = safePath(path);

            if (!Files.exists(dir)) {
                return "Directory does not exist: " + path;
            }

            if (!Files.isDirectory(dir)) {
                return "Path is not a directory: " + path;
            }

            try (var files = Files.walk(dir)) {
                return files
                        .map(file -> workspace.relativize(file).toString())
                        .sorted()
                        .collect(Collectors.joining("\n"));
            }

        } catch (SecurityException e) {
            return "Access denied: " + e.getMessage();
        } catch (IOException e) {
            return "Failed to list files: " + e.getMessage();
        }
    }

    private Path safePath(String relativePath) {

        Path resolved = workspace.resolve(relativePath)
                .normalize();

        if (!resolved.startsWith(workspace)) {
            throw new SecurityException("Access outside workspace is forbidden");
        }

        return resolved;
    }
}

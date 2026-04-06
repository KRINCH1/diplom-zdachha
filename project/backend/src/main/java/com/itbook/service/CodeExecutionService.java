package com.itbook.service;

import com.itbook.dto.CodeExecutionRequest;
import com.itbook.dto.CodeExecutionResponse;
import com.itbook.dto.CodeLanguageDto;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class CodeExecutionService {

    private static final int OUTPUT_LIMIT = 12000;
    private static final Duration EXECUTION_TIMEOUT = Duration.ofSeconds(6);
    private static final Duration DETECTION_TIMEOUT = Duration.ofSeconds(2);

    public List<CodeLanguageDto> getLanguages() {
        return List.of(
                buildLanguageDto(LanguageSpec.java()),
                buildLanguageDto(LanguageSpec.python()),
                buildLanguageDto(LanguageSpec.javascript())
        );
    }

    public CodeExecutionResponse execute(CodeExecutionRequest request) {
        LanguageSpec language = LanguageSpec.fromId(request.language());
        if (!language.isAvailable()) {
            return new CodeExecutionResponse(
                    language.id,
                    language.displayName,
                    false,
                    "unavailable",
                    language.unavailableMessage(),
                    "",
                    "",
                    0
            );
        }

        Path workspace = null;
        Instant started = Instant.now();
        try {
            workspace = Files.createTempDirectory("itbook-playground-");
            return switch (language.id) {
                case "java" -> executeJava(language, request.code(), workspace, started);
                case "python", "javascript" -> executeScript(language, request.code(), workspace, started);
                default -> throw new IllegalArgumentException("Unsupported language: " + language.id);
            };
        } catch (IOException e) {
            return new CodeExecutionResponse(
                    language.id,
                    language.displayName,
                    true,
                    "error",
                    "Failed to prepare temporary workspace.",
                    "",
                    limitOutput(e.getMessage()),
                    elapsed(started)
            );
        } finally {
            deleteQuietly(workspace);
        }
    }

    private CodeLanguageDto buildLanguageDto(LanguageSpec language) {
        return new CodeLanguageDto(
                language.id,
                language.displayName,
                language.isAvailable(),
                language.isAvailable() ? "Ready to run" : language.unavailableMessage(),
                language.starterCode
        );
    }

    private CodeExecutionResponse executeJava(LanguageSpec language, String code, Path workspace, Instant started) throws IOException {
        Path sourceFile = workspace.resolve("Main.java");
        Files.writeString(sourceFile, code, StandardCharsets.UTF_8);

        ProcessResult compileResult = runCommand(List.of(language.command(), "Main.java"), workspace, EXECUTION_TIMEOUT);
        if (!compileResult.finished()) {
            return new CodeExecutionResponse(
                    language.id,
                    language.displayName,
                    true,
                    "timeout",
                    "Compilation exceeded the time limit.",
                    limitOutput(compileResult.stdout()),
                    limitOutput(compileResult.stderr()),
                    elapsed(started)
            );
        }

        if (compileResult.exitCode() != 0) {
            return new CodeExecutionResponse(
                    language.id,
                    language.displayName,
                    true,
                    "compile_error",
                    "Compilation failed. Check the error log.",
                    limitOutput(compileResult.stdout()),
                    limitOutput(compileResult.stderr()),
                    elapsed(started)
            );
        }

        ProcessResult runResult = runCommand(List.of("java", "Main"), workspace, EXECUTION_TIMEOUT);
        return toExecutionResponse(language, runResult, started);
    }

    private CodeExecutionResponse executeScript(LanguageSpec language, String code, Path workspace, Instant started) throws IOException {
        Path scriptFile = workspace.resolve(language.fileName);
        Files.writeString(scriptFile, code, StandardCharsets.UTF_8);
        ProcessResult runResult = runCommand(List.of(language.command(), language.fileName), workspace, EXECUTION_TIMEOUT);
        return toExecutionResponse(language, runResult, started);
    }

    private CodeExecutionResponse toExecutionResponse(LanguageSpec language, ProcessResult result, Instant started) {
        String status;
        String message;
        if (!result.finished()) {
            status = "timeout";
            message = "Execution exceeded the time limit.";
        } else if (result.exitCode() == 0) {
            status = "success";
            message = "Code executed successfully.";
        } else {
            status = "runtime_error";
            message = "Program finished with an error.";
        }

        return new CodeExecutionResponse(
                language.id,
                language.displayName,
                true,
                status,
                message,
                limitOutput(result.stdout()),
                limitOutput(result.stderr()),
                elapsed(started)
        );
    }

    private ProcessResult runCommand(List<String> command, Path workingDirectory, Duration timeout) throws IOException {
        Process process = new ProcessBuilder(command)
                .directory(workingDirectory.toFile())
                .start();

        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        ByteArrayOutputStream stderr = new ByteArrayOutputStream();

        Thread stdoutThread = streamToBuffer(process.getInputStream(), stdout);
        Thread stderrThread = streamToBuffer(process.getErrorStream(), stderr);

        boolean finished;
        try {
            finished = process.waitFor(timeout.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
            }
            stdoutThread.join(500);
            stderrThread.join(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            finished = false;
        }

        int exitCode = finished ? process.exitValue() : -1;
        return new ProcessResult(
                finished,
                exitCode,
                stdout.toString(StandardCharsets.UTF_8),
                stderr.toString(StandardCharsets.UTF_8)
        );
    }

    private Thread streamToBuffer(InputStream inputStream, ByteArrayOutputStream buffer) {
        Thread thread = new Thread(() -> {
            byte[] data = new byte[1024];
            int read;
            try (inputStream; buffer) {
                while ((read = inputStream.read(data)) != -1) {
                    buffer.write(data, 0, read);
                }
            } catch (IOException ignored) {
            }
        });
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private String limitOutput(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() <= OUTPUT_LIMIT) {
            return text;
        }
        return text.substring(0, OUTPUT_LIMIT) + System.lineSeparator() + "... output trimmed ...";
    }

    private long elapsed(Instant started) {
        return Duration.between(started, Instant.now()).toMillis();
    }

    private void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try (var stream = Files.walk(path)) {
            stream.sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }

    private record ProcessResult(boolean finished, int exitCode, String stdout, String stderr) {
    }

    private record LanguageSpec(
            String id,
            String displayName,
            String fileName,
            List<String> commands,
            String starterCode
    ) {
        static LanguageSpec fromId(String id) {
            String normalized = String.valueOf(id).trim().toLowerCase(Locale.ROOT);
            return switch (normalized) {
                case "java" -> java();
                case "python", "py" -> python();
                case "javascript", "js" -> javascript();
                default -> throw new IllegalArgumentException("Unsupported language: " + id);
            };
        }

        static LanguageSpec java() {
            return new LanguageSpec(
                    "java",
                    "Java",
                    "Main.java",
                    List.of("javac"),
                    """
                    public class Main {
                        public static void main(String[] args) {
                            System.out.println("Hello from IT BOOK Java Playground!");
                        }
                    }
                    """
            );
        }

        static LanguageSpec python() {
            return new LanguageSpec(
                    "python",
                    "Python",
                    "main.py",
                    List.of("python", "python3"),
                    """
                    def greet(name):
                        return f"Hello, {name}! Welcome to IT BOOK Playground."

                    print(greet("Python"))
                    """
            );
        }

        static LanguageSpec javascript() {
            return new LanguageSpec(
                    "javascript",
                    "JavaScript",
                    "main.js",
                    List.of("node"),
                    """
                    const topics = ["arrays", "functions", "async"];
                    console.log("IT BOOK JavaScript Playground");
                    console.log(`Today's focus: ${topics.join(", ")}`);
                    """
            );
        }

        boolean isAvailable() {
            return command() != null;
        }

        String command() {
            for (String candidate : commands) {
                if (commandExists(candidate)) {
                    return candidate;
                }
            }
            return null;
        }

        String unavailableMessage() {
            return displayName + " runtime is not available on this server yet.";
        }

        private static boolean commandExists(String command) {
            String finder = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win") ? "where" : "which";
            Process process = null;
            try {
                process = new ProcessBuilder(finder, command).start();
                boolean finished = process.waitFor(DETECTION_TIMEOUT.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
                if (!finished) {
                    process.destroyForcibly();
                    return false;
                }
                return process.exitValue() == 0;
            } catch (IOException | InterruptedException e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                return false;
            } finally {
                if (process != null && process.isAlive()) {
                    process.destroyForcibly();
                }
            }
        }
    }
}

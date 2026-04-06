package com.itbook;

import com.itbook.dto.CodeExecutionRequest;
import com.itbook.dto.CodeExecutionResponse;
import com.itbook.dto.CodeLanguageDto;
import com.itbook.service.CodeExecutionService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeExecutionServiceTest {

    private final CodeExecutionService codeExecutionService = new CodeExecutionService();

    @Test
    void shouldExposeLanguageAvailability() {
        List<CodeLanguageDto> languages = codeExecutionService.getLanguages();

        assertEquals(3, languages.size());
        assertTrue(languages.stream().anyMatch(language -> "java".equals(language.id()) && language.available()));
        assertTrue(languages.stream().anyMatch(language -> "python".equals(language.id())));
        assertTrue(languages.stream().anyMatch(language -> "javascript".equals(language.id())));
    }

    @Test
    void shouldExecuteJavaCode() {
        CodeExecutionResponse response = codeExecutionService.execute(new CodeExecutionRequest(
                "java",
                """
                public class Main {
                    public static void main(String[] args) {
                        System.out.println("Playground OK");
                    }
                }
                """
        ));

        assertEquals("success", response.status());
        assertTrue(response.available());
        assertTrue(response.stdout().contains("Playground OK"));
        assertEquals("", response.stderr());
    }

    @Test
    void shouldHandlePythonAvailabilityGracefully() {
        boolean pythonAvailable = codeExecutionService.getLanguages().stream()
                .filter(language -> "python".equals(language.id()))
                .findFirst()
                .map(CodeLanguageDto::available)
                .orElse(false);

        CodeExecutionResponse response = codeExecutionService.execute(new CodeExecutionRequest(
                "python",
                "print('hello')"
        ));

        assertEquals("python", response.language());
        assertNotNull(response.message());
        if (pythonAvailable) {
            assertTrue(response.available());
        } else {
            assertFalse(response.available());
            assertEquals("unavailable", response.status());
        }
    }
}

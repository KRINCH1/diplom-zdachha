package com.itbook.controller;

import com.itbook.dto.CodeExecutionRequest;
import com.itbook.dto.CodeExecutionResponse;
import com.itbook.dto.CodeLanguageDto;
import com.itbook.service.CodeExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/code-playground")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CodePlaygroundController {

    private final CodeExecutionService codeExecutionService;

    @GetMapping("/languages")
    public ResponseEntity<List<CodeLanguageDto>> getLanguages() {
        return ResponseEntity.ok(codeExecutionService.getLanguages());
    }

    @PostMapping("/execute")
    public ResponseEntity<CodeExecutionResponse> execute(@Valid @RequestBody CodeExecutionRequest request) {
        return ResponseEntity.ok(codeExecutionService.execute(request));
    }
}

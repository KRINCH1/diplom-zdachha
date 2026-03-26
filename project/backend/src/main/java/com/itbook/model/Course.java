package com.itbook.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название курса обязательно")
    @Column(nullable = false)
    private String title;

    @Size(max = 5000, message = "Описание слишком большое")
    @Column(length = 5000)
    private String description;

    @NotBlank(message = "Категория обязательна")
    @Column(nullable = false)
    private String category;

    private String imageUrl;

    @Column(length = 5000)
    private String program;

    private boolean active = true;
} 

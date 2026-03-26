package com.itbook.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Модель пользовательской статьи/материала по программированию.
 * Позволяет пользователям добавлять свою информацию на сайт.
 */
@Data
@Entity
@Table(name = "articles")
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Заголовок обязателен")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Содержимое обязательно")
    @Size(max = 10000, message = "Содержимое слишком большое")
    @Column(length = 10000, nullable = false)
    private String content;

    @NotBlank(message = "Категория обязательна")
    @Column(nullable = false)
    private String category;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    private boolean approved = false;
    private boolean active = true;
}

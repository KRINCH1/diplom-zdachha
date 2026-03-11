package com.itbook.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "course_pages")
public class CoursePage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "chapter_id")
    private CourseChapter chapter;

    @Column(nullable = false)
    private String title;

    @Column(name = "page_number", nullable = false)
    private Integer pageNumber;

    @Lob
    @Column(nullable = false, length = 100000)
    private String content;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}


package com.itbook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CoursePageDto {
    private Long id;
    private Long chapterId;
    private Integer pageNumber;
    private String title;
    private String content;
    private Long totalPages;
}


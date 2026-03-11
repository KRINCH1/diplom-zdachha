package com.itbook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CourseChapterDto {
    private Long id;
    private Long courseId;
    private Integer orderNumber;
    private String title;
    private Long pagesCount;
}


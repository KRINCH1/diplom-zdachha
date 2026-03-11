-- Миграция 3: Учебник внутри курса (главы и страницы)

CREATE TABLE IF NOT EXISTS course_chapters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    order_number INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_course_chapters_course FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE IF NOT EXISTS course_pages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chapter_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    page_number INT NOT NULL,
    content CLOB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_course_pages_chapter FOREIGN KEY (chapter_id) REFERENCES course_chapters(id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_course_chapters_course_order
    ON course_chapters(course_id, order_number);

CREATE UNIQUE INDEX IF NOT EXISTS uq_course_pages_chapter_page
    ON course_pages(chapter_id, page_number);


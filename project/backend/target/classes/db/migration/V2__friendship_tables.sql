-- Миграция 2: Таблицы для друзей и заявок в друзья

CREATE TABLE IF NOT EXISTS friend_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_friend_requests_sender FOREIGN KEY (sender_id) REFERENCES users(id),
    CONSTRAINT fk_friend_requests_receiver FOREIGN KEY (receiver_id) REFERENCES users(id),
    CONSTRAINT chk_friend_requests_status CHECK (status IN ('PENDING','ACCEPTED','REJECTED')),
    CONSTRAINT uq_friend_requests_pair UNIQUE (sender_id, receiver_id)
);

CREATE TABLE IF NOT EXISTS friends (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user1_id BIGINT NOT NULL,
    user2_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_friends_user1 FOREIGN KEY (user1_id) REFERENCES users(id),
    CONSTRAINT fk_friends_user2 FOREIGN KEY (user2_id) REFERENCES users(id),
    CONSTRAINT uq_friends_pair UNIQUE (user1_id, user2_id)
);


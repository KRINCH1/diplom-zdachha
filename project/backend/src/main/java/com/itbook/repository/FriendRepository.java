package com.itbook.repository;

import com.itbook.model.Friend;
import com.itbook.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRepository extends JpaRepository<Friend, Long> {

    List<Friend> findByUser1OrUser2(User user1, User user2);

    Optional<Friend> findByUser1AndUser2OrUser2AndUser1(User user1, User user2, User user3, User user4);
}


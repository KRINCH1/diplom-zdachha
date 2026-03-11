package com.itbook.repository;

import com.itbook.model.FriendRequest;
import com.itbook.model.FriendRequestStatus;
import com.itbook.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

    List<FriendRequest> findByReceiverAndStatus(User receiver, FriendRequestStatus status);

    List<FriendRequest> findBySenderAndStatus(User sender, FriendRequestStatus status);

    Optional<FriendRequest> findBySenderAndReceiver(User sender, User receiver);

    Optional<FriendRequest> findBySenderAndReceiverAndStatusIn(
            User sender,
            User receiver,
            Collection<FriendRequestStatus> statuses
    );

    long countByReceiverAndStatus(User receiver, FriendRequestStatus status);
}


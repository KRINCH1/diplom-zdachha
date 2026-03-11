package com.itbook.service;

import com.itbook.model.Friend;
import com.itbook.model.FriendRequest;
import com.itbook.model.FriendRequestStatus;
import com.itbook.model.User;
import com.itbook.repository.FriendRepository;
import com.itbook.repository.FriendRequestRepository;
import com.itbook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FriendService {

    @Autowired
    private FriendRequestRepository friendRequestRepository;

    @Autowired
    private FriendRepository friendRepository;

    @Autowired
    private UserRepository userRepository;

    public FriendRequest sendFriendRequest(Long senderId, Long receiverId) {
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException("Sender and receiver must be provided");
        }
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException("Нельзя отправить заявку самому себе");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Отправитель не найден"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Получатель не найден"));

        // Проверка на существующую дружбу
        Optional<Friend> existingFriend = friendRepository
                .findByUser1AndUser2OrUser2AndUser1(sender, receiver, sender, receiver);
        if (existingFriend.isPresent()) {
            throw new IllegalStateException("Пользователи уже в друзьях");
        }

        // Проверка на существующую активную заявку
        Optional<FriendRequest> existingRequest = friendRequestRepository
                .findBySenderAndReceiverAndStatusIn(
                        sender,
                        receiver,
                        EnumSet.of(FriendRequestStatus.PENDING)
                );
        if (existingRequest.isPresent()) {
            throw new IllegalStateException("Заявка уже отправлена");
        }

        FriendRequest request = new FriendRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setStatus(FriendRequestStatus.PENDING);
        return friendRequestRepository.save(request);
    }

    public List<FriendRequest> getIncomingRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        return friendRequestRepository.findByReceiverAndStatus(user, FriendRequestStatus.PENDING);
    }

    public List<FriendRequest> getOutgoingRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        return friendRequestRepository.findBySenderAndStatus(user, FriendRequestStatus.PENDING);
    }

    public long countIncomingRequests(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        return friendRequestRepository.countByReceiverAndStatus(user, FriendRequestStatus.PENDING);
    }

    public void cancelRequest(Long requestId, Long userId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        if (!request.getSender().getId().equals(userId)) {
            throw new IllegalStateException("Можно отменить только свою заявку");
        }
        friendRequestRepository.delete(request);
    }

    public Friend acceptRequest(Long requestId, Long userId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        if (!request.getReceiver().getId().equals(userId)) {
            throw new IllegalStateException("Принять заявку может только получатель");
        }

        request.setStatus(FriendRequestStatus.ACCEPTED);
        friendRequestRepository.save(request);

        Friend friend = new Friend();
        // нормализуем порядок, чтобы user1 всегда был с меньшим id
        User u1 = request.getSender();
        User u2 = request.getReceiver();
        if (u1.getId() > u2.getId()) {
            User tmp = u1;
            u1 = u2;
            u2 = tmp;
        }
        friend.setUser1(u1);
        friend.setUser2(u2);
        return friendRepository.save(friend);
    }

    public void rejectRequest(Long requestId, Long userId) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        if (!request.getReceiver().getId().equals(userId)) {
            throw new IllegalStateException("Отклонить заявку может только получатель");
        }

        request.setStatus(FriendRequestStatus.REJECTED);
        friendRequestRepository.save(request);
    }

    public List<User> getFriends(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        List<Friend> friendships = friendRepository.findByUser1OrUser2(user, user);
        List<User> friends = new ArrayList<>();
        for (Friend friendship : friendships) {
            if (friendship.getUser1().getId().equals(user.getId())) {
                friends.add(friendship.getUser2());
            } else {
                friends.add(friendship.getUser1());
            }
        }
        return friends.stream().distinct().collect(Collectors.toList());
    }

    public void removeFriend(Long userId, Long friendId) {
        if (userId == null || friendId == null) {
            throw new IllegalArgumentException("Идентификаторы пользователей обязательны");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        User friendUser = userRepository.findById(friendId)
                .orElseThrow(() -> new IllegalArgumentException("Друг не найден"));

        Optional<Friend> existingFriend = friendRepository
                .findByUser1AndUser2OrUser2AndUser1(user, friendUser, user, friendUser);

        existingFriend.ifPresent(friendRepository::delete);
    }
}


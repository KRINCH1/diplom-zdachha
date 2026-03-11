package com.itbook.controller;

import com.itbook.model.Friend;
import com.itbook.model.FriendRequest;
import com.itbook.model.User;
import com.itbook.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/friends")
@CrossOrigin(origins = "*")
public class FriendController {

    @Autowired
    private FriendService friendService;

    @PostMapping("/requests")
    public ResponseEntity<?> sendRequest(@RequestParam Long senderId, @RequestParam Long receiverId) {
        try {
            FriendRequest request = friendService.sendFriendRequest(senderId, receiverId);
            return ResponseEntity.ok(request);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/requests/incoming/{userId}")
    public ResponseEntity<List<FriendRequest>> getIncoming(@PathVariable Long userId) {
        return ResponseEntity.ok(friendService.getIncomingRequests(userId));
    }

    @GetMapping("/requests/outgoing/{userId}")
    public ResponseEntity<List<FriendRequest>> getOutgoing(@PathVariable Long userId) {
        return ResponseEntity.ok(friendService.getOutgoingRequests(userId));
    }

    @GetMapping("/requests/incoming/{userId}/count")
    public ResponseEntity<Map<String, Long>> getIncomingCount(@PathVariable Long userId) {
        long count = friendService.countIncomingRequests(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping("/requests/{requestId}/accept")
    public ResponseEntity<?> accept(@PathVariable Long requestId, @RequestParam Long userId) {
        try {
            Friend friend = friendService.acceptRequest(requestId, userId);
            return ResponseEntity.ok(friend);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<?> reject(@PathVariable Long requestId, @RequestParam Long userId) {
        try {
            friendService.rejectRequest(requestId, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/requests/{requestId}")
    public ResponseEntity<?> cancel(@PathVariable Long requestId, @RequestParam Long userId) {
        try {
            friendService.cancelRequest(requestId, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<User>> getFriends(@PathVariable Long userId) {
        return ResponseEntity.ok(friendService.getFriends(userId));
    }

    @DeleteMapping("/{userId}/{friendId}")
    public ResponseEntity<?> removeFriend(@PathVariable Long userId, @PathVariable Long friendId) {
        try {
            friendService.removeFriend(userId, friendId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}


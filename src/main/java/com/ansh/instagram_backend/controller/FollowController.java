package com.ansh.instagram_backend.controller;

import com.ansh.instagram_backend.dto.UserSummaryResponse;
import com.ansh.instagram_backend.model.Follow;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.FollowRepository;
import com.ansh.instagram_backend.repository.UserRepository;
import com.ansh.instagram_backend.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/follow")
public class FollowController {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public FollowController(FollowRepository followRepository, UserRepository userRepository,
                            NotificationService notificationService) {
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @PostMapping("/{username}")
    public ResponseEntity<?> followUser(@PathVariable String username, Authentication authentication) {

        User follower = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

        User following = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User to follow not found"));

        if (follower.getId().equals(following.getId())) {
            return ResponseEntity.badRequest().body("You cannot follow yourself");
        }

        if (followRepository.existsByFollowerAndFollowing(follower, following)) {
            return ResponseEntity.badRequest().body("You already follow this user");
        }

        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowing(following);
        followRepository.save(follow);

        notificationService.createNotification(following, follower, "FOLLOW", null);

        return ResponseEntity.ok("Followed successfully");
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<?> unfollowUser(@PathVariable String username, Authentication authentication) {

        User follower = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

        User following = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User to unfollow not found"));

        if (!followRepository.existsByFollowerAndFollowing(follower, following)) {
            return ResponseEntity.badRequest().body("You don't follow this user");
        }

        followRepository.deleteByFollowerAndFollowing(follower, following);
        return ResponseEntity.ok("Unfollowed successfully");
    }

    @GetMapping("/{username}/followers")
    public ResponseEntity<List<UserSummaryResponse>> getFollowers(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Follow> follows = followRepository.findByFollowing(user);
        List<UserSummaryResponse> followers = follows.stream()
                .map(f -> toSummary(f.getFollower()))
                .toList();

        return ResponseEntity.ok(followers);
    }

    @GetMapping("/{username}/following")
    public ResponseEntity<List<UserSummaryResponse>> getFollowing(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Follow> follows = followRepository.findByFollower(user);
        List<UserSummaryResponse> following = follows.stream()
                .map(f -> toSummary(f.getFollowing()))
                .toList();

        return ResponseEntity.ok(following);
    }

    private UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(user.getId(), user.getUsername(), user.getProfilePicUrl());
    }
}
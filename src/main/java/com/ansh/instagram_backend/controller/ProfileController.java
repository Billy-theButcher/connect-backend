package com.ansh.instagram_backend.controller;

import com.ansh.instagram_backend.dto.ProfileResponse;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.FollowRepository;
import com.ansh.instagram_backend.repository.PostRepository;
import com.ansh.instagram_backend.repository.UserRepository;
import com.ansh.instagram_backend.service.CloudinaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final CloudinaryService cloudinaryService;

    public ProfileController(UserRepository userRepository, PostRepository postRepository,
                             FollowRepository followRepository, CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.followRepository = followRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<ProfileResponse> getProfile(@PathVariable String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        long postCount = postRepository.findByUserOrderByCreatedAtDesc(user).size();
        long followersCount = followRepository.countByFollowing(user);
        long followingCount = followRepository.countByFollower(user);

        ProfileResponse response = new ProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getBio(),
                user.getProfilePicUrl(),
                postCount,
                followersCount,
                followingCount
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/bio")
    public ResponseEntity<?> updateBio(@RequestParam String bio, Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setBio(bio);
        userRepository.save(user);

        return ResponseEntity.ok("Bio updated successfully");
    }

    @PutMapping(value = "/picture", consumes = "multipart/form-data")
    public ResponseEntity<?> updateProfilePicture(@RequestParam("file") MultipartFile file,
                                                  Authentication authentication) throws IOException {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String imageUrl = cloudinaryService.uploadFile(file);
        user.setProfilePicUrl(imageUrl);
        userRepository.save(user);

        return ResponseEntity.ok("Profile picture updated successfully");
    }
}
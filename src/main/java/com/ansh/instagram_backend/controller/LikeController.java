package com.ansh.instagram_backend.controller;

import com.ansh.instagram_backend.dto.LikeResponse;
import com.ansh.instagram_backend.model.Like;
import com.ansh.instagram_backend.model.Post;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.LikeRepository;
import com.ansh.instagram_backend.repository.PostRepository;
import com.ansh.instagram_backend.repository.UserRepository;
import com.ansh.instagram_backend.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/posts/{postId}/likes")
public class LikeController {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public LikeController(LikeRepository likeRepository, PostRepository postRepository,
                          UserRepository userRepository, NotificationService notificationService) {
        this.likeRepository = likeRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<?> toggleLike(@PathVariable Long postId, Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (likeRepository.existsByUserAndPost(user, post)) {
            likeRepository.deleteByUserAndPost(user, post);
            return ResponseEntity.ok("Post unliked");
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setPost(post);
            likeRepository.save(like);

            notificationService.createNotification(post.getUser(), user, "LIKE", post.getId());

            return ResponseEntity.ok("Post liked");
        }
    }

    @GetMapping
    public ResponseEntity<LikeResponse> getLikeInfo(@PathVariable Long postId, Authentication authentication) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        long count = likeRepository.countByPost(post);

        boolean likedByCurrentUser = false;
        if (authentication != null) {
            User user = userRepository.findByUsername(authentication.getName()).orElse(null);
            if (user != null) {
                likedByCurrentUser = likeRepository.existsByUserAndPost(user, post);
            }
        }

        return ResponseEntity.ok(new LikeResponse(count, likedByCurrentUser));
    }
}
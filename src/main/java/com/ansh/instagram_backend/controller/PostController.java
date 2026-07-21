package com.ansh.instagram_backend.controller;

import com.ansh.instagram_backend.dto.PostResponse;
import com.ansh.instagram_backend.model.Follow;
import com.ansh.instagram_backend.model.Post;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.FollowRepository;
import com.ansh.instagram_backend.repository.PostRepository;
import com.ansh.instagram_backend.repository.UserRepository;
import com.ansh.instagram_backend.service.CloudinaryService;
import com.ansh.instagram_backend.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final CloudinaryService cloudinaryService;
    private final NotificationService notificationService;

    public PostController(PostRepository postRepository, UserRepository userRepository,
                          FollowRepository followRepository, CloudinaryService cloudinaryService,
                          NotificationService notificationService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.followRepository = followRepository;
        this.cloudinaryService = cloudinaryService;
        this.notificationService = notificationService;
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> createPost(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "caption", required = false) String caption,
                                        Authentication authentication) throws IOException {

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String mediaUrl = cloudinaryService.uploadFile(file);

        Post post = new Post();
        post.setCaption(caption);
        post.setMediaUrl(mediaUrl);
        post.setUser(user);

        postRepository.save(post);

        List<Follow> followers = followRepository.findByFollowing(user);
        for (Follow follow : followers) {
            notificationService.createNotification(follow.getFollower(), user, "NEW_POST", post.getId());
        }

        return ResponseEntity.ok(toResponse(post));
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        List<PostResponse> response = posts.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> getFeed(Authentication authentication) {
        User currentUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Follow> follows = followRepository.findByFollower(currentUser);

        List<User> usersToShow = new ArrayList<>();
        usersToShow.add(currentUser);
        for (Follow follow : follows) {
            usersToShow.add(follow.getFollowing());
        }

        List<Post> posts = postRepository.findByUserInOrderByCreatedAtDesc(usersToShow);
        List<PostResponse> response = posts.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<PostResponse>> getPostsByUser(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(user);
        List<PostResponse> response = posts.stream().map(this::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<?> deletePost(@PathVariable Long postId, Authentication authentication) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (!post.getUser().getUsername().equals(authentication.getName())) {
            return ResponseEntity.status(403).body("You can only delete your own posts");
        }

        postRepository.delete(post);
        return ResponseEntity.ok("Post deleted successfully");
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getCaption(),
                post.getMediaUrl(),
                post.getUser().getUsername(),
                post.getCreatedAt()
        );
    }
}
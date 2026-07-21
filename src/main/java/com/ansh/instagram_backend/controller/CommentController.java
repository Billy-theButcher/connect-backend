package com.ansh.instagram_backend.controller;

import com.ansh.instagram_backend.dto.CommentRequest;
import com.ansh.instagram_backend.dto.CommentResponse;
import com.ansh.instagram_backend.model.Comment;
import com.ansh.instagram_backend.model.Post;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.CommentRepository;
import com.ansh.instagram_backend.repository.PostRepository;
import com.ansh.instagram_backend.repository.UserRepository;
import com.ansh.instagram_backend.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts/{postId}/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CommentController(CommentRepository commentRepository, PostRepository postRepository,
                             UserRepository userRepository, NotificationService notificationService) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<?> addComment(@PathVariable Long postId,
                                        @Valid @RequestBody CommentRequest request,
                                        Authentication authentication) {

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setText(request.getText());
        comment.setUser(user);
        comment.setPost(post);

        commentRepository.save(comment);

        notificationService.createNotification(post.getUser(), user, "COMMENT", post.getId());

        return ResponseEntity.ok(toResponse(comment));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        List<Comment> comments = commentRepository.findByPostOrderByCreatedAtAsc(post);
        List<CommentResponse> response = comments.stream().map(this::toResponse).toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Long postId,
                                           @PathVariable Long commentId,
                                           Authentication authentication) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUser().getUsername().equals(authentication.getName())) {
            return ResponseEntity.status(403).body("You can only delete your own comments");
        }

        commentRepository.delete(comment);
        return ResponseEntity.ok("Comment deleted successfully");
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getText(),
                comment.getUser().getUsername(),
                comment.getCreatedAt()
        );
    }
}
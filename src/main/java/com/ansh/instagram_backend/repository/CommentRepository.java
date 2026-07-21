package com.ansh.instagram_backend.repository;

import com.ansh.instagram_backend.model.Comment;
import com.ansh.instagram_backend.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostOrderByCreatedAtAsc(Post post);

    long countByPost(Post post);
}
package com.ansh.instagram_backend.repository;

import com.ansh.instagram_backend.model.Like;
import com.ansh.instagram_backend.model.Post;
import com.ansh.instagram_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserAndPost(User user, Post post);

    boolean existsByUserAndPost(User user, Post post);

    long countByPost(Post post);

    void deleteByUserAndPost(User user, Post post);
}
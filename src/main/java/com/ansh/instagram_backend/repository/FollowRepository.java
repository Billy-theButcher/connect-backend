package com.ansh.instagram_backend.repository;

import com.ansh.instagram_backend.model.Follow;
import com.ansh.instagram_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    Optional<Follow> findByFollowerAndFollowing(User follower, User following);

    boolean existsByFollowerAndFollowing(User follower, User following);

    List<Follow> findByFollower(User follower);

    List<Follow> findByFollowing(User following);

    long countByFollowing(User following);

    long countByFollower(User follower);

    void deleteByFollowerAndFollowing(User follower, User following);
}
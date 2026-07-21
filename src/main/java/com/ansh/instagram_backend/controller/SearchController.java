package com.ansh.instagram_backend.controller;

import com.ansh.instagram_backend.dto.UserSummaryResponse;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {

    private final UserRepository userRepository;

    public SearchController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryResponse>> searchUsers(@RequestParam String query) {

        List<User> users = userRepository.findByUsernameContainingIgnoreCase(query);

        List<UserSummaryResponse> response = users.stream()
                .map(u -> new UserSummaryResponse(u.getId(), u.getUsername(), u.getProfilePicUrl()))
                .toList();

        return ResponseEntity.ok(response);
    }
}
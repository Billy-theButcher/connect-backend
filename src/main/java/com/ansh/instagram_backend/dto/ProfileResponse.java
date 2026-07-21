package com.ansh.instagram_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {

    private Long id;
    private String username;
    private String email;
    private String bio;
    private String profilePicUrl;
    private long postCount;
    private long followersCount;
    private long followingCount;
}
package com.example.atiperdemo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubRepoDto(
        String name,
        RepoOwnerDto owner,
        Boolean fork,
        @JsonProperty("branches_url") String branchesUrl
) {
}
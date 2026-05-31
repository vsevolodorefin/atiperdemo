package com.example.atiperdemo;

import java.util.List;

public record GitHubRepo(
        String name,
        String userLogin,
        List<Branch> branches
) {
}

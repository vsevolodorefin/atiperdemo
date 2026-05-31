package com.example.atiperdemo;

public record BranchDto(
        String name,
        CommitDto commit
) {
}

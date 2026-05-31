package com.example.atiperdemo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GitHubRepoDto {
    private String name;
    private RepoOwnerDto owner;
    private Boolean fork;
    @JsonProperty("branches_url")
    private String branchesUrl;

    public GitHubRepoDto() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public RepoOwnerDto getOwner() {
        return owner;
    }

    public void setOwner(RepoOwnerDto owner) {
        this.owner = owner;
    }

    public Boolean getFork() {
        return fork;
    }

    public void setFork(Boolean fork) {
        this.fork = fork;
    }

    public String getBranchesUrl() {
        return branchesUrl;
    }

    public void setBranchesUrl(String branchesUrl) {
        this.branchesUrl = branchesUrl;
    }
}

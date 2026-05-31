package com.example.atiperdemo;

import io.micrometer.common.util.StringUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
public class RepoService {

    private final RestClient restClient;

    public RepoService(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<GitHubRepo> list(String username) {
        var repos = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new UserNotFoundException(username);
                        }
                )
                .body(new ParameterizedTypeReference<List<GitHubRepoDto>>() {
                });

        if (repos == null) {
            return Collections.emptyList();
        }

        return repos.stream()
                .filter(Objects::nonNull)
                .filter(repo -> !Boolean.TRUE.equals(repo.fork()))
                .map(this::mapRepo)
                .toList();
    }

    private GitHubRepo mapRepo(GitHubRepoDto repoDto) {
        var branches = StringUtils.isNotBlank(repoDto.branchesUrl())
                ? retrieveBranches(repoDto.branchesUrl())
                : Collections.<Branch>emptyList();

        return new GitHubRepo(
                repoDto.name(),
                repoDto.owner().login(),
                branches
        );
    }

    private List<Branch> retrieveBranches(String branchesUrl) {
        var branchUrl = branchesUrl.replace("{/branch}", "");

        var branchDtoList = restClient.get()
                .uri(branchUrl)
                .retrieve()
                .body(new ParameterizedTypeReference<List<BranchDto>>() {
                });

        if (CollectionUtils.isEmpty(branchDtoList)) {
            return Collections.emptyList();
        }

        return branchDtoList.stream()
                .map(branchDto -> new Branch(
                        branchDto.name(),
                        branchDto.commit() != null ? branchDto.commit().sha() : null
                ))
                .toList();
    }
}
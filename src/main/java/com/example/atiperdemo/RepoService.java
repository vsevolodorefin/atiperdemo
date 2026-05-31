package com.example.atiperdemo;

import io.micrometer.common.util.StringUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class RepoService {
    private final RestClient restClient;

    public RepoService(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<GitHubRepo> list(String username) {

        List<GitHubRepoDto> repos = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new UserNotFoundException(username);
                        }
                )
                .body(new ParameterizedTypeReference<>() {
                });
        return repos != null
                ? repos.stream()
                .filter(Objects::nonNull)
                .filter(r -> !Boolean.TRUE.equals(r.getFork()))
                .map(it -> mapRepo(it, restClient))
                .collect(Collectors.toList())
                : Collections.emptyList();
    }

    private static @NonNull GitHubRepo mapRepo(GitHubRepoDto it, RestClient restClient) {
        GitHubRepo repo = new GitHubRepo();
        repo.setName(it.getName());
        repo.setUserLogin(it.getOwner().getLogin());
        if (StringUtils.isNotBlank(it.getBranchesUrl())) {
            retrieveBranches(it, restClient, repo);
        }
        return repo;
    }

    private static void retrieveBranches(GitHubRepoDto it, RestClient restClient, GitHubRepo repo) {
        String branchUrl = it.getBranchesUrl().replace("{/branch}", "");
        List<BranchDto> branchDtoList = restClient.get()
                .uri(branchUrl)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });
        repo.setBranches(new ArrayList<>());
        if (!CollectionUtils.isEmpty(branchDtoList)) {
            branchDtoList.forEach(branchDto -> {
                String sha = branchDto.getCommit() != null ? branchDto.getCommit().getSha() : null;
                repo.getBranches().add(new Branch(branchDto.getName(), sha));
            });
        }
    }
}

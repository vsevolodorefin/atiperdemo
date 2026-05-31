package com.example.atiperdemo;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
class RepoControllerIntegrationTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("github.api-url", wireMock::baseUrl);
    }

    @Autowired
    private RestTestClient client;

    @Test
    void shouldReturnNonForkRepositoriesWithBranches() {
        wireMock.stubFor(get(urlEqualTo("/users/octocat/repos"))
                .willReturn(okJson("""
                        [
                          {
                            "name": "repo-one",
                            "fork": false,
                            "owner": { "login": "octocat" },
                            "branches_url": "%s/repos/octocat/repo-one/branches{/branch}"
                          },
                          {
                            "name": "forked-repo",
                            "fork": true,
                            "owner": { "login": "octocat" },
                            "branches_url": "%s/repos/octocat/forked-repo/branches{/branch}"
                          }
                        ]
                        """.formatted(wireMock.baseUrl(), wireMock.baseUrl()))));

        wireMock.stubFor(get(urlEqualTo("/repos/octocat/repo-one/branches"))
                .willReturn(okJson("""
                        [
                          {
                            "name": "main",
                            "commit": { "sha": "abc123" }
                          }
                        ]
                        """)));

        client.get()
                .uri("/repo?user=octocat")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].name").isEqualTo("repo-one")
                .jsonPath("$[0].userLogin").isEqualTo("octocat")
                .jsonPath("$[0].branches[0].name").isEqualTo("main")
                .jsonPath("$[0].branches[0].sha").isEqualTo("abc123")
                .jsonPath("$.length()").isEqualTo(1);

        wireMock.verify(getRequestedFor(urlEqualTo("/users/octocat/repos")));
        wireMock.verify(getRequestedFor(urlEqualTo("/repos/octocat/repo-one/branches")));
        wireMock.verify(0, getRequestedFor(urlEqualTo("/repos/octocat/forked-repo/branches")));
    }

    @Test
    void shouldReturnErrorJsonWhenUserNotFound() {
        wireMock.stubFor(get(urlEqualTo("/users/unknown/repos"))
                .willReturn(notFound()));

        client.get()
                .uri("/repo?user=unknown")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("User not found: unknown");
    }
}
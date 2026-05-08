package com.example.week11class.client;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ExternalApiClient {
    private final RestTemplate restTemplate;
    private static final String API_URL = "https://api.github.com";

    @Autowired
    public ExternalApiClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    public List<GithubUser> getGithubUsers() {
        try {
            String url = API_URL + "/users?per_page=5";
            GithubUser[] users = restTemplate.getForObject(url, GithubUser[].class);
            return Arrays.asList(users != null ? users : new GithubUser[0]);
        } catch (Exception e) {
            log.error("Error fetching GitHub users", e);
            return List.of();
        }
    }

    public GithubUser getGithubUser(String username) {
        try {
            String url = API_URL + "/users/" + username;
            return restTemplate.getForObject(url, GithubUser.class);
        } catch (Exception e) {
            log.error("Error fetching GitHub user: {}", username, e);
            return null;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GithubUser {
        private String login;
        private Long id;
        private String avatar_url;
        private String url;
        private String repos_url;
    }
}

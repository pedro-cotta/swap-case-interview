package com.swap.test.core;

import com.swap.test.api.dto.ContributorDTO;
import com.swap.test.api.dto.IssueDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class GithubClient {
    private final RestClient client;
    private final String defaultToken;

    public GithubClient(@Value("${app.github.api-base}") String baseUrl, @Value("${app.github.token:}") String defaultToken) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
        this.defaultToken = defaultToken;
    }

    private RestClient.RequestHeadersSpec<?> baseGet(String path, String token) {
        String tk = (token != null && !token.isBlank()) ? token : defaultToken;
        RestClient.RequestHeadersSpec<?> spec = client.get().uri(path).accept(MediaType.APPLICATION_JSON).header("User-Agent", "swap-case-service");
        if (tk != null && !tk.isBlank()) spec = spec.header("Authorization", "Bearer " + tk);
        return spec;
    }

    public java.util.List<IssueDTO> getIssues(String user, String repo, String token) {
        List<Map> issues = baseGet("/repos/" + user + "/" + repo + "/issues?state=all&per_page=100", token).retrieve().body(List.class);
        if (issues == null) issues = java.util.List.of();
        return issues.stream().filter(m -> !m.containsKey("pull_request")).map(m -> {
            Map mm = m;
            Map u = (Map) mm.getOrDefault("user", Map.of());
            List<Map> labels = (List<Map>) mm.getOrDefault("labels", List.of());
            return new IssueDTO(Objects.toString(mm.get("title"), ""), Objects.toString(u.get("login"), ""), labels.stream().map(l -> Objects.toString(l.get("name"), "")).collect(Collectors.toList()));
        }).toList();
    }

    public java.util.List<ContributorDTO> getContributors(String user, String repo, String token) {
        List<Map> contr = baseGet("/repos/" + user + "/" + repo + "/contributors?per_page=100", token).retrieve().body(List.class);
        if (contr == null) contr = java.util.List.of();
        return contr.stream().map(m -> {
            Map mm = m;
            return new ContributorDTO(Objects.toString(mm.get("login"), ""), Objects.toString(mm.get("login"), ""), ((Number) mm.getOrDefault("contributions", 0)).intValue());
        }).toList();
    }
}

package com.swap.test.core;

import com.swap.test.api.dto.ContributorDTO;
import com.swap.test.api.dto.IssueDTO;
import com.swap.test.api.dto.SnapshotPayloadDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SnapshotService {
    private final GithubClient github;

    public SnapshotService(GithubClient github) {
        this.github = github;
    }

    public SnapshotPayloadDTO capture(String user, String repo, String token) {
        List<IssueDTO> issues = github.getIssues(user, repo, token);
        List<ContributorDTO> contributors = github.getContributors(user, repo, token);
        return new SnapshotPayloadDTO(user, repo, issues, contributors);
    }
}

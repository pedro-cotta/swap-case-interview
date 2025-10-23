package com.swap.test.api.dto;

public record SnapshotPayloadDTO(String user, String repository, java.util.List<IssueDTO> issues,
                                 java.util.List<ContributorDTO> contributors) {
}

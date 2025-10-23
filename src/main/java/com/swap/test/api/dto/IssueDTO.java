package com.swap.test.api.dto;

import java.util.List;

public record IssueDTO(String title, String author, List<String> labels) {
}

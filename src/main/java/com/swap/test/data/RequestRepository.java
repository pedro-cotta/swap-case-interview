package com.swap.test.data;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface RequestRepository extends JpaRepository<RequestEntity, String> {
    List<RequestEntity> findTop50ByStatusAndDueAtBeforeOrderByDueAtAsc(String status, OffsetDateTime now);
}

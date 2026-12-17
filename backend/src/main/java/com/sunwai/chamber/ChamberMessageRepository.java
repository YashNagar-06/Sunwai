package com.sunwai.chamber;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChamberMessageRepository extends JpaRepository<ChamberMessage, Long> {
    List<ChamberMessage> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
}

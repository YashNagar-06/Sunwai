package com.sunwai.complaint;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    Optional<Complaint> findByReferenceNo(String referenceNo);
    List<Complaint> findByAssignedToOrderByCreatedAtDesc(Long userId);
    List<Complaint> findAllByOrderByCreatedAtDesc();
    @Query("SELECT c FROM Complaint c WHERE c.status = 'ESCALATED' OR c.hodVisible = true ORDER BY c.createdAt DESC")
    List<Complaint> findEscalatedOrHodVisible();
}

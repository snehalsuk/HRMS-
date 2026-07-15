package com.hrms.repository;

import com.hrms.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByCandidateIdOrderByScheduledAtAsc(Long candidateId);

    List<Interview> findByInterviewerIdAndScheduledAtBetween(Long interviewerId, Instant start, Instant end);
}

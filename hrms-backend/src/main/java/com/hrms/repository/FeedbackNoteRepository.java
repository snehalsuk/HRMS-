package com.hrms.repository;

import com.hrms.entity.FeedbackNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackNoteRepository extends JpaRepository<FeedbackNote, Long> {

    List<FeedbackNote> findByToEmployeeIdOrderByCreatedAtDesc(Long toEmployeeId);

    List<FeedbackNote> findByFromEmployeeIdOrderByCreatedAtDesc(Long fromEmployeeId);
}

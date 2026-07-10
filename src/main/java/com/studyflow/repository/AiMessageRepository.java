package com.studyflow.repository;

import com.studyflow.entity.AiMessage;
import com.studyflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {
    List<AiMessage> findByUserOrderByCreatedAtDesc(User user);
}

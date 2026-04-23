package com.placement.placement_tracker.repository;

import com.placement.placement_tracker.model.PreparationTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PreparationTopicRepository extends JpaRepository<PreparationTopic, Long> {
    List<PreparationTopic> findByUserId(Long userId);
}
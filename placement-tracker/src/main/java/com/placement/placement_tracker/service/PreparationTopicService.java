package com.placement.placement_tracker.service;

import com.placement.placement_tracker.model.PreparationTopic;
import com.placement.placement_tracker.repository.PreparationTopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PreparationTopicService {

    @Autowired
    private PreparationTopicRepository preparationTopicRepository;

    public List<PreparationTopic> getByUserId(Long userId) {
        return preparationTopicRepository.findByUserId(userId);
    }

    public List<PreparationTopic> getAllTopics() {
        return preparationTopicRepository.findAll();
    }

    public PreparationTopic saveTopic(PreparationTopic topic) {
        return preparationTopicRepository.save(topic);
    }

    public void deleteTopic(Long id) {
        preparationTopicRepository.deleteById(id);
    }

    public PreparationTopic updateStatus(Long id, String status) {
        PreparationTopic topic = preparationTopicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found: " + id));
        topic.setStatus(status);
        return preparationTopicRepository.save(topic);
    }
}
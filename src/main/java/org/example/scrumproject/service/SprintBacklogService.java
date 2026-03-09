package org.example.scrumproject.service;

import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;

public interface SprintBacklogService {
    SprintBacklog createSprintBacklog(Sprint sprint);
    SprintBacklog findEntityBySprintId(Long sprintId);
}

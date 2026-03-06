package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Status;

import java.util.List;

@Entity
@Getter @Setter @RequiredArgsConstructor
public class UserStory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private Priority priority;
    private Status status;

    @ManyToOne
    @JoinColumn(name = "product_backlog_id")
    private ProductBacklog productBacklog;

    @ManyToOne
    @JoinColumn(name = "sprint_backlog_id")
    private SprintBacklog sprintBacklog;

    @ManyToOne
    @JoinColumn(name = "epic_id")
    private Epic epic;

    @OneToMany(mappedBy = "userStory",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Task> tasks;
}

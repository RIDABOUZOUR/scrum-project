package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Status;

import java.util.List;

@Entity
@Getter @Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;

    // Stored by name: ORDINAL storage silently corrupts data if the enum is reordered
    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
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

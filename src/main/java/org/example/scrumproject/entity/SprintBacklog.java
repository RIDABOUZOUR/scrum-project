package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
public class SprintBacklog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "sprintBacklog")
    private List<UserStory> userStories;
    @OneToOne
    @JoinColumn(name = "sprint_id", nullable = false, unique = true)
    private Sprint sprint;
}

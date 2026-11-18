package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.ArrayList;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SprintBacklog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "sprintBacklog")
    @Builder.Default
    private List<UserStory> userStories = new ArrayList<>();
    @OneToOne
    @JoinColumn(name = "sprint_id", nullable = false, unique = true)
    private Sprint sprint;
}

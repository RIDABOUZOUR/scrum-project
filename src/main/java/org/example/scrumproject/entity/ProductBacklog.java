package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter @Setter @RequiredArgsConstructor
public class ProductBacklog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "project_id", nullable = false, unique = true)
    private Project project;

    @OneToMany(mappedBy = "productBacklog",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<UserStory> userStories;

    @OneToMany(mappedBy = "productBacklog",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Epic> epics;
}

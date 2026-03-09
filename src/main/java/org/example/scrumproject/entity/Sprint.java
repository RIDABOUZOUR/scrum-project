package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.scrumproject.enums.SprintStatus;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Sprint {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    @Enumerated(EnumType.STRING)
    private SprintStatus status;

    @OneToOne(mappedBy = "sprint",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private SprintBacklog sprintBacklog;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
}

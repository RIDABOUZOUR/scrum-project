package org.example.scrumproject.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.example.scrumproject.enums.SprintStatus;

import java.util.Date;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
public class Sprint {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String goal;
    private Date startDate;
    private Date endDate;
    private SprintStatus status;

    @OneToOne(mappedBy = "sprint",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private SprintBacklog sprintBacklog;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
}

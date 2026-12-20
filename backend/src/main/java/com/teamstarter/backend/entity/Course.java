
package com.teamstarter.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id", nullable = false)
    private Institution institution;

    public Course() {
    }

    public Course(String name, Institution institution) {
        this.name = name;
        this.institution = institution;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Institution getInstitution() {
        return institution;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setInstitution(Institution institution) {
        this.institution = institution;
    }
}

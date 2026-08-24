package com.wexa.careernetwork.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Student node in the graph.
 * Graph label: Student
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    private String id;
    private String name;
    private String email;
    private String college;
    private String branch;
    private Integer graduationYear;
    private String location;
}

package com.wexa.careernetwork.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Mentor node in the graph.
 * Graph label: Mentor
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mentor {
    private String id;
    private String name;
    private String designation;
    private String company;
}

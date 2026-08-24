package com.wexa.careernetwork.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Company node in the graph.
 * Graph label: Company
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Company {
    private String id;
    private String name;
    private String industry;
    private String location;
}

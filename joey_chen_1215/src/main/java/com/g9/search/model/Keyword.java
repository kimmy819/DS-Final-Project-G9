package com.g9.search.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Keyword {
    private String word;
    private double weight;

    // Default constructor is likely enough with Data, but explicit ones help
}

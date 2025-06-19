package org.marshive.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Qhbee
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String name;
    private Double price;
    private String category;
    private Integer stock;
} 
package com.hackerrank.sample.model;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Availability {
    private Integer stockQuantity;
    private OffsetDateTime shippingDate;

    public boolean available(){
        return stockQuantity > 0;
    }
}

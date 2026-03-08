package com.demo.recipe.domain;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Ingredient {
    private String name;
    private BigDecimal quantity;
    private String unit;
}

package com.demo.recipe.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class Recipe {
    private UUID id;
    private String title;
    private String description;
    private BigDecimal servings;
    private String instructions;
    private Boolean isVegetarian;
    private List<Ingredient> ingredients;
}

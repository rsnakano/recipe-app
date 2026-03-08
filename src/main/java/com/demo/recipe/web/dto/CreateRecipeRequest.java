package com.demo.recipe.web.dto;

import com.demo.recipe.domain.Ingredient;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateRecipeRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 50, message = "Title must be at most 50 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Servings is required")
    @Positive(message = "Servings must be positive")
    private BigDecimal servings;

    @NotBlank(message = "Instructions is required")
    private String instructions;

    @JsonProperty("is_vegetarian")
    private Boolean isVegetarian;

    private List<Ingredient> ingredients;
}

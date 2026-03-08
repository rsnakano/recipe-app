package com.demo.recipe.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SearchCriteria {
    @JsonProperty("is_vegetarian")
    private boolean isVegetarian;

    @JsonProperty("include_ingredients")
    private List<String> includeIngredients;

    @JsonProperty("exclude_ingredients")
    private List<String> excludeIngredients;

    private BigDecimal servings;
    private String instructions;
}

package com.demo.recipe.web.dto;

import com.demo.recipe.domain.Recipe;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RecipeResponse extends Recipe {
}

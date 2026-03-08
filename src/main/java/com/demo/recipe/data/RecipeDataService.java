package com.demo.recipe.data;

import com.demo.recipe.domain.Recipe;
import com.demo.recipe.domain.SearchCriteria;

import java.util.List;
import java.util.UUID;

public interface RecipeDataService {
    List<Recipe> getAllRecipes();
    Recipe getRecipeById(UUID id);
    Recipe createRecipe(Recipe recipe);
    List<Recipe> searchRecipes(SearchCriteria searchCriteria);
    Recipe updateRecipe(UUID id, Recipe recipe);
    void deleteRecipe(UUID id);
}

package com.demo.recipe.data;

import com.demo.recipe.data.entity.RecipeIngredientEntity;
import com.demo.recipe.data.entity.RecipeIngredientId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaRecipeIngredientRepository extends JpaRepository<RecipeIngredientEntity, RecipeIngredientId> {
    List<RecipeIngredientEntity> findByIdRecipeId(UUID recipeId);

    void deleteByIdRecipeId(UUID recipeId);
}

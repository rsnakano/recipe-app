package com.demo.recipe.data;

import com.demo.recipe.data.entity.RecipeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaRecipeRepository extends JpaRepository<RecipeEntity, UUID> {
}

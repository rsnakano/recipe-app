package com.demo.recipe.data;

import com.demo.recipe.data.entity.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaIngredientRepository extends JpaRepository<IngredientEntity, UUID> {
}

package com.demo.recipe.web;

import com.demo.recipe.data.RecipeDataService;
import com.demo.recipe.domain.Recipe;
import com.demo.recipe.web.dto.CreateRecipeRequest;
import com.demo.recipe.web.dto.RecipeResponse;
import com.demo.recipe.web.dto.SearchRecipeRequest;
import com.demo.recipe.web.dto.UpdateRecipeRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.demo.recipe.config.RecipeConstants.RECIPE_ID_REQUIRED_MESSAGE;
import static com.demo.recipe.config.RecipeConstants.TRACE_ID;
import static com.demo.recipe.config.RecipeConstants.TRACE_ID_HEADER_REQUIRED_MESSAGE;

@SuppressWarnings("unused")
@Slf4j
@Validated
@RestController
@RequestMapping("/recipes")
public class RecipeController {
    private final RecipeDataService defaultRecipeDataService;

    public RecipeController(
            @Qualifier("defaultRecipeDataService") RecipeDataService defaultRecipeDataService
    ) {
        this.defaultRecipeDataService = defaultRecipeDataService;
    }

    @GetMapping
    public ResponseEntity<List<RecipeResponse>> getAllRecipes(
            @RequestHeader(TRACE_ID) @NotBlank(message = TRACE_ID_HEADER_REQUIRED_MESSAGE) String traceId
    ) {
        log.info("action: getAllRecipes, traceId: {}, message: Getting all recipes", traceId);
        List<Recipe> recipes = defaultRecipeDataService.getAllRecipes();
        List<RecipeResponse> recipeResponses = recipes.stream().map(this::toRecipeResponse).collect(Collectors.toList());
        log.info("action: getAllRecipes, traceId: {}, recipes: {}", traceId, recipeResponses);
        return ResponseEntity.ok(recipeResponses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecipeResponse> getRecipeById(
            @PathVariable @NotNull(message = RECIPE_ID_REQUIRED_MESSAGE) UUID id,
            @RequestHeader(TRACE_ID) @NotBlank(message = TRACE_ID_HEADER_REQUIRED_MESSAGE) String traceId
    ) {
        log.info("action: getRecipeById, traceId: {}, message: Getting recipe by id", traceId);
        Recipe recipe = defaultRecipeDataService.getRecipeById(id);
        log.info("action: getRecipeById, traceId: {}, recipe: {}", traceId, recipe);

        return ResponseEntity.ok(toRecipeResponse(recipe));
    }

    @PostMapping
    public ResponseEntity<RecipeResponse> createRecipe(
            @RequestHeader(TRACE_ID) @NotBlank(message = TRACE_ID_HEADER_REQUIRED_MESSAGE) String traceId,
            @Valid @RequestBody CreateRecipeRequest request) {
        log.info("action: createRecipe, traceId: {}, message: Creating recipe", traceId);
        Recipe recipe = toRecipe(request);
        Recipe createdRecipe = defaultRecipeDataService.createRecipe(recipe);
        log.info("action: createRecipe, traceId: {}, created recipe: {}", traceId, recipe);
        return ResponseEntity.ok(toRecipeResponse(createdRecipe));
    }

    @PostMapping("/search")
    public ResponseEntity<List<RecipeResponse>> searchRecipes(
            @RequestHeader(TRACE_ID) @NotBlank(message = TRACE_ID_HEADER_REQUIRED_MESSAGE) String traceId,
            @RequestBody SearchRecipeRequest request
    ) {
        log.info("action: searchRecipe, traceId: {}, message: searching recipes", traceId);
        List<Recipe> recipes = defaultRecipeDataService.searchRecipes(request);
        List<RecipeResponse> recipeResponses = recipes.stream().map(this::toRecipeResponse).collect(Collectors.toList());
        log.info("action: searchRecipe, traceId: {}, recipes: {}", traceId, recipeResponses);
        return ResponseEntity.ok(recipeResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<RecipeResponse> updateRecipe(
            @PathVariable @NotNull(message = RECIPE_ID_REQUIRED_MESSAGE) UUID id,
            @RequestHeader(TRACE_ID) @NotBlank(message = TRACE_ID_HEADER_REQUIRED_MESSAGE) String traceId,
            @Valid @RequestBody UpdateRecipeRequest request
    ) {
        log.info("action: updateRecipe, traceId: {}, message: updating recipes", traceId);
        Recipe recipe = toRecipe(request);
        Recipe updatedRecipe = defaultRecipeDataService.updateRecipe(id, recipe);
        log.info("action: updateRecipe, traceId: {}, updated recipe: {}", traceId, updatedRecipe);
        return ResponseEntity.ok(toRecipeResponse(updatedRecipe));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(
            @PathVariable @NotNull(message = RECIPE_ID_REQUIRED_MESSAGE) UUID id,
            @RequestHeader(TRACE_ID) @NotBlank(message = TRACE_ID_HEADER_REQUIRED_MESSAGE) String traceId
    ) {
        log.info("action: deleteRecipe, traceId: {}, message: deleting recipe", traceId);
        defaultRecipeDataService.deleteRecipe(id);
        log.info("action: deleteRecipe, traceId: {}, message: successfully deleted recipe", traceId);
        return ResponseEntity.noContent().build();
    }

    private RecipeResponse toRecipeResponse(Recipe recipe) {
        RecipeResponse response = new RecipeResponse();
        response.setId(recipe.getId());
        response.setTitle(recipe.getTitle());
        response.setDescription(recipe.getDescription());
        response.setServings(recipe.getServings());
        response.setInstructions(recipe.getInstructions());
        response.setIsVegetarian(recipe.getIsVegetarian());
        response.setIngredients(recipe.getIngredients());
        return response;
    }

    private Recipe toRecipe(CreateRecipeRequest request) {
        Recipe recipe = new Recipe();
        recipe.setTitle(request.getTitle());
        recipe.setDescription(request.getDescription());
        recipe.setServings(request.getServings());
        recipe.setInstructions(request.getInstructions());
        recipe.setIsVegetarian(request.getIsVegetarian());
        recipe.setIngredients(request.getIngredients());
        return recipe;
    }

    private Recipe toRecipe(UpdateRecipeRequest request) {
        Recipe recipe = new Recipe();
        recipe.setTitle(request.getTitle());
        recipe.setDescription(request.getDescription());
        recipe.setServings(request.getServings());
        recipe.setInstructions(request.getInstructions());
        recipe.setIsVegetarian(request.getIsVegetarian());
        recipe.setIngredients(request.getIngredients());
        return recipe;
    }
}

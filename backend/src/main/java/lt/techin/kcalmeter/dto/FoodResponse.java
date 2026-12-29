package lt.techin.kcalmeter.dto;

import java.time.LocalDate;

import lt.techin.kcalmeter.model.Food;

/** What the API returns for a food product. */
public record FoodResponse(Long id, String name, Integer suggestedWeight, Integer suggestedCalories,
		Double weightToCaloriesRatio, LocalDate createdAt) {

	public static FoodResponse from(Food food) {
		return new FoodResponse(food.getId(), food.getName(), food.getSuggestedWeight(), food.getSuggestedCalories(),
				food.getWeightToCaloriesRatio(), food.getCreatedAt());
	}

}

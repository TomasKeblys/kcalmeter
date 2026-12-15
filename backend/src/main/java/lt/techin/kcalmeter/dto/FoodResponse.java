package lt.techin.kcalmeter.dto;

import lt.techin.kcalmeter.model.Food;

/** What the API returns for a food. */
public record FoodResponse(Long id, String name, Long calories, Long weight) {

	public static FoodResponse from(Food food) {
		return new FoodResponse(food.getId(), food.getName(), food.getCalories(), food.getWeight());
	}

}

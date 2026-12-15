package lt.techin.kcalmeter.food;

/** What the API returns for a food. */
public record FoodResponse(Long id, String name, Long calories, Long weight) {

	static FoodResponse from(Food food) {
		return new FoodResponse(food.getId(), food.getName(), food.getCalories(), food.getWeight());
	}

}

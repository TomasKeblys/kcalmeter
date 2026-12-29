package lt.techin.kcalmeter.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lt.techin.kcalmeter.model.Food;

/**
 * Body for creating or updating a food product. Has no id, ratio or createdAt:
 * the server sets those.
 */
public record FoodRequest(

		@NotBlank @Size(max = 255) String name,

		/**
		 * Typical portion, in grams. Must be above 0, because the ratio divides by it.
		 * SCRUM-28: at most 5 kg, a realistic upper limit for one portion.
		 */
		@NotNull @Positive @Max(5000) Integer suggestedWeight,

		/** Calories in that portion, in kcal. SCRUM-28: at most 10,000 kcal. */
		@NotNull @PositiveOrZero @Max(10000) Integer suggestedCalories) {

	public Food toEntity() {
		Food food = new Food();
		applyTo(food);
		return food;
	}

	public void applyTo(Food food) {
		food.setName(name);
		food.setSuggestedWeight(suggestedWeight);
		food.setSuggestedCalories(suggestedCalories);
	}

}

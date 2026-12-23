package lt.techin.kcalmeter.dto;

import java.time.LocalDate;

import lt.techin.kcalmeter.model.UserFood;

/**
 * One row of a user's food list. Has the food's name, so the frontend can show the
 * list without asking for each food separately.
 */
public record UserFoodResponse(Long id, Long foodId, String foodName, LocalDate createdAt, Integer weight,
		Integer calories) {

	public static UserFoodResponse from(UserFood userFood) {
		return new UserFoodResponse(userFood.getId(), userFood.getFood().getId(), userFood.getFood().getName(),
				userFood.getCreatedAt(), userFood.getWeight(), userFood.getCalories());
	}

}

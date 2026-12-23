package lt.techin.kcalmeter.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Body for adding a food to a user's day (SCRUM-26). The user comes from the URL,
 * the date is always today, and the calories are calculated by the server.
 */
public record UserFoodRequest(

		/** Id of a food in food_products. */
		@NotNull @Positive Long foodId,

		/** Weight eaten, in grams. */
		@NotNull @Positive Integer weight) {

}

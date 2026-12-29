package lt.techin.kcalmeter.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Body for adding a food to a user's day (SCRUM-26). The user comes from the URL,
 * the date is always today, and the calories are calculated by the server.
 */
public record UserFoodRequest(

		/** Id of a food in food_products. */
		@NotNull @Positive Long foodId,

		/**
		 * Weight eaten, in grams. SCRUM-28: at most 5 kg per entry. Without an upper
		 * limit, a huge weight made weight x ratio overflow the int and save negative
		 * calories without any error.
		 */
		@NotNull @Positive @Max(5000) Integer weight) {

}

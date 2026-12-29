package lt.techin.kcalmeter.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * SCRUM-25: body for setting a user's daily calorie goal. The limits match the
 * frontend slider (SCRUM-11): 1,200 to 3,500 kcal in steps of 50.
 */
public record CalorieGoalRequest(

		@NotNull @Min(1200) @Max(3500) Integer dailyCalorieGoal) {

	/**
	 * Bean Validation also checks methods named isSomething(). This one rejects values
	 * the slider can't produce, like 2,234. A null is left to @NotNull.
	 */
	@AssertTrue(message = "must be a multiple of 50")
	public boolean isMultipleOf50() {
		return dailyCalorieGoal == null || dailyCalorieGoal % 50 == 0;
	}

}

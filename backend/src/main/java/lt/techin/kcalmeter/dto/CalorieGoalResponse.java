package lt.techin.kcalmeter.dto;

import lt.techin.kcalmeter.model.User;

/**
 * SCRUM-25: a user's daily calorie goal. dailyCalorieGoal is null until the user
 * sets one, so the frontend can show "no goal yet" instead of an error.
 */
public record CalorieGoalResponse(Long userId, Integer dailyCalorieGoal) {

	public static CalorieGoalResponse from(User user) {
		return new CalorieGoalResponse(user.getId(), user.getDailyCalorieGoal());
	}

}

package lt.techin.kcalmeter.service;

import java.time.LocalDate;
import java.util.List;

import lt.techin.kcalmeter.dto.UserFoodRequest;
import lt.techin.kcalmeter.dto.UserFoodResponse;
import lt.techin.kcalmeter.exceptions.FoodNotFoundException;
import lt.techin.kcalmeter.exceptions.UserFoodNotFoundException;
import lt.techin.kcalmeter.exceptions.UserNotFoundException;
import lt.techin.kcalmeter.model.Food;
import lt.techin.kcalmeter.model.User;
import lt.techin.kcalmeter.model.UserFood;
import lt.techin.kcalmeter.repository.FoodRepository;
import lt.techin.kcalmeter.repository.UserFoodRepository;
import lt.techin.kcalmeter.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A user's food diary: the users_foods table. */
@Service
public class UserFoodService {

	private final UserFoodRepository userFoodRepository;

	private final UserRepository userRepository;

	private final FoodRepository foodRepository;

	public UserFoodService(UserFoodRepository userFoodRepository, UserRepository userRepository,
			FoodRepository foodRepository) {
		this.userFoodRepository = userFoodRepository;
		this.userRepository = userRepository;
		this.foodRepository = foodRepository;
	}

	/**
	 * SCRUM-26: the user ate some grams of a food today. Calories are calculated from
	 * the food's ratio inside UserFood.
	 */
	@Transactional
	public UserFoodResponse add(Long userId, UserFoodRequest request) {
		User user = userRepository.findById(userId)
			.orElseThrow(() -> new UserNotFoundException("User not found"));
		Food food = foodRepository.findById(request.foodId())
			.orElseThrow(() -> new FoodNotFoundException("Food not found"));

		UserFood userFood = new UserFood(user, food, LocalDate.now(), request.weight());
		return UserFoodResponse.from(userFoodRepository.save(userFood));
	}

	/**
	 * SCRUM-27: the user's list for one day (today if no date is given). An empty
	 * list is a normal answer: the user just hasn't added anything yet.
	 */
	@Transactional(readOnly = true)
	public List<UserFoodResponse> listForDay(Long userId, LocalDate date) {
		// 404 for an unknown user, instead of an empty list that would hide the mistake
		if (!userRepository.existsById(userId)) {
			throw new UserNotFoundException("User not found");
		}
		LocalDate day = (date != null) ? date : LocalDate.now();
		return userFoodRepository.findByUserIdAndCreatedAtOrderByIdAsc(userId, day)
			.stream()
			.map(UserFoodResponse::from)
			.toList();
	}

	/**
	 * SCRUM-29: remove one item from the user's list. The row must belong to this
	 * user, so one user can't delete another user's items by guessing an id.
	 */
	@Transactional
	public void remove(Long userId, Long userFoodId) {
		UserFood userFood = userFoodRepository.findByIdAndUserId(userFoodId, userId)
			.orElseThrow(() -> new UserFoodNotFoundException("Food item not found in this user's list"));
		userFood.getUser().getFoods().remove(userFood); // keep User.foods in sync
		userFoodRepository.delete(userFood);
	}

}

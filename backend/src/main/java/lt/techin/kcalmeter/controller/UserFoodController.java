package lt.techin.kcalmeter.controller;

import jakarta.validation.Valid;
import lt.techin.kcalmeter.dto.UserFoodRequest;
import lt.techin.kcalmeter.dto.UserFoodResponse;
import lt.techin.kcalmeter.service.UserFoodService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The foods one user has eaten: /api/users/{userId}/foods */
@RestController
@RequestMapping("/api/users/{userId}/foods")
public class UserFoodController {

	private final UserFoodService userFoodService;

	public UserFoodController(UserFoodService userFoodService) {
		this.userFoodService = userFoodService;
	}

	/** SCRUM-26: add a food to the user's list for today. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserFoodResponse add(@PathVariable Long userId, @Valid @RequestBody UserFoodRequest request) {
		return userFoodService.add(userId, request);
	}

	/** SCRUM-29: remove one item from the user's list. */
	@DeleteMapping("/{userFoodId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@PathVariable Long userId, @PathVariable Long userFoodId) {
		userFoodService.remove(userId, userFoodId);
	}

}

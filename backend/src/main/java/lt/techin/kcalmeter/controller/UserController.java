package lt.techin.kcalmeter.controller;

import java.util.List;

import jakarta.validation.Valid;
import lt.techin.kcalmeter.dto.CalorieGoalRequest;
import lt.techin.kcalmeter.dto.CalorieGoalResponse;
import lt.techin.kcalmeter.dto.UserRequest;
import lt.techin.kcalmeter.dto.UserResponse;
import lt.techin.kcalmeter.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public List<UserResponse> getAll() {
		return userService.getAll();
	}

	@GetMapping("/{id}")
	public UserResponse getOne(@PathVariable Long id) {
		return userService.getById(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse create(@Valid @RequestBody UserRequest request) {
		return userService.create(request);
	}

	@PutMapping("/{id}")
	public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
		return userService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		userService.delete(id);
	}

	/** SCRUM-25: the user's daily calorie goal. */
	@GetMapping("/{id}/goal")
	public CalorieGoalResponse getGoal(@PathVariable Long id) {
		return userService.getGoal(id);
	}

	/** SCRUM-25: set or change the daily calorie goal. PUT, because it replaces one value. */
	@PutMapping("/{id}/goal")
	public CalorieGoalResponse setGoal(@PathVariable Long id, @Valid @RequestBody CalorieGoalRequest request) {
		return userService.setGoal(id, request);
	}

}

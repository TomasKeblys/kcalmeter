package lt.techin.kcalmeter.service;

import java.util.List;

import lt.techin.kcalmeter.dto.CalorieGoalRequest;
import lt.techin.kcalmeter.dto.CalorieGoalResponse;
import lt.techin.kcalmeter.dto.UserRequest;
import lt.techin.kcalmeter.dto.UserResponse;
import lt.techin.kcalmeter.model.User;
import lt.techin.kcalmeter.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional(readOnly = true)
	public List<UserResponse> getAll() {
		return userRepository.findAll().stream().map(UserResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public UserResponse getById(Long id) {
		return UserResponse.from(findOrThrow(id));
	}

	@Transactional
	public UserResponse create(UserRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
		}
		User user = new User();
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		return UserResponse.from(userRepository.save(user));
	}

	@Transactional
	public UserResponse update(Long id, UserRequest request) {
		User user = findOrThrow(id);
		if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
		}
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		return UserResponse.from(userRepository.save(user));
	}

	@Transactional
	public void delete(Long id) {
		userRepository.delete(findOrThrow(id));
	}

	/** SCRUM-25: read the goal (null if the user hasn't set one yet). */
	@Transactional(readOnly = true)
	public CalorieGoalResponse getGoal(Long id) {
		return CalorieGoalResponse.from(findOrThrow(id));
	}

	/** SCRUM-25: set or change the goal. Validation already happened in the controller. */
	@Transactional
	public CalorieGoalResponse setGoal(Long id, CalorieGoalRequest request) {
		User user = findOrThrow(id);
		user.setDailyCalorieGoal(request.dailyCalorieGoal());
		return CalorieGoalResponse.from(userRepository.save(user));
	}

	private User findOrThrow(Long id) {
		return userRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

}

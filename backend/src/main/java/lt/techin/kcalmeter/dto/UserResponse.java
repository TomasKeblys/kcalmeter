package lt.techin.kcalmeter.dto;

import java.time.LocalDateTime;

import lt.techin.kcalmeter.model.Role;
import lt.techin.kcalmeter.model.User;

/** What the API returns for a user. Never includes the password. */
public record UserResponse(Long id, String email, Role role, LocalDateTime createdAt) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getEmail(), user.getRole(), user.getCreatedAt());
	}

}

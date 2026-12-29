package lt.techin.kcalmeter.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body for creating or updating a user. Has no id and no role: the id comes from
 * the URL or the database, and new users always get the USER role.
 */
public record UserRequest(

		@NotBlank @Email @Size(max = 255) String email,

		// BCrypt only uses the first 72 bytes of a password
		@NotBlank @Size(min = 8, max = 72) String password) {

}

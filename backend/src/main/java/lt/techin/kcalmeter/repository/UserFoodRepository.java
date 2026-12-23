package lt.techin.kcalmeter.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import lt.techin.kcalmeter.model.UserFood;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFoodRepository extends JpaRepository<UserFood, Long> {

	/** Today's list (SCRUM-27) will call this with LocalDate.now(). */
	List<UserFood> findByUserIdAndCreatedAt(Long userId, LocalDate createdAt);

	/** Finds a row only if it belongs to this user (SCRUM-29). */
	Optional<UserFood> findByIdAndUserId(Long id, Long userId);

}

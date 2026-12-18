package lt.techin.kcalmeter.repository;

import java.time.LocalDate;
import java.util.List;

import lt.techin.kcalmeter.model.UserFood;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFoodRepository extends JpaRepository<UserFood, Long> {

	/** Today's list (SCRUM-27) will call this with LocalDate.now(). */
	List<UserFood> findByUserIdAndCreatedAt(Long userId, LocalDate createdAt);

}

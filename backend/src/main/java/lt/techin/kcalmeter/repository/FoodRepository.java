package lt.techin.kcalmeter.repository;

import lt.techin.kcalmeter.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRepository extends JpaRepository<Food, Long> {
}

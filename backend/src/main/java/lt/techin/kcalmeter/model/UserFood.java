package lt.techin.kcalmeter.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * One food eaten by one user on one day: table users_foods, the table between
 * users and food_products (two one-to-many relations).
 *
 * Every row has its own id, so the same user can log the same food several times
 * on the same day (e.g. an apple at breakfast and another at lunch).
 */
@Entity
@Table(name = "users_foods")
public class UserFood {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "food_id", nullable = false)
	private Food food;

	/** The day the food was eaten. */
	@Column(nullable = false)
	private LocalDate createdAt;

	/** Weight eaten, in grams. */
	@Column(nullable = false)
	private Integer weight;

	/** Calories for that weight: weight x userWeightToCaloriesRatio, rounded. */
	@Column(nullable = false)
	private Integer calories;

	/**
	 * kcal per gram for this user. Starts as the food's own ratio; a later ticket
	 * can let the user adjust it.
	 */
	@Column(nullable = false)
	private Double userWeightToCaloriesRatio;

	protected UserFood() {
		// for JPA
	}

	public UserFood(User user, Food food, LocalDate createdAt, Integer weight) {
		this.user = user;
		this.food = food;
		this.createdAt = createdAt;
		this.userWeightToCaloriesRatio = food.getWeightToCaloriesRatio();
		setWeight(weight);
	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public Food getFood() {
		return food;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDate createdAt) {
		this.createdAt = createdAt;
	}

	public Integer getWeight() {
		return weight;
	}

	public void setWeight(Integer weight) {
		this.weight = weight;
		calculateCalories();
	}

	public Integer getCalories() {
		return calories;
	}

	public Double getUserWeightToCaloriesRatio() {
		return userWeightToCaloriesRatio;
	}

	public void setUserWeightToCaloriesRatio(Double userWeightToCaloriesRatio) {
		this.userWeightToCaloriesRatio = userWeightToCaloriesRatio;
		calculateCalories();
	}

	private void calculateCalories() {
		if (weight != null && userWeightToCaloriesRatio != null) {
			calories = (int) Math.round(weight * userWeightToCaloriesRatio);
		}
	}

}

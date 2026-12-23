package lt.techin.kcalmeter.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** A food product in the catalog: table food_products. */
@Entity
@Table(name = "food_products")
public class Food {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	/** Typical portion, in grams. */
	@Column(nullable = false)
	private Integer suggestedWeight;

	/** Calories in that portion, in kcal. */
	@Column(nullable = false)
	private Integer suggestedCalories;

	/**
	 * kcal per gram = suggestedCalories / suggestedWeight. Always calculated by the
	 * server, never sent by the client, so it can't disagree with the two values.
	 */
	@Column(nullable = false)
	private Double weightToCaloriesRatio;

	@Column(nullable = false, updatable = false)
	private LocalDate createdAt;

	@PrePersist
	void onCreate() {
		createdAt = LocalDate.now();
	}

	/** Called by both setters, so the ratio is right as soon as the values change. */
	private void calculateRatio() {
		if (suggestedWeight != null && suggestedCalories != null && suggestedWeight > 0) {
			weightToCaloriesRatio = suggestedCalories.doubleValue() / suggestedWeight;
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getSuggestedWeight() {
		return suggestedWeight;
	}

	public void setSuggestedWeight(Integer suggestedWeight) {
		this.suggestedWeight = suggestedWeight;
		calculateRatio();
	}

	public Integer getSuggestedCalories() {
		return suggestedCalories;
	}

	public void setSuggestedCalories(Integer suggestedCalories) {
		this.suggestedCalories = suggestedCalories;
		calculateRatio();
	}

	public Double getWeightToCaloriesRatio() {
		return weightToCaloriesRatio;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

}

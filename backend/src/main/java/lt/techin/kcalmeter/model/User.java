package lt.techin.kcalmeter.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

// "user" is a reserved word in H2 and PostgreSQL, so the table is called "users"
@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String email;

	/** BCrypt hash, never the plain password. */
	@Column(nullable = false)
	private String password;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Role role = Role.USER;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	/** SCRUM-25: kcal per day. Null until the user sets a goal. */
	private Integer dailyCalorieGoal;

	/** Everything this user has eaten (users_foods). Deleting the user deletes these too. */
	@OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, orphanRemoval = true)
	private List<UserFood> foods = new ArrayList<>();

	@PrePersist
	void onCreate() {
		createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public Integer getDailyCalorieGoal() {
		return dailyCalorieGoal;
	}

	public void setDailyCalorieGoal(Integer dailyCalorieGoal) {
		this.dailyCalorieGoal = dailyCalorieGoal;
	}

	public List<UserFood> getFoods() {
		return foods;
	}

}

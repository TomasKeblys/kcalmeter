// SCRUM-31: every call from React to the backend goes through this file, so the
// components never write fetch() themselves. Paths start with /api; the Vite proxy
// (vite.config.js) forwards them to Spring Boot on port 8080.

// TODO: replace with the signed-in user's id once login exists (after the MVP).
// The backend creates this user at startup (DemoDataLoader).
export const CURRENT_USER_ID = 1;

/**
 * An error from the backend. message is the backend's "detail" text; fieldErrors
 * lists the fields that failed validation, e.g. [{ field: 'weight', message: 'must be
 * greater than 0' }], so a form can show the message next to the right input.
 */
export class ApiError extends Error {
  constructor(status, message, fieldErrors = []) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(path, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...options.headers,
      },
    });
  } catch {
    // fetch only throws when the server can't be reached at all
    throw new ApiError(0, 'Cannot reach the server. Is the backend running?');
  }

  // 204 No Content (e.g. after DELETE) has no body to read
  if (response.status === 204) {
    return null;
  }

  const body = await response.json().catch(() => null);

  if (!response.ok) {
    // The backend's GlobalExceptionHandler sends ProblemDetail: { detail, errorList, ... }
    throw new ApiError(
      response.status,
      body?.detail ?? `Request failed (${response.status})`,
      body?.errorList ?? [],
    );
  }
  return body;
}

// ---------- Food catalog (food_products) ----------

/** All foods: [{ id, name, suggestedWeight, suggestedCalories, weightToCaloriesRatio, createdAt }] */
export function getFoods() {
  return request('/api/foods');
}

// ---------- The user's food list (users_foods) ----------

/**
 * SCRUM-13: the user's foods for one day, oldest first.
 * date is optional ('2026-12-29'); without it the backend uses today.
 * Returns [{ id, foodId, foodName, createdAt, weight, calories }]
 */
export function getUserFoods(userId = CURRENT_USER_ID, date) {
  const query = date ? `?date=${date}` : '';
  return request(`/api/users/${userId}/foods${query}`);
}

/** SCRUM-12: add a food to today's list. The backend calculates the calories. */
export function addUserFood(foodId, weight, userId = CURRENT_USER_ID) {
  return request(`/api/users/${userId}/foods`, {
    method: 'POST',
    body: JSON.stringify({ foodId, weight }),
  });
}

/** SCRUM-14: remove one item from the list (the id from getUserFoods, not the foodId). */
export function removeUserFood(userFoodId, userId = CURRENT_USER_ID) {
  return request(`/api/users/${userId}/foods/${userFoodId}`, { method: 'DELETE' });
}

// ---------- Daily calorie goal ----------

/** SCRUM-11/15: { userId, dailyCalorieGoal } where dailyCalorieGoal is null until set. */
export function getCalorieGoal(userId = CURRENT_USER_ID) {
  return request(`/api/users/${userId}/goal`);
}

/** SCRUM-11: 1200-3500, in steps of 50 (the backend rejects anything else). */
export function setCalorieGoal(dailyCalorieGoal, userId = CURRENT_USER_ID) {
  return request(`/api/users/${userId}/goal`, {
    method: 'PUT',
    body: JSON.stringify({ dailyCalorieGoal }),
  });
}

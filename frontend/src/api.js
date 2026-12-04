const BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

const FALLBACK = {
  400: "That request was not valid.",
  401: "Your session has expired. Please sign in again.",
  403: "You are not allowed to do that.",
  404: "Not found.",
};

async function request(path, options = {}) {
  let res;
  try {
    res = await fetch(BASE + path, options);
  } catch {
    // fetch only fails by itself on a network error
    throw new ApiError(0, "Cannot reach the server. Is the back end running?");
  }
  const body = await res.json().catch(() => null);
  if (!res.ok) {
    throw new ApiError(res.status, body?.detail ?? FALLBACK[res.status] ?? "Something went wrong.");
  }
  return body;
}

export const loginWithGoogle = (idToken) =>
  request("/auth/google", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ idToken }),
  });

const authorised = (token) => ({ headers: { Authorization: `Bearer ${token}` } });

export const getMyTimetable = (token) =>
  request("/api/students/me/timetable", authorised(token));

export const getTimetable = (token, rollNumber) =>
  request(`/api/students/${encodeURIComponent(rollNumber)}/timetable`, authorised(token));

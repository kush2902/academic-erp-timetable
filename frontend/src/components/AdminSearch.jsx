import { useState } from "react";
import { getTimetable } from "../api.js";
import TimetableView from "./TimetableView.jsx";
import ErrorMessage from "./ErrorMessage.jsx";

const ROLL_NUMBER = /^[A-Z]{2,3}[0-9]{7}$/;

export default function AdminSearch({ token, onExpired }) {
  const [rollNumber, setRollNumber] = useState("");
  const [state, setState] = useState({ status: "idle" });

  async function search(e) {
    e.preventDefault();
    const value = rollNumber.trim().toUpperCase();
    // Quick check for the user; the back end validates again
    if (!ROLL_NUMBER.test(value)) {
      setState({ status: "error", error: "Invalid roll number. Example: MT2026049" });
      return;
    }
    setState({ status: "loading" });
    try {
      setState({ status: "ready", data: await getTimetable(token, value) });
    } catch (err) {
      if (err.status === 401) onExpired(err.message);
      else setState({ status: "error", error: err.message });
    }
  }

  return (
    <>
      <form onSubmit={search}>
        <label htmlFor="roll">Roll number</label>
        <input id="roll" value={rollNumber} maxLength={10} placeholder="MT2026049"
               onChange={(e) => setRollNumber(e.target.value)} />
        <button disabled={state.status === "loading"}>Search</button>
      </form>
      {state.status === "loading" && <p>Loading...</p>}
      {state.status === "error" && <ErrorMessage message={state.error} />}
      {state.status === "ready" && (
        <TimetableView key={state.data.rollNumber} timetable={state.data} />
      )}
    </>
  );
}

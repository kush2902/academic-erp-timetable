import { useEffect, useState } from "react";
import { getMyTimetable } from "../api.js";
import TimetableView from "./TimetableView.jsx";
import ErrorMessage from "./ErrorMessage.jsx";

export default function StudentTimetable({ token, onExpired }) {
  const [state, setState] = useState({ status: "loading" });

  useEffect(() => {
    getMyTimetable(token)
      .then((data) => setState({ status: "ready", data }))
      .catch((err) => {
        if (err.status === 401) onExpired(err.message);
        else setState({ status: "error", error: err.message });
      });
  }, [token]);

  if (state.status === "loading") return <p>Loading...</p>;
  if (state.status === "error") return <ErrorMessage message={state.error} />;
  return <TimetableView timetable={state.data} />;
}

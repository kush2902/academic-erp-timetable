import { useState } from "react";
import LoginPage from "./components/LoginPage.jsx";
import StudentTimetable from "./components/StudentTimetable.jsx";
import AdminSearch from "./components/AdminSearch.jsx";

export default function App() {
  // Kept only in memory, not localStorage, so refreshing the page signs you out
  const [session, setSession] = useState(null);
  const [notice, setNotice] = useState("");

  function login(newSession) {
    setNotice("");
    setSession(newSession);
  }

  function logout(message = "") {
    window.google?.accounts.id.disableAutoSelect();
    setNotice(message);
    setSession(null);
  }

  if (!session) return <LoginPage onLogin={login} notice={notice} />;

  return (
    <main>
      <header>
        <h1>Student Timetable</h1>
        <div>
          <span>{session.email} ({session.role === "ADMIN" ? "Admin" : "Student"})</span>
          <button onClick={() => logout()}>Sign out</button>
        </div>
      </header>
      {session.role === "ADMIN" ? (
        <AdminSearch token={session.token} onExpired={logout} />
      ) : (
        <StudentTimetable token={session.token} onExpired={logout} />
      )}
    </main>
  );
}

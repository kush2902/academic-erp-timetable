import { useEffect, useRef, useState } from "react";
import { loginWithGoogle } from "../api.js";
import ErrorMessage from "./ErrorMessage.jsx";

const CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

export default function LoginPage({ onLogin, notice }) {
  const buttonRef = useRef(null);
  const [error, setError] = useState(notice);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!CLIENT_ID) {
      setError("VITE_GOOGLE_CLIENT_ID is missing. Add it to frontend/.env.local and restart.");
      return;
    }

    async function handleCredential(response) {
      setBusy(true);
      setError("");
      try {
        onLogin(await loginWithGoogle(response.credential));
      } catch (err) {
        setError(err.message);
        setBusy(false);
      }
    }

    // Google's script loads separately, so wait until it is ready
    let tries = 0;
    const timer = setInterval(() => {
      if (window.google?.accounts) {
        clearInterval(timer);
        window.google.accounts.id.initialize({ client_id: CLIENT_ID, callback: handleCredential });
        window.google.accounts.id.renderButton(buttonRef.current, { theme: "outline", size: "large" });
      } else if (++tries > 50) {
        clearInterval(timer);
        setError("Could not load Google sign-in. Check your internet connection and reload.");
      }
    }, 100);
    return () => clearInterval(timer);
  }, []);

  return (
    <main className="login">
      <h1>Student Timetable</h1>
      <p>Sign in with your registered Google account.</p>
      <div ref={buttonRef}></div>
      {busy && <p>Signing in...</p>}
      <ErrorMessage message={error} />
    </main>
  );
}

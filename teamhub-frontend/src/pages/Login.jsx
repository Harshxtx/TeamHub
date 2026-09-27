import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { Eye, EyeOff, Users } from "lucide-react";
import { useAuth } from "../context/AuthContext";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await login(email, password);
      navigate(location.state?.from || "/");
    } catch (err) {
      setError(err.response?.data?.message || "Invalid email or password.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-hero">
        <div className="auth-brand"><Users size={28} /> TeamHub</div>
        <div className="hero-copy">
          <h1>Find your team.<br />Build something great.</h1>
          <p>Connect with students who share your skills, ideas and ambition.</p>
          <div className="hero-points">
            <span>Discover open teams</span>
            <span>Match your skills</span>
            <span>Build your dream project</span>
          </div>
        </div>
      </div>

      <div className="auth-panel">
        <form className="auth-form" onSubmit={submit}>
          <h2>Welcome back</h2>
          <p className="muted">Sign in to your TeamHub account.</p>

          {error && <div className="alert error">{error}</div>}

          <label>Email address</label>
          <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" required placeholder="you@example.com" />

          <label>Password</label>
          <div className="password-input">
            <input value={password} onChange={(e) => setPassword(e.target.value)} type={show ? "text" : "password"} required placeholder="Enter your password" />
            <button type="button" onClick={() => setShow(!show)}>{show ? <EyeOff size={18} /> : <Eye size={18} />}</button>
          </div>

          <button className="button primary full" disabled={loading}>
            {loading ? "Signing in..." : "Login"}
          </button>

          <p className="auth-switch">Don't have an account? <Link to="/register">Register</Link></p>
        </form>
      </div>
    </div>
  );
}
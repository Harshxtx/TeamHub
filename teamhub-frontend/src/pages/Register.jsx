import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Eye, EyeOff, Users } from "lucide-react";
import { userApi } from "../api/api";

export default function Register() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const update = (key, value) => setForm((old) => ({ ...old, [key]: value }));

  async function submit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await userApi.register(form);
      navigate("/login", { state: { registered: true } });
    } catch (err) {
      const data = err.response?.data;
      setError(data?.message || "Could not create the account.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-hero register-hero">
        <div className="auth-brand"><Users size={28} /> TeamHub</div>
        <div className="hero-copy">
          <h1>Join TeamHub.</h1>
          <p>Create an account in seconds. You can complete your profile and add skills later.</p>
        </div>
      </div>

      <div className="auth-panel">
        <form className="auth-form" onSubmit={submit}>
          <h2>Create your account</h2>
          <p className="muted">Only your name, email and password are required.</p>

          {error && <div className="alert error">{error}</div>}

          <label>Full name</label>
          <input required value={form.name} onChange={(e) => update("name", e.target.value)} placeholder="Enter your name" />

          <label>Email address</label>
          <input required type="email" value={form.email} onChange={(e) => update("email", e.target.value)} placeholder="you@example.com" />

          <label>Password</label>
          <div className="password-input">
            <input required minLength={6} value={form.password} onChange={(e) => update("password", e.target.value)} type={show ? "text" : "password"} placeholder="Minimum 6 characters" />
            <button type="button" onClick={() => setShow(!show)}>{show ? <EyeOff size={18} /> : <Eye size={18} />}</button>
          </div>

          <button className="button primary full" disabled={loading}>
            {loading ? "Creating account..." : "Register"}
          </button>

          <p className="auth-switch">Already have an account? <Link to="/login">Login</Link></p>
        </form>
      </div>
    </div>
  );
}
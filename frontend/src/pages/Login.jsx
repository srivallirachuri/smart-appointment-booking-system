import { useState } from "react";
import api from "../services/api";
import { useNavigate } from "react-router-dom";
import { Link } from "react-router-dom";
function Login() {
  const navigate = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();

    setError("");
    setLoading(true);

    try {
      const response = await api.post("/auth/login", {
        email: email,
        password: password,
      });

      const data = response.data;

      // Store authentication details
      localStorage.setItem("token", data.token);
      localStorage.setItem("userId", data.userId);
      localStorage.setItem("name", data.name);
      localStorage.setItem("email", data.email);
      localStorage.setItem("role", data.role);

      alert("Login successful!");

      console.log("Logged in user:", data);

      // Redirect based on role
      if (data.role === "CUSTOMER") {
        navigate("/services");
      } else if (data.role === "PROVIDER") {
        navigate("/provider-dashboard");
      } else if (data.role === "ADMIN") {
        navigate("/admin-dashboard");
      }

      console.log("Logged in user:", data);
    } catch (err) {
      console.error("Login error:", err);

      if (err.response) {
        setError(
          `Server error ${err.response.status}: ${
            err.response.data.message || "Login failed"
          }`,
        );
      } else if (err.request) {
        setError(`No response from backend: ${err.message}`);
      } else {
        setError(`Request error: ${err.message}`);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <form className="login-form" onSubmit={handleLogin}>
        <h2>Smart Appointment System</h2>

        <p>Login to your account</p>

        {error && <p className="error-message">{error}</p>}

        <label>Email</label>

        <input
          type="email"
          placeholder="Enter your email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />

        <label>Password</label>

        <input
          type="password"
          placeholder="Enter your password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />

        <button type="submit" disabled={loading}>
          {loading ? "Logging in..." : "Login"}
        </button>
        <p>
          Don't have an account? <Link to="/register">Register here</Link>
        </p>
      </form>
    </div>
  );
}

export default Login;

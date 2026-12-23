import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import api from "../services/api";
import "./Register.css";

function Register() {
  const navigate = useNavigate();

  const [role, setRole] = useState("CUSTOMER");

  const [formData, setFormData] = useState({
    name: "",
    email: "",
    password: "",
    categoryId: "",
    experience: "",
  });

  const [categories, setCategories] = useState([]);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (role === "PROVIDER") {
      loadCategories();
    }
  }, [role]);

  const loadCategories = async () => {
    try {
      const response = await api.get("/categories");
      setCategories(response.data);
    } catch (err) {
      setError("Unable to load service categories.");
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleRoleChange = (selectedRole) => {
    setRole(selectedRole);
    setError("");
    setSuccess("");
    setFormData({
      name: "",
      email: "",
      password: "",
      categoryId: "",
      experience: "",
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    setError("");
    setSuccess("");

    if (formData.password.length < 8) {
      setError("Password must contain at least 8 characters.");
      return;
    }

    if (
      role === "PROVIDER" &&
      (!formData.categoryId || formData.experience === "")
    ) {
      setError("Please select a category and enter your experience.");
      return;
    }

    const requestData = {
      name: formData.name.trim(),
      email: formData.email.trim(),
      password: formData.password,
    };

    if (role === "PROVIDER") {
      requestData.categoryId = Number(formData.categoryId);
      requestData.experience = Number(formData.experience);
    }

    try {
      setLoading(true);

      if (role === "CUSTOMER") {
        await api.post("/users", requestData);
      } else {
        await api.post("/providers/register", requestData);
      }

      setSuccess("Registration successful! Redirecting to login...");

      setTimeout(() => {
        navigate("/login");
      }, 1500);
    } catch (err) {
      setError(
        err.response?.data?.detail ||
          err.response?.data?.message ||
          "Registration failed. Please check your details.",
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-page">
      <div className="register-card">
        <h1>Smart Appointment</h1>
        <p className="register-subtitle">Create your account</p>

        <div className="role-buttons">
          <button
            type="button"
            className={role === "CUSTOMER" ? "active" : ""}
            onClick={() => handleRoleChange("CUSTOMER")}
          >
            Customer
          </button>

          <button
            type="button"
            className={role === "PROVIDER" ? "active" : ""}
            onClick={() => handleRoleChange("PROVIDER")}
          >
            Provider
          </button>
        </div>

        <h2>
          {role === "CUSTOMER"
            ? "Customer Registration"
            : "Provider Registration"}
        </h2>

        <form onSubmit={handleSubmit}>
          <label>Full Name</label>
          <input
            type="text"
            name="name"
            placeholder="Enter your full name"
            value={formData.name}
            onChange={handleChange}
            maxLength={100}
            required
          />

          <label>Email Address</label>
          <input
            type="email"
            name="email"
            placeholder="Enter your email"
            value={formData.email}
            onChange={handleChange}
            required
          />

          <label>Password</label>
          <input
            type="password"
            name="password"
            placeholder="Minimum 8 characters"
            value={formData.password}
            onChange={handleChange}
            minLength={8}
            required
          />

          {role === "PROVIDER" && (
            <>
              <label>Service Category</label>

              <select
                name="categoryId"
                value={formData.categoryId}
                onChange={handleChange}
                required
              >
                <option value="">Select category</option>

                {categories.map((category) => (
                  <option key={category.categoryId} value={category.categoryId}>
                    {category.categoryName}
                  </option>
                ))}
              </select>

              <label>Years of Experience</label>

              <input
                type="number"
                name="experience"
                placeholder="Enter years of experience"
                value={formData.experience}
                onChange={handleChange}
                min="0"
                required
              />
            </>
          )}

          {error && <p className="register-error">{error}</p>}

          {success && <p className="register-success">{success}</p>}

          <button type="submit" className="register-submit" disabled={loading}>
            {loading ? "Registering..." : "Create Account"}
          </button>
        </form>

        <p className="login-link">
          Already have an account? <Link to="/login">Login</Link>
        </p>
      </div>
    </div>
  );
}

export default Register;

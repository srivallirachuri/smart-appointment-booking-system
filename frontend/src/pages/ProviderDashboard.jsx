import { useEffect, useState } from "react";
import api from "../services/api";
import LogoutButton from "../components/LogoutButton";
import "./ProviderDashboard.css";

function ProviderDashboard() {
  const [provider, setProvider] = useState(null);
  const [services, setServices] = useState([]);
  const [appointments, setAppointments] = useState([]);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  const [activeSection, setActiveSection] = useState("overview");

  const [serviceForm, setServiceForm] = useState({
    serviceName: "",
    description: "",
    price: "",
    durationMinutes: "",
  });

  const [availabilityForm, setAvailabilityForm] = useState({
    availableDate: "",
    startTime: "",
    endTime: "",
  });

  const [filterDate, setFilterDate] = useState("");
  const [filterStatus, setFilterStatus] = useState("ALL");

  useEffect(() => {
    loadDashboard();
  }, []);

  async function loadDashboard() {
    try {
      setLoading(true);
      setError("");

      const userId = Number(localStorage.getItem("userId"));

      if (!userId) {
        setError("Please log in again.");
        return;
      }

      const providerResponse = await api.get("/providers");

      const currentProvider = providerResponse.data.find(
        (item) => Number(item.userId) === userId,
      );

      if (!currentProvider) {
        setError("Provider profile not found.");
        return;
      }

      setProvider(currentProvider);

      const [serviceResponse, appointmentResponse] = await Promise.all([
        api.get("/services"),
        api.get(`/appointments/provider/${currentProvider.providerId}`),
      ]);

      setServices(
        serviceResponse.data.filter(
          (service) =>
            Number(service.providerId) === Number(currentProvider.providerId),
        ),
      );

      setAppointments(appointmentResponse.data);
    } catch (err) {
      console.error("Dashboard error:", err);

      setError(
        err.response?.data?.message ||
          err.response?.data?.detail ||
          "Unable to load dashboard.",
      );
    } finally {
      setLoading(false);
    }
  }

  function handleServiceChange(e) {
    setServiceForm({
      ...serviceForm,
      [e.target.name]: e.target.value,
    });
  }

  async function handleCreateService(e) {
    e.preventDefault();
    setMessage("");

    try {
      await api.post("/services", {
        providerId: provider.providerId,
        serviceName: serviceForm.serviceName.trim(),
        description: serviceForm.description.trim(),
        price: Number(serviceForm.price),
        durationMinutes: Number(serviceForm.durationMinutes),
      });

      setMessage("Service created successfully!");

      setServiceForm({
        serviceName: "",
        description: "",
        price: "",
        durationMinutes: "",
      });

      await loadDashboard();
    } catch (err) {
      console.error("Create service error:", err);

      setMessage(
        err.response?.data?.message ||
          err.response?.data?.detail ||
          "Unable to create service.",
      );
    }
  }

  function handleAvailabilityChange(e) {
    setAvailabilityForm({
      ...availabilityForm,
      [e.target.name]: e.target.value,
    });
  }

  async function handleAddAvailability(e) {
    e.preventDefault();
    setMessage("");

    if (availabilityForm.endTime <= availabilityForm.startTime) {
      setMessage("End time must be later than start time.");
      return;
    }

    try {
      await api.post("/availability", {
        providerId: provider.providerId,
        availableDate: availabilityForm.availableDate,
        startTime: availabilityForm.startTime,
        endTime: availabilityForm.endTime,
      });

      setMessage("Availability added successfully!");

      setAvailabilityForm({
        availableDate: "",
        startTime: "",
        endTime: "",
      });
    } catch (err) {
      console.error("Availability error:", err);

      setMessage(
        err.response?.data?.message ||
          err.response?.data?.detail ||
          "Unable to add availability.",
      );
    }
  }

  async function handleComplete(appointmentId) {
    try {
      setMessage("");

      await api.put(`/appointments/${appointmentId}/complete`);

      setMessage("Appointment completed successfully!");

      await loadDashboard();
    } catch (err) {
      console.error("Completion error:", err);

      setMessage(
        err.response?.data?.message ||
          err.response?.data?.detail ||
          "Unable to complete appointment.",
      );
    }
  }

  const filteredAppointments = appointments.filter((appointment) => {
    const matchesDate =
      !filterDate || appointment.appointmentDate === filterDate;

    const matchesStatus =
      filterStatus === "ALL" || appointment.status === filterStatus;

    return matchesDate && matchesStatus;
  });

  if (loading) {
    return <div className="provider-loading">Loading dashboard...</div>;
  }

  if (error) {
    return (
      <div className="provider-dashboard">
        <LogoutButton />
        <p className="provider-error">{error}</p>
      </div>
    );
  }

  return (
    <div className="provider-dashboard">
      <header className="provider-header">
        <div>
          <h1>Provider Dashboard</h1>
          <p>Manage your services and appointments</p>
        </div>

        <LogoutButton />
      </header>

      {message && <div className="provider-message">{message}</div>}

      <section className="provider-profile">
        <div>
          <h2>Welcome, {provider.providerName}</h2>
          <p>{provider.email}</p>
        </div>

        <div className="profile-info">
          <span>Category: {provider.categoryName}</span>
          <span>Experience: {provider.experience} years</span>
          <span>Provider ID: {provider.providerId}</span>
        </div>
      </section>

      <nav className="provider-navigation">
        <button
          className={activeSection === "overview" ? "active" : ""}
          onClick={() => setActiveSection("overview")}
        >
          Overview
        </button>

        <button
          className={activeSection === "services" ? "active" : ""}
          onClick={() => setActiveSection("services")}
        >
          My Services
        </button>

        <button
          className={activeSection === "addService" ? "active" : ""}
          onClick={() => setActiveSection("addService")}
        >
          Add Service
        </button>

        <button
          className={activeSection === "availability" ? "active" : ""}
          onClick={() => setActiveSection("availability")}
        >
          Add Availability
        </button>

        <button
          className={activeSection === "appointments" ? "active" : ""}
          onClick={() => setActiveSection("appointments")}
        >
          Appointments
        </button>
      </nav>

      {activeSection === "overview" && (
        <section className="provider-content">
          <h2>Dashboard Overview</h2>

          <div className="provider-stats">
            <div className="stat-card">
              <h3>{services.length}</h3>
              <p>My Services</p>
            </div>

            <div className="stat-card">
              <h3>{appointments.length}</h3>
              <p>Total Appointments</p>
            </div>

            <div className="stat-card">
              <h3>
                {appointments.filter((a) => a.status === "BOOKED").length}
              </h3>
              <p>Booked Appointments</p>
            </div>

            <div className="stat-card">
              <h3>
                {appointments.filter((a) => a.status === "COMPLETED").length}
              </h3>
              <p>Completed Appointments</p>
            </div>
          </div>
        </section>
      )}

      {activeSection === "services" && (
        <section className="provider-content">
          <h2>My Services</h2>

          {services.length === 0 ? (
            <p>You have not created any services yet.</p>
          ) : (
            <div className="provider-card-grid">
              {services.map((service) => (
                <div className="provider-card" key={service.serviceId}>
                  <h3>{service.serviceName}</h3>
                  <p>{service.description}</p>
                  <p>Price: ₹{service.price}</p>
                  <p>Duration: {service.durationMinutes} minutes</p>
                </div>
              ))}
            </div>
          )}
        </section>
      )}

      {activeSection === "addService" && (
        <section className="provider-content">
          <h2>Create a New Service</h2>

          <form className="provider-form" onSubmit={handleCreateService}>
            <label>Service Name</label>
            <input
              type="text"
              name="serviceName"
              value={serviceForm.serviceName}
              onChange={handleServiceChange}
              placeholder="Example: Java Programming"
              required
            />

            <label>Description</label>
            <textarea
              name="description"
              value={serviceForm.description}
              onChange={handleServiceChange}
              placeholder="Describe your service"
              required
            />

            <label>Price (₹)</label>
            <input
              type="number"
              name="price"
              min="0.01"
              step="0.01"
              value={serviceForm.price}
              onChange={handleServiceChange}
              required
            />

            <label>Duration (minutes)</label>
            <input
              type="number"
              name="durationMinutes"
              min="1"
              value={serviceForm.durationMinutes}
              onChange={handleServiceChange}
              required
            />

            <button type="submit">Create Service</button>
          </form>
        </section>
      )}

      {activeSection === "availability" && (
        <section className="provider-content">
          <h2>Add Available Time Slot</h2>

          <form className="provider-form" onSubmit={handleAddAvailability}>
            <label>Available Date</label>
            <input
              type="date"
              min={new Date().toLocaleDateString("en-CA")}
              name="availableDate"
              value={availabilityForm.availableDate}
              onChange={handleAvailabilityChange}
              required
            />

            <label>Start Time</label>
            <input
              type="time"
              name="startTime"
              value={availabilityForm.startTime}
              onChange={handleAvailabilityChange}
              required
            />

            <label>End Time</label>
            <input
              type="time"
              name="endTime"
              value={availabilityForm.endTime}
              onChange={handleAvailabilityChange}
              required
            />

            <button type="submit">Add Availability</button>
          </form>
        </section>
      )}

      {activeSection === "appointments" && (
        <section className="provider-content">
          <h2>My Appointments</h2>

          <div className="appointment-filters">
            <div>
              <label>Filter by Date</label>
              <input
                type="date"
                value={filterDate}
                onChange={(e) => setFilterDate(e.target.value)}
              />
            </div>

            <div>
              <label>Filter by Status</label>
              <select
                value={filterStatus}
                onChange={(e) => setFilterStatus(e.target.value)}
              >
                <option value="ALL">All</option>
                <option value="BOOKED">Booked</option>
                <option value="CANCELLED">Cancelled</option>
                <option value="COMPLETED">Completed</option>
              </select>
            </div>
          </div>

          {filteredAppointments.length === 0 ? (
            <p>No appointments found.</p>
          ) : (
            <div className="provider-card-grid">
              {filteredAppointments.map((appointment) => (
                <div className="provider-card" key={appointment.appointmentId}>
                  <h3>{appointment.serviceName}</h3>

                  <p>Customer: {appointment.customerName}</p>
                  <p>Date: {appointment.appointmentDate}</p>
                  <p>
                    Time: {appointment.startTime} - {appointment.endTime}
                  </p>
                  <p>Status: {appointment.status}</p>

                  {appointment.status === "BOOKED" && (
                    <button
                      onClick={() => handleComplete(appointment.appointmentId)}
                    >
                      Complete Appointment
                    </button>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>
      )}
    </div>
  );
}

export default ProviderDashboard;

package com.appointment.system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appointment_id")
    private Integer appointmentId;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceOffering service;

    @ManyToOne
    @JoinColumn(name = "availability_id", nullable = false)
    private Availability availability;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "booked_at", insertable = false, updatable = false)
    private LocalDateTime bookedAt;
    
	public Integer getAppointmentId() {
		return appointmentId;
	}

	public User getCustomer() {
		return customer;
	}

	public ServiceOffering getService() {
		return service;
	}

	public Availability getAvailability() {
		return availability;
	}

	public String getStatus() {
		return status;
	}

	public LocalDateTime getBookedAt() {
	    return bookedAt;
	}

	public void setAppointmentId(Integer appointmentId) {
		this.appointmentId = appointmentId;
	}

	public void setCustomer(User customer) {
		this.customer = customer;
	}

	public void setService(ServiceOffering service) {
		this.service = service;
	}

	public void setAvailability(Availability availability) {
		this.availability = availability;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setBookedAt(LocalDateTime bookedAt) {
	    this.bookedAt = bookedAt;
	}

}
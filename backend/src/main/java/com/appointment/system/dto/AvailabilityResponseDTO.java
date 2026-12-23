package com.appointment.system.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AvailabilityResponseDTO {

    private Integer availabilityId;
    private Integer providerId;
    private LocalDate availableDate;
    private LocalTime startTime;
    private LocalTime endTime;

    public AvailabilityResponseDTO(
            Integer availabilityId,
            Integer providerId,
            LocalDate availableDate,
            LocalTime startTime,
            LocalTime endTime) {

        this.availabilityId = availabilityId;
        this.providerId = providerId;
        this.availableDate = availableDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

	public Integer getAvailabilityId() {
		return availabilityId;
	}

	public Integer getProviderId() {
		return providerId;
	}

	public LocalDate getAvailableDate() {
		return availableDate;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public LocalTime getEndTime() {
		return endTime;
	}

	public void setAvailabilityId(Integer availabilityId) {
		this.availabilityId = availabilityId;
	}

	public void setProviderId(Integer providerId) {
		this.providerId = providerId;
	}

	public void setAvailableDate(LocalDate availableDate) {
		this.availableDate = availableDate;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}

    // Generate getters and setters using Eclipse.
}
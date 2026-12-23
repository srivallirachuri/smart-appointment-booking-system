package com.appointment.system.dto;

import java.math.BigDecimal;

public class ServiceOfferingResponseDTO {

    private Integer serviceId;
    private Integer providerId;
    private String serviceName;
    private String description;
    private BigDecimal price;
    private Integer durationMinutes;

    public ServiceOfferingResponseDTO(
            Integer serviceId,
            Integer providerId,
            String serviceName,
            String description,
            BigDecimal price,
            Integer durationMinutes) {

        this.serviceId = serviceId;
        this.providerId = providerId;
        this.serviceName = serviceName;
        this.description = description;
        this.price = price;
        this.durationMinutes = durationMinutes;
    }

	public Integer getServiceId() {
		return serviceId;
	}

	public Integer getProviderId() {
		return providerId;
	}

	public String getServiceName() {
		return serviceName;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public Integer getDurationMinutes() {
		return durationMinutes;
	}

	public void setServiceId(Integer serviceId) {
		this.serviceId = serviceId;
	}

	public void setProviderId(Integer providerId) {
		this.providerId = providerId;
	}

	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public void setDurationMinutes(Integer durationMinutes) {
		this.durationMinutes = durationMinutes;
	}

    // Generate getters and setters using Eclipse.
}
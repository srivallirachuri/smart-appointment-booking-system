package com.appointment.system.dto;

public class ServiceProviderResponseDTO {

    private Integer providerId;
    private Integer userId;
    private String providerName;
    private Integer categoryId;
    private String categoryName;
    private Integer experience;
    private String email;
    public ServiceProviderResponseDTO(
            Integer providerId,
            Integer userId,
            String providerName,
            String email,
            Integer categoryId,
            String categoryName,
            Integer experience) {

        this.providerId = providerId;
        this.userId = userId;
        this.providerName = providerName;
        this.email = email;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.experience = experience;
    }

	public Integer getProviderId() {
		return providerId;
	}

	public void setProviderId(Integer providerId) {
		this.providerId = providerId;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public String getProviderName() {
		return providerName;
	}

	public void setProviderName(String providerName) {
		this.providerName = providerName;
	}

	public Integer getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Integer categoryId) {
		this.categoryId = categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}

	public Integer getExperience() {
		return experience;
	}

	public void setExperience(Integer experience) {
		this.experience = experience;
	}
	public String getEmail() {
	    return email;
	}
    // Generate getters and setters using Eclipse.
}
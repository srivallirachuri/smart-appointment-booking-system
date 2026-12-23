package com.appointment.system.dto;

public class CustomerDashboardResponseDTO {

    private Long totalAppointments;
    private Long upcomingAppointments;
    private Long completedAppointments;
    private Long cancelledAppointments;

    public CustomerDashboardResponseDTO(
            Long totalAppointments,
            Long upcomingAppointments,
            Long completedAppointments,
            Long cancelledAppointments) {

        this.totalAppointments = totalAppointments;
        this.upcomingAppointments = upcomingAppointments;
        this.completedAppointments = completedAppointments;
        this.cancelledAppointments = cancelledAppointments;
    }

    public Long getTotalAppointments() {
        return totalAppointments;
    }

    public Long getUpcomingAppointments() {
        return upcomingAppointments;
    }

    public Long getCompletedAppointments() {
        return completedAppointments;
    }

    public Long getCancelledAppointments() {
        return cancelledAppointments;
    }
}
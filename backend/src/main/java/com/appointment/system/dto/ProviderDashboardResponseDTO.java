package com.appointment.system.dto;

public class ProviderDashboardResponseDTO {

    private Long totalAppointments;
    private Long bookedAppointments;
    private Long completedAppointments;
    private Long cancelledAppointments;
    private Long todayAppointments;

    public ProviderDashboardResponseDTO(
            Long totalAppointments,
            Long bookedAppointments,
            Long completedAppointments,
            Long cancelledAppointments,
            Long todayAppointments) {

        this.totalAppointments = totalAppointments;
        this.bookedAppointments = bookedAppointments;
        this.completedAppointments = completedAppointments;
        this.cancelledAppointments = cancelledAppointments;
        this.todayAppointments = todayAppointments;
    }

    public Long getTotalAppointments() {
        return totalAppointments;
    }

    public Long getBookedAppointments() {
        return bookedAppointments;
    }

    public Long getCompletedAppointments() {
        return completedAppointments;
    }

    public Long getCancelledAppointments() {
        return cancelledAppointments;
    }

    public Long getTodayAppointments() {
        return todayAppointments;
    }
}
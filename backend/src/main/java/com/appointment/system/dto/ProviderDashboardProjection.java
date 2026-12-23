package com.appointment.system.dto;

public interface ProviderDashboardProjection {

    Long getTotalAppointments();

    Long getBookedAppointments();

    Long getCompletedAppointments();

    Long getCancelledAppointments();

    Long getTodayAppointments();
}
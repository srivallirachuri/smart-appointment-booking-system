package com.appointment.system.dto;

public interface CustomerDashboardProjection {

    Long getTotalAppointments();

    Long getUpcomingAppointments();

    Long getCompletedAppointments();

    Long getCancelledAppointments();
}
package com.appointment.system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.appointment.system.entity.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import com.appointment.system.dto.ProviderDashboardProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.appointment.system.dto.CustomerDashboardProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface AppointmentRepository
        extends JpaRepository<Appointment, Integer> {

    boolean existsByAvailability_AvailabilityIdAndStatusNot(
            Integer availabilityId,
            String status
    );
    List<Appointment> findByCustomer_UserId(Integer customerId);
    List<Appointment> findByService_Provider_ProviderId(Integer providerId);
    List<Appointment> findByService_Provider_ProviderIdAndAvailability_AvailableDateAndStatus(
            Integer providerId,
            LocalDate appointmentDate,
            String status);
    @Query("""
    	    SELECT
    	        COUNT(a) AS totalAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.status = 'BOOKED' THEN 1 ELSE 0 END
    	        ), 0) AS bookedAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END
    	        ), 0) AS completedAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.status = 'CANCELLED' THEN 1 ELSE 0 END
    	        ), 0) AS cancelledAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.availability.availableDate = CURRENT_DATE
    	            THEN 1 ELSE 0 END
    	        ), 0) AS todayAppointments

    	    FROM Appointment a
    	    WHERE a.service.provider.providerId = :providerId
    	    """)
    	ProviderDashboardProjection getProviderDashboard(
    	        @Param("providerId") Integer providerId);
    @Query("""
    	    SELECT
    	        COUNT(a) AS totalAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.status = 'BOOKED'
    	            AND (
    	                a.availability.availableDate > CURRENT_DATE
    	                OR (
    	                    a.availability.availableDate = CURRENT_DATE
    	                    AND a.availability.startTime > CURRENT_TIME
    	                )
    	            )
    	            THEN 1 ELSE 0 END
    	        ), 0) AS upcomingAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.status = 'COMPLETED'
    	            THEN 1 ELSE 0 END
    	        ), 0) AS completedAppointments,

    	        COALESCE(SUM(
    	            CASE WHEN a.status = 'CANCELLED'
    	            THEN 1 ELSE 0 END
    	        ), 0) AS cancelledAppointments

    	    FROM Appointment a
    	    WHERE a.customer.userId = :customerId
    	    """)
    	CustomerDashboardProjection getCustomerDashboard(
    	        @Param("customerId") Integer customerId);
    List<Appointment> findByCustomer_UserIdAndStatusAndAvailability_AvailableDateBetween(
            Integer customerId,
            String status,
            LocalDate startDate,
            LocalDate endDate);
    Page<Appointment> findByCustomer_UserId(
            Integer customerId,
            Pageable pageable);
}


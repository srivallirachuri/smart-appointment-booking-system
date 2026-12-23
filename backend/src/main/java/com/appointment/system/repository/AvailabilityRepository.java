package com.appointment.system.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.appointment.system.entity.Availability;

public interface AvailabilityRepository
        extends JpaRepository<Availability, Integer> {

    // Check overlapping slots during creation
    boolean existsByProvider_ProviderIdAndAvailableDateAndStartTimeLessThanAndEndTimeGreaterThan(
            Integer providerId,
            LocalDate availableDate,
            LocalTime endTime,
            LocalTime startTime);

    // Check overlapping slots during update, excluding current slot
    boolean existsByProvider_ProviderIdAndAvailableDateAndStartTimeLessThanAndEndTimeGreaterThanAndAvailabilityIdNot(
            Integer providerId,
            LocalDate availableDate,
            LocalTime endTime,
            LocalTime startTime,
            Integer availabilityId);

    // Find all slots for a provider on a particular date
    List<Availability> findByProvider_ProviderIdAndAvailableDate(
            Integer providerId,
            LocalDate availableDate);

    // Find slots that have no active appointments
    @Query("""
            SELECT a
            FROM Availability a
            WHERE a.provider.providerId = :providerId
            AND a.availableDate = :date
            AND NOT EXISTS (
                SELECT ap.appointmentId
                FROM Appointment ap
                WHERE ap.availability.availabilityId = a.availabilityId
                AND ap.status <> 'CANCELLED'
            )
            """)
    List<Availability> findAvailableSlots(
            @Param("providerId") Integer providerId,
            @Param("date") LocalDate date);
}
package com.reLoop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reLoop.entity.Reservation;
import com.reLoop.enums.ReservationStatus;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
	List<Reservation> findByBuyerId(Long buyerId);

	List<Reservation> findByItemId(Long itemId);

	List<Reservation> findByBuyerIdAndStatus(Long buyerId, ReservationStatus status);
}

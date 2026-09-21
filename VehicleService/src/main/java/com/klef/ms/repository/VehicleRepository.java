package com.klef.ms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klef.ms.entity.Vehicle;
import com.klef.ms.entity.VehicleStatus;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
	 List<Vehicle> findByStatus(VehicleStatus status);

}

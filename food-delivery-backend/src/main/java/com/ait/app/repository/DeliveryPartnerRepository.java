package com.ait.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ait.app.entity.DeliveryPartner;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from DeliveryPartner p where p.id = :id")
    Optional<DeliveryPartner> findForAssignment(@org.springframework.data.repository.query.Param("id") Long id);
	
	 Optional<DeliveryPartner> findFirstByAvailableTrue();

}

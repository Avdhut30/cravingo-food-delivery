package com.ait.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ait.app.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer>{
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select o from Order o where o.id = :id")
    java.util.Optional<Order> findForAssignment(@org.springframework.data.repository.query.Param("id") int id);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select o from Order o where o.id = :id")
    java.util.Optional<Order> findForPayment(@org.springframework.data.repository.query.Param("id") int id);

    List<Order> findByUserId(int userId);

    List<Order> findByRestaurantId(Long restaurantId);
}

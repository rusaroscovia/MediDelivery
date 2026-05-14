package com.springboot.example.medidelivery.repository;

import com.springboot.example.medidelivery.model.Order;
import com.springboot.example.medidelivery.model.OrderStatus;
import com.springboot.example.medidelivery.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.deliveryAgent WHERE o.customer = :customer ORDER BY o.createdAt DESC")
    List<Order> findByCustomerOrderByCreatedAtDesc(@Param("customer") User customer);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.deliveryAgent WHERE o.status = :status")
    List<Order> findByStatus(@Param("status") OrderStatus status);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.deliveryAgent WHERE o.deliveryAgent = :agent")
    List<Order> findByDeliveryAgent(@Param("agent") User agent);

    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.deliveryAgent ORDER BY o.createdAt DESC")
    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.customer LEFT JOIN FETCH o.deliveryAgent LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.medicine WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);
}

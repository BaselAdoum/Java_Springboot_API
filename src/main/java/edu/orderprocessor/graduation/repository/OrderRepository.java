package edu.orderprocessor.graduation.repository;

import edu.orderprocessor.graduation.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product")
    List<Order> findAllWithItems();

    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithItems(Long id);
}


//// free method from JpaRepository:
//orderRepository.findAll()
/// / problem: returns orders but items are LAZY
/// / accessing order.getItems() fires a new query per order → N+1 problem
//
//// our custom method:
//orderRepository.findAllWithItems()
//// solution: loads everything in ONE query → no N+1
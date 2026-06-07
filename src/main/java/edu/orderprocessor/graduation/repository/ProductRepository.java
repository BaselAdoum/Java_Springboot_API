package edu.orderprocessor.graduation.repository;

import edu.orderprocessor.graduation.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // No custom methods needed — JpaRepository gives everything but i want to add fine by name or part of name
    List<Product> findByNameContainingIgnoreCase(String name);
}
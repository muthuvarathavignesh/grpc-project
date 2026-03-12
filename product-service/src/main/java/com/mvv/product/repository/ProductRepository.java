package com.mvv.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mvv.product.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	// find products by status and count greater than
	List<Product> findByStatusAndCountGreaterThan(Boolean status, Integer count);
}

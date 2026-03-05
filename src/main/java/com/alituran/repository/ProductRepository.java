package com.alituran.repository;

import com.alituran.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {

    @Query(value = "SELECT * FROM dropify.products p WHERE p.is_active = true AND " +
            "(p.last_check_date IS NULL OR " +
            "(EXTRACT(EPOCH FROM (NOW() - p.last_check_date)) / 60) >= p.check_frequency)",
            nativeQuery = true)
    List<Product> findProductsReadyForCheck();

    Optional<Product> findByName(String name);

}

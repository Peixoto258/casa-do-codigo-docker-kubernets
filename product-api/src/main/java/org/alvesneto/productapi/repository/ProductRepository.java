package org.alvesneto.productapi.repository;

import java.util.List;

import org.alvesneto.productapi.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product,
        Long> {

    @Query("select p from Product p join p.category c where c.id = :categoryId")
    List<Product> getProductByCategory(@Param("categoryId") Long categoryId);

    public Product findByProductIdentifier(
            String productIdentifier);
}
package com.zahid.retailpos.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.zahid.retailpos.entity.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Page<Invoice> findByShopIdAndActiveTrueOrderByCreatedAtDesc(Long shopId, Pageable pageable);
    Optional<Invoice> findByIdAndShopIdAndActiveTrue(Long id, Long shopId);
    long countByShopId(Long shopId);
    
    @Query("SELECT COALESCE(SUM(i.grandTotal), 0) FROM Invoice i WHERE i.shop.id = :shopId AND i.active = true AND i.createdAt >= :startOfDay")
    BigDecimal getTodayRevenue(@Param("shopId") Long shopId, @Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.shop.id = :shopId AND i.active = true AND i.createdAt >= :startOfDay")
    long getTodayInvoiceCount(@Param("shopId") Long shopId, @Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COALESCE(SUM(i.grandTotal), 0) FROM Invoice i WHERE i.shop.id = :shopId AND i.active = true")
    BigDecimal getTotalRevenue(@Param("shopId") Long shopId);

    @Query("SELECT ii.productNameSnapshot, ii.skuSnapshot, SUM(ii.quantity) as totalQty, SUM(ii.lineTotal) as totalSales " +
           "FROM InvoiceItem ii WHERE ii.invoice.shop.id = :shopId AND ii.invoice.active = true " +
           "GROUP BY ii.product.id, ii.productNameSnapshot, ii.skuSnapshot " +
           "ORDER BY totalQty DESC")
    List<Object[]> findTopSellingProducts(@Param("shopId") Long shopId, Pageable pageable);
}
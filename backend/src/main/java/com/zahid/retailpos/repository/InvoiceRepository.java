package com.zahid.retailpos.repository;

import com.zahid.retailpos.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Page<Invoice> findByShopIdAndActiveTrueOrderByCreatedAtDesc(Long shopId, Pageable pageable);
    Optional<Invoice> findByIdAndShopIdAndActiveTrue(Long id, Long shopId);
    long countByShopId(Long shopId);
}
package com.zahid.retailpos.repository;

import com.zahid.retailpos.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    Optional<Shop> findByShopCodeAndActiveTrue(String shopCode);
    boolean existsByShopCode(String shopCode);
}
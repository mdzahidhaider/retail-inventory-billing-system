package com.zahid.retailpos.repository;

import com.zahid.retailpos.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    List<Role> findByShopIdAndActiveTrue(Long shopId);
    Optional<Role> findByShopIdAndName(Long shopId, String name);
    Optional<Role> findByShopIsNullAndName(String name);
    boolean existsByShopIdAndName(Long shopId, String name);
}
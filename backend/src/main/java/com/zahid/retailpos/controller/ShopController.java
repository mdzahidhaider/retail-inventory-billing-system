package com.zahid.retailpos.controller;

import com.zahid.retailpos.dto.ApiResponse;
import com.zahid.retailpos.dto.ShopOnboardingRequest;
import com.zahid.retailpos.entity.Menu;
import com.zahid.retailpos.entity.Permission;
import com.zahid.retailpos.entity.Role;
import com.zahid.retailpos.entity.Shop;
import com.zahid.retailpos.entity.User;
import com.zahid.retailpos.exception.DuplicateResourceException;
import com.zahid.retailpos.repository.MenuRepository;
import com.zahid.retailpos.repository.PermissionRepository;
import com.zahid.retailpos.repository.RoleRepository;
import com.zahid.retailpos.repository.ShopRepository;
import com.zahid.retailpos.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/shops")
@CrossOrigin(origins = "http://localhost:4200")
public class ShopController {

    private final ShopRepository shopRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ShopController(ShopRepository shopRepository,
                          RoleRepository roleRepository,
                          PermissionRepository permissionRepository,
                          MenuRepository menuRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.shopRepository = shopRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.menuRepository = menuRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SHOP_MANAGE')")
    public ResponseEntity<ApiResponse<List<Shop>>> getAllShops() {
        return ResponseEntity.ok(ApiResponse.ok("All shops fetched", shopRepository.findAll()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SHOP_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse> onboardShop(@Valid @RequestBody ShopOnboardingRequest request) {
        String normalizedCode = request.getShopCode().trim().toUpperCase();
        if (shopRepository.findByShopCodeAndActiveTrue(normalizedCode).isPresent()) {
            throw new DuplicateResourceException("Shop code '" + normalizedCode + "' already exists");
        }
        if (userRepository.existsByUsername(request.getAdminUsername().trim())) {
            throw new DuplicateResourceException("Username '" + request.getAdminUsername() + "' is already taken");
        }

        Shop shop = new Shop();
        shop.setShopCode(normalizedCode);
        shop.setShopName(request.getShopName().trim());
        shop.setAddress(request.getAddress());
        shop.setPhone(request.getPhone());
        Shop savedShop = shopRepository.save(shop);

        List<Permission> shopPermissions = permissionRepository.findAll().stream()
                .filter(p -> !p.getCode().equals("SHOP_MANAGE"))
                .toList();
        List<Menu> allActiveMenus = menuRepository.findByActiveTrueOrderByDisplayOrderAsc();

        Role shopAdminRole = new Role();
        shopAdminRole.setShop(savedShop);
        shopAdminRole.setName("SHOP_ADMIN");
        shopAdminRole.setDescription("Full shop administrator");
        shopAdminRole.setPermissions(new HashSet<>(shopPermissions));
        shopAdminRole.setMenus(new HashSet<>(allActiveMenus));
        Role savedAdminRole = roleRepository.save(shopAdminRole);

        Set<String> cashierCodes = Set.of("PRODUCT_VIEW", "INVOICE_VIEW", "INVOICE_CREATE");
        Role cashierRole = new Role();
        cashierRole.setShop(savedShop);
        cashierRole.setName("CASHIER");
        cashierRole.setDescription("POS counter cashier");
        cashierRole.setPermissions(shopPermissions.stream()
                .filter(p -> cashierCodes.contains(p.getCode()))
                .collect(Collectors.toSet()));
        cashierRole.setMenus(allActiveMenus.stream()
                .filter(m -> m.getRoutePath() == null || !m.getRoutePath().startsWith("/admin"))
                .collect(Collectors.toSet()));
        roleRepository.save(cashierRole);

        User admin = new User();
        admin.setShop(savedShop);
        admin.setFullName(request.getAdminFullName().trim());
        admin.setUsername(request.getAdminUsername().trim());
        admin.setEmail(request.getAdminEmail().trim());
        admin.setPassword(passwordEncoder.encode(request.getAdminPassword()));
        admin.setRole(savedAdminRole);
        userRepository.save(admin);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("shopId", savedShop.getId());
        result.put("shopCode", savedShop.getShopCode());
        result.put("shopName", savedShop.getShopName());
        result.put("adminUsername", admin.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Shop onboarded successfully with default roles and admin user", result));
    }
}
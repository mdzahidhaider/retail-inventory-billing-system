package com.zahid.retailpos.controller;

import com.zahid.retailpos.dto.ApiResponse;
import com.zahid.retailpos.dto.StaffUserRequest;
import com.zahid.retailpos.entity.Role;
import com.zahid.retailpos.entity.Shop;
import com.zahid.retailpos.entity.User;
import com.zahid.retailpos.exception.DuplicateResourceException;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.RoleRepository;
import com.zahid.retailpos.repository.ShopRepository;
import com.zahid.retailpos.repository.UserRepository;
import com.zahid.retailpos.security.TenantContext;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ShopRepository shopRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          ShopRepository shopRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.shopRepository = shopRepository;
        this.passwordEncoder = passwordEncoder;
    }

//    @GetMapping
//    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
//    @Transactional(readOnly = true)
//    public ResponseEntity<ApiResponse<List>>> getShopStaff() {
//        Long shopId = TenantContext.getCurrentShopId();
//        List> staff = userRepository.findAll().stream()
//                .filter(u -> u.isActive() && u.getShop() != null && u.getShop().getId().equals(shopId))
//                .map(this::toSafeUserMap)
//                .toList();
//        return ResponseEntity.ok(ApiResponse.ok("Shop staff fetched", staff));
//    }
    
    @GetMapping
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getShopStaff() {
        Long shopId = TenantContext.getCurrentShopId();
        List staff = userRepository.findAll().stream()
                .filter(u -> u.isActive() && u.getShop() != null && u.getShop().getId().equals(shopId))
                .map(this::toSafeUserMap)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Shop staff fetched", staff));
    }

//    @PostMapping
//    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
//    @Transactional
//    public ResponseEntity<ApiResponse>> createStaffUser(
//            @Valid @RequestBody StaffUserRequest request) 
    @PostMapping
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<Object>> createStaffUser(
            @Valid @RequestBody StaffUserRequest request){
        Long shopId = TenantContext.getCurrentShopId();
        if (userRepository.existsByUsername(request.getUsername().trim())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' already exists");
        }

        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Active shop not found"));

        Role role = roleRepository.findById(request.getRoleId())
                .filter(Role::isActive)
                .filter(r -> r.getShop() != null && r.getShop().getId().equals(shopId))
                .orElseThrow(() -> new ResourceNotFoundException("Role not found in your shop with id: " + request.getRoleId()));

        User user = new User();
        user.setShop(shop);
        user.setFullName(request.getFullName().trim());
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        User saved = userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Staff member created", toSafeUserMap(saved)));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deactivateStaffUser(@PathVariable Long userId) {
        Long shopId = TenantContext.getCurrentShopId();
        User user = userRepository.findById(userId)
                .filter(User::isActive)
                .filter(u -> u.getShop() != null && u.getShop().getId().equals(shopId))
                .orElseThrow(() -> new ResourceNotFoundException("Staff user not found with id: " + userId));

        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok("Staff member deactivated", null));
    }

    private Map<String, Object> toSafeUserMap(User u) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", u.getId());
        map.put("fullName", u.getFullName());
        map.put("username", u.getUsername());
        map.put("email", u.getEmail());
        map.put("roleId", u.getRole().getId());
        map.put("roleName", u.getRole().getName());
        return map;
    }
}
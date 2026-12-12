package com.zahid.retailpos.serviceImpl;

import com.zahid.retailpos.dto.AuthResponse;
import com.zahid.retailpos.dto.LoginRequest;
import com.zahid.retailpos.dto.RegisterRequest;
import com.zahid.retailpos.entity.Permission;
import com.zahid.retailpos.entity.Role;
import com.zahid.retailpos.entity.Shop;
import com.zahid.retailpos.entity.User;
import com.zahid.retailpos.exception.DuplicateResourceException;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.RoleRepository;
import com.zahid.retailpos.repository.ShopRepository;
import com.zahid.retailpos.repository.UserRepository;
import com.zahid.retailpos.security.JwtUtil;
import com.zahid.retailpos.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository,
                           ShopRepository shopRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email '" + request.getEmail() + "' is already registered");
        }

        String targetShopCode = (request.getShopCode() == null || request.getShopCode().isBlank())
                ? "SHOP-DEFAULT-01"
                : request.getShopCode().trim();

        Shop shop = shopRepository.findByShopCodeAndActiveTrue(targetShopCode)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with code: " + targetShopCode));

        String targetRoleName = (request.getRoleName() == null || request.getRoleName().isBlank())
                ? "CASHIER"
                : request.getRoleName().trim().toUpperCase();

        Role role = roleRepository.findByShopIdAndName(shop.getId(), targetRoleName)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role '" + targetRoleName + "' not found for shop: " + targetShopCode));

        User user = new User();
        user.setShop(shop);
        user.setFullName(request.getFullName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        Long shopId = user.getShop() != null ? user.getShop().getId() : null;
        String shopCode = user.getShop() != null ? user.getShop().getShopCode() : "PLATFORM";
        String shopName = user.getShop() != null ? user.getShop().getShopName() : "Platform Admin";

        List<String> permissionCodes = user.getRole().getPermissions().stream()
                .map(Permission::getCode)
                .sorted()
                .toList();

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().getName(), shopId);

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getFullName(),
                user.getRole().getName(),
                shopCode,
                shopName,
                permissionCodes
        );
    }
}
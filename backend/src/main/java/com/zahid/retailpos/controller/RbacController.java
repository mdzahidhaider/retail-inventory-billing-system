package com.zahid.retailpos.controller;

import com.zahid.retailpos.dto.ApiResponse;
import com.zahid.retailpos.dto.MenuRequest;
import com.zahid.retailpos.dto.MenuTreeResponse;
import com.zahid.retailpos.dto.PermissionRequest;
import com.zahid.retailpos.dto.RoleRequest;
import com.zahid.retailpos.dto.RoleResponse;
import com.zahid.retailpos.entity.*;
import com.zahid.retailpos.exception.DuplicateResourceException;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.*;
import com.zahid.retailpos.security.TenantContext;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;



@RestController
@RequestMapping("/api/admin/rbac")
@CrossOrigin(origins = "http://localhost:4200")
public class RbacController {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final MenuRepository menuRepository;
    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    public RbacController(RoleRepository roleRepository,
                          PermissionRepository permissionRepository,
                          MenuRepository menuRepository,
                          ShopRepository shopRepository,
                          UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.menuRepository = menuRepository;
        this.shopRepository = shopRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    public ResponseEntity<ApiResponse<List<Permission>>> getAllPermissions() {
        return ResponseEntity.ok(ApiResponse.ok("Permissions fetched", permissionRepository.findAll()));
    }

    @GetMapping("/menus")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    public ResponseEntity<ApiResponse<List<MenuTreeResponse>>> getAllMenusTree() {
        List<Menu> allActive = menuRepository.findByActiveTrueOrderByDisplayOrderAsc();
        return ResponseEntity.ok(ApiResponse.ok("Menu tree fetched", buildMenuTree(allActive)));
    }

    @GetMapping("/my-menus")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<MenuTreeResponse>>> getMyMenus(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<Menu> assignedMenus = user.getRole().getMenus().stream()
                .filter(Menu::isActive)
                .sorted(Comparator.comparingInt(Menu::getDisplayOrder))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("User menus fetched", buildMenuTree(assignedMenus)));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getShopRoles() {
        Long shopId = TenantContext.getCurrentShopId();
        List<RoleResponse> roles = roleRepository.findByShopIdAndActiveTrue(shopId).stream()
                .map(this::toRoleResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Shop roles fetched", roles));
    }

    @PostMapping("/roles")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(@Valid @RequestBody RoleRequest request) {
        Long shopId = TenantContext.getCurrentShopId();
        String normalizedName = request.getName().trim().toUpperCase();

        if (roleRepository.existsByShopIdAndName(shopId, normalizedName)) {
            throw new DuplicateResourceException("Role '" + normalizedName + "' already exists in this shop");
        }

        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));

        Role role = new Role();
        role.setShop(shop);
        role.setName(normalizedName);
        role.setDescription(request.getDescription());
        applyPermissionsAndMenus(role, request);

        Role saved = roleRepository.save(role);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Role created successfully", toRoleResponse(saved)));
    }

    @PutMapping("/roles/{roleId}")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
            @PathVariable Long roleId,
            @Valid @RequestBody RoleRequest request) {
        Long shopId = TenantContext.getCurrentShopId();
        Role role = roleRepository.findById(roleId)
                .filter(Role::isActive)
                .filter(r -> r.getShop() != null && r.getShop().getId().equals(shopId))
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        role.setName(request.getName().trim().toUpperCase());
        role.setDescription(request.getDescription());
        applyPermissionsAndMenus(role, request);

        Role updated = roleRepository.save(role);
        return ResponseEntity.ok(ApiResponse.ok("Role permissions and menus updated", toRoleResponse(updated)));
    }

    private void applyPermissionsAndMenus(Role role, RoleRequest request) {
        if (request.getPermissionIds() != null) {
            role.setPermissions(new HashSet<>(permissionRepository.findAllById(request.getPermissionIds())));
        }
        if (request.getMenuIds() != null) {
            role.setMenus(new HashSet<>(menuRepository.findAllById(request.getMenuIds())));
        }
    }

    private RoleResponse toRoleResponse(Role role) {
        RoleResponse res = new RoleResponse();
        res.setId(role.getId());
        res.setName(role.getName());
        res.setDescription(role.getDescription());
        res.setPermissionIds(role.getPermissions().stream().map(Permission::getId).sorted().toList());
        res.setPermissionCodes(role.getPermissions().stream().map(Permission::getCode).sorted().toList());
        res.setMenuIds(role.getMenus().stream().map(Menu::getId).sorted().toList());
        return res;
    }

    private List<MenuTreeResponse> buildMenuTree(List<Menu> menus) {
        Map<Long, MenuTreeResponse> nodeMap = new LinkedHashMap<>();
        for (Menu m : menus) {
            MenuTreeResponse node = new MenuTreeResponse();
            node.setId(m.getId());
            node.setTitle(m.getTitle());
            node.setRoutePath(m.getRoutePath());
            node.setIcon(m.getIcon());
            node.setDisplayOrder(m.getDisplayOrder());
            nodeMap.put(m.getId(), node);
        }

        List<MenuTreeResponse> roots = new ArrayList<>();
        for (Menu m : menus) {
            MenuTreeResponse current = nodeMap.get(m.getId());
            if (m.getParent() != null && nodeMap.containsKey(m.getParent().getId())) {
                nodeMap.get(m.getParent().getId()).getSubmenus().add(current);
            } else if (m.getParent() == null) {
                roots.add(current);
            }
        }
        return roots;
    }
    
 // ==================== DYNAMIC PERMISSION CRUD ====================

    @PostMapping("/permissions")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<Permission>> createPermission(@Valid @RequestBody PermissionRequest request) {
        String normalizedCode = request.getCode().trim().toUpperCase();
        if (permissionRepository.existsByCode(normalizedCode)) {
            throw new DuplicateResourceException("Permission code '" + normalizedCode + "' already exists");
        }

        Permission permission = new Permission(
                normalizedCode,
                request.getHttpMethod().trim().toUpperCase(),
                request.getApiPattern().trim(),
                request.getModuleName().trim(),
                request.getDescription()
        );
        Permission saved = permissionRepository.save(permission);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Permission created successfully", saved));
    }

    @PutMapping("/permissions/{id}")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<Permission>> updatePermission(
            @PathVariable Long id,
            @Valid @RequestBody PermissionRequest request) {
        Permission existing = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with id: " + id));

        existing.setCode(request.getCode().trim().toUpperCase());
        existing.setHttpMethod(request.getHttpMethod().trim().toUpperCase());
        existing.setApiPattern(request.getApiPattern().trim());
        existing.setModuleName(request.getModuleName().trim());
        existing.setDescription(request.getDescription());

        return ResponseEntity.ok(ApiResponse.ok("Permission updated successfully", permissionRepository.save(existing)));
    }

    @DeleteMapping("/permissions/{id}")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deletePermission(@PathVariable Long id) {
        Permission existing = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found with id: " + id));
        permissionRepository.delete(existing);
        return ResponseEntity.ok(ApiResponse.ok("Permission deleted successfully", null));
    }

    // ==================== DYNAMIC MENU & SUBMENU CRUD ====================

    @PostMapping("/menus")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<MenuTreeResponse>> createMenu(@Valid @RequestBody MenuRequest request) {
        Menu menu = new Menu();
        menu.setTitle(request.getTitle().trim());
        menu.setRoutePath(request.getRoutePath());
        menu.setIcon(request.getIcon());
        menu.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);

        if (request.getParentId() != null) {
            Menu parent = menuRepository.findById(request.getParentId())
                    .filter(Menu::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent menu not found with id: " + request.getParentId()));
            menu.setParent(parent);
        }

        Menu saved = menuRepository.save(menu);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Menu created successfully", toMenuNode(saved)));
    }

    @PutMapping("/menus/{id}")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<MenuTreeResponse>> updateMenu(
            @PathVariable Long id,
            @Valid @RequestBody MenuRequest request) {
        Menu existing = menuRepository.findById(id)
                .filter(Menu::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with id: " + id));

        existing.setTitle(request.getTitle().trim());
        existing.setRoutePath(request.getRoutePath());
        existing.setIcon(request.getIcon());
        if (request.getDisplayOrder() != null) {
            existing.setDisplayOrder(request.getDisplayOrder());
        }

        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new IllegalArgumentException("A menu cannot be its own parent");
            }
            Menu parent = menuRepository.findById(request.getParentId())
                    .filter(Menu::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent menu not found with id: " + request.getParentId()));
            existing.setParent(parent);
        } else {
            existing.setParent(null);
        }

        Menu updated = menuRepository.save(existing);
        return ResponseEntity.ok(ApiResponse.ok("Menu updated successfully", toMenuNode(updated)));
    }

    @DeleteMapping("/menus/{id}")
    @PreAuthorize("hasAuthority('RBAC_MANAGE')")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteMenu(@PathVariable Long id) {
        Menu existing = menuRepository.findById(id)
                .filter(Menu::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with id: " + id));
        existing.setActive(false); // Soft delete preserves historical role mappings safely
        menuRepository.save(existing);
        return ResponseEntity.ok(ApiResponse.ok("Menu deactivated successfully", null));
    }

    private MenuTreeResponse toMenuNode(Menu m) {
        MenuTreeResponse node = new MenuTreeResponse();
        node.setId(m.getId());
        node.setTitle(m.getTitle());
        node.setRoutePath(m.getRoutePath());
        node.setIcon(m.getIcon());
        node.setDisplayOrder(m.getDisplayOrder());
        return node;
    }
}
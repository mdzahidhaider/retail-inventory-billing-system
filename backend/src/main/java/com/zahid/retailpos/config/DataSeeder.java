package com.zahid.retailpos.config;

import com.zahid.retailpos.entity.*;
import com.zahid.retailpos.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements ApplicationRunner {

    private final ShopRepository shopRepository;
    private final PermissionRepository permissionRepository;
    private final MenuRepository menuRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(ShopRepository shopRepository,
                      PermissionRepository permissionRepository,
                      MenuRepository menuRepository,
                      RoleRepository roleRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.shopRepository = shopRepository;
        this.permissionRepository = permissionRepository;
        this.menuRepository = menuRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // 1. Seed Master Permissions (All protected APIs)
        Permission pView = seedPermission("PRODUCT_VIEW", "GET", "/api/products/**", "Inventory", "View internal product catalog and stock");
        Permission pCreate = seedPermission("PRODUCT_CREATE", "POST", "/api/products/**", "Inventory", "Add new products to inventory");
        Permission pUpdate = seedPermission("PRODUCT_UPDATE", "PUT", "/api/products/**", "Inventory", "Edit existing product details and prices");
        Permission pDelete = seedPermission("PRODUCT_DELETE", "DELETE", "/api/products/**", "Inventory", "Soft-delete products");
        Permission iView = seedPermission("INVOICE_VIEW", "GET", "/api/invoices/**", "Billing", "View generated customer invoices");
        Permission iCreate = seedPermission("INVOICE_CREATE", "POST", "/api/invoices/**", "Billing", "Create POS bills and deduct stock");
        Permission rbacManage = seedPermission("RBAC_MANAGE", "ALL", "/api/admin/rbac/**", "Administration", "Create roles, assign API permissions, and configure menus");
        Permission shopManage = seedPermission("SHOP_MANAGE", "ALL", "/api/admin/shops/**", "Platform", "Onboard and manage tenant shops");
        Permission rView = seedPermission("REPORT_VIEW", "GET", "/api/reports/**", "Analytics", "View sales and low-stock dashboard reports");
        
        
        // 2. Seed Hierarchical Menus & Submenus with Icon names
        Menu dashboardMenu = seedMenu("Dashboard", "/dashboard", "dashboard", null, 1);

        Menu inventoryMenu = seedMenu("Inventory", null, "inventory_2", null, 2);
        Menu productListSub = seedMenu("Product Catalog", "/inventory/products", "list_alt", inventoryMenu, 1);
        Menu lowStockSub = seedMenu("Low Stock Alerts", "/inventory/low-stock", "warning_amber", inventoryMenu, 2);

        Menu billingMenu = seedMenu("POS Billing", null, "point_of_sale", null, 3);
        Menu newBillSub = seedMenu("New Invoice", "/billing/new", "receipt_long", billingMenu, 1);
        Menu billHistorySub = seedMenu("Invoice History", "/billing/history", "history", billingMenu, 2);

        Menu adminMenu = seedMenu("Administration", null, "admin_panel_settings", null, 4);
        Menu roleSub = seedMenu("Roles & Permissions", "/admin/roles", "security", adminMenu, 1);
        Menu menuSub = seedMenu("Menu Management", "/admin/menus", "account_tree", adminMenu, 2);

       
        Shop defaultShop = shopRepository.findByShopCodeAndActiveTrue("SHOP-DEFAULT-01")
                .orElseGet(() -> {
                    Shop s = new Shop();
                    s.setShopCode("SHOP-DEFAULT-01");
                    s.setShopName("Flagship Retail Store");
                    s.setAddress("Patna, Bihar");
                    s.setPhone("+91-8507137211");
                    return shopRepository.save(s);
                });

        
//        Role shopAdminRole = roleRepository.findByShopIdAndName(defaultShop.getId(), "SHOP_ADMIN")
//                .orElseGet(() -> {
//                    Role r = new Role();
//                    r.setShop(defaultShop);
//                    r.setName("SHOP_ADMIN");
//                    r.setDescription("Full shop administrator with inventory, billing, and RBAC control");
//                    r.setPermissions(new HashSet<>(List.of(pView, pCreate, pUpdate, pDelete, iView, iCreate, rbacManage, rView)));
//                    r.setMenus(new HashSet<>(List.of(
//                            dashboardMenu, inventoryMenu, productListSub, lowStockSub,
//                            billingMenu, newBillSub, billHistorySub, adminMenu, roleSub, menuSub
//                    )));
//                    return roleRepository.save(r);
//                });
        
        Role shopAdminRole = roleRepository.findByShopIdAndName(defaultShop.getId(), "SHOP_ADMIN")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setShop(defaultShop);
                    r.setName("SHOP_ADMIN");
                    r.setDescription("Full shop administrator with inventory, billing, and RBAC control");
                    return r;
                });
        shopAdminRole.setPermissions(new HashSet<>(List.of(pView, pCreate, pUpdate, pDelete, iView, iCreate, rbacManage, rView)));
        shopAdminRole.setMenus(new HashSet<>(List.of(
                dashboardMenu, inventoryMenu, productListSub, lowStockSub,
                billingMenu, newBillSub, billHistorySub, adminMenu, roleSub, menuSub
        )));
        shopAdminRole = roleRepository.save(shopAdminRole);

        roleRepository.findByShopIdAndName(defaultShop.getId(), "CASHIER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setShop(defaultShop);
                    r.setName("CASHIER");
                    r.setDescription("Front-counter billing staff with read-only product lookup");
                    r.setPermissions(new HashSet<>(List.of(pView, iView, iCreate)));
                    r.setMenus(new HashSet<>(List.of(
                            dashboardMenu, inventoryMenu, productListSub,
                            billingMenu, newBillSub, billHistorySub
                    )));
                    return roleRepository.save(r);
                });

        // 5. Seed Platform SUPER_ADMIN Role (shop = null)
//        roleRepository.findByShopIsNullAndName("SUPER_ADMIN")
//                .orElseGet(() -> {
//                    Role r = new Role();
//                    r.setShop(null);
//                    r.setName("SUPER_ADMIN");
//                    r.setDescription("Platform owner capable of onboarding new shops");
//                    r.setPermissions(new HashSet<>(Set.of(pView, pCreate, pUpdate, pDelete, iView, iCreate, rbacManage, shopManage, rView)));
//                    return roleRepository.save(r);
//                });
    
        Role superAdminRole = roleRepository.findByShopIsNullAndName("SUPER_ADMIN")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setShop(null);
                    r.setName("SUPER_ADMIN");
                    r.setDescription("Platform owner capable of onboarding new shops");
                    return r;
                });
        superAdminRole.setPermissions(new HashSet<>(Set.of(
                pView, pCreate, pUpdate, pDelete, iView, iCreate, rbacManage, shopManage, rView
        )));
        superAdminRole = roleRepository.save(superAdminRole);

        // 6. Seed Default Shop Admin User
        if (!userRepository.existsByUsername("zahid")) {
            User admin = new User();
            admin.setShop(defaultShop);
            admin.setFullName("Md Zahid Haider");
            admin.setUsername("zahid");
            admin.setEmail("zahid@retailpos.com");
            admin.setPassword(passwordEncoder.encode("password123"));
            admin.setRole(shopAdminRole);
            userRepository.save(admin);
        }
    }

    private Permission seedPermission(String code, String method, String pattern, String module, String desc) {
        return permissionRepository.findByCode(code)
                .orElseGet(() -> permissionRepository.save(new Permission(code, method, pattern, module, desc)));
    }

    private Menu seedMenu(String title, String routePath, String icon, Menu parent, int order) {
        return menuRepository.findByActiveTrueOrderByDisplayOrderAsc().stream()
                .filter(m -> m.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElseGet(() -> {
                    Menu m = new Menu();
                    m.setTitle(title);
                    m.setRoutePath(routePath);
                    m.setIcon(icon);
                    m.setParent(parent);
                    m.setDisplayOrder(order);
                    return menuRepository.save(m);
                });
    }
}
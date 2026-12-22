export type HttpMethodType = 'GET' | 'POST' | 'PUT' | 'DELETE';

export interface EndpointConfig {
  method: HttpMethodType;
  path: string;
  isPublic?: boolean;
  responseType?: 'json' | 'blob';
}

export const API_ENDPOINTS = {
  // Public Catalog (No JWT Required)
  PUBLIC_SHOPS: { method: 'GET', path: '/public/shops', isPublic: true },
  PUBLIC_PRODUCTS: { method: 'GET', path: '/public/products', isPublic: true },

  // Authentication
  AUTH_LOGIN: { method: 'POST', path: '/auth/login', isPublic: true },

  // Dashboard & Reports
  DASHBOARD_SUMMARY: { method: 'GET', path: '/reports/dashboard' },

  // Inventory & Products
  PRODUCTS_LIST: { method: 'GET', path: '/products' },
  PRODUCT_BY_ID: { method: 'GET', path: '/products/{id}' },
  PRODUCT_CREATE: { method: 'POST', path: '/products' },
  PRODUCT_UPDATE: { method: 'PUT', path: '/products/{id}' },
  PRODUCT_DELETE: { method: 'DELETE', path: '/products/{id}' },
  PRODUCT_IMAGE_UPLOAD: { method: 'POST', path: '/products/{id}/image' },

  // POS Billing & Invoices
  INVOICES_LIST: { method: 'GET', path: '/invoices' },
  INVOICE_BY_ID: { method: 'GET', path: '/invoices/{id}' },
  INVOICE_CREATE: { method: 'POST', path: '/invoices' },
  INVOICE_PDF: { method: 'GET', path: '/invoices/{id}/pdf', responseType: 'blob' },

  // Shop Administration (RBAC, Users, Menus)
  STAFF_LIST: { method: 'GET', path: '/admin/users' },
  STAFF_CREATE: { method: 'POST', path: '/admin/users' },
  ROLES_LIST: { method: 'GET', path: '/admin/rbac/roles' },
  ROLE_CREATE: { method: 'POST', path: '/admin/rbac/roles' },
  ROLE_UPDATE: { method: 'PUT', path: '/admin/rbac/roles/{id}' },
  PERMISSIONS_LIST: { method: 'GET', path: '/admin/rbac/permissions' },
  MENUS_LIST: { method: 'GET', path: '/admin/rbac/menus' },

  // Platform Super Admin
  SHOPS_LIST: { method: 'GET', path: '/admin/shops' },
  SHOP_ONBOARD: { method: 'POST', path: '/admin/shops' },

  // Permissions
RBAC_PERMISSIONS:        { method: 'GET',    path: '/admin/rbac/permissions' },
RBAC_PERMISSION_CREATE:  { method: 'POST',   path: '/admin/rbac/permissions' },
RBAC_PERMISSION_UPDATE:  { method: 'PUT',    path: '/admin/rbac/permissions/:id' },
RBAC_PERMISSION_DELETE:  { method: 'DELETE', path: '/admin/rbac/permissions/:id' },

// Menus & Submenus

RBAC_MENUS:              { method: 'GET',    path: '/admin/rbac/menus' },
RBAC_MY_MENUS:           { method: 'GET',    path: '/admin/rbac/my-menus' },
RBAC_MENU_CREATE:        { method: 'POST',   path: '/admin/rbac/menus' },
RBAC_MENU_UPDATE:        { method: 'PUT',    path: '/admin/rbac/menus/:id' },
RBAC_MENU_DELETE:        { method: 'DELETE', path: '/admin/rbac/menus/:id' },

// Roles
RBAC_ROLES:              { method: 'GET',    path: '/admin/rbac/roles' },
RBAC_ROLE_CREATE:        { method: 'POST',   path: '/admin/rbac/roles' },
RBAC_ROLE_UPDATE:        { method: 'PUT',    path: '/admin/rbac/roles/:roleId' },


USERS_LIST:              { method: 'GET',    path: '/admin/users' },
USER_CREATE:             { method: 'POST',   path: '/admin/users' },
USER_UPDATE:             { method: 'PUT',    path: '/admin/users/:id' },

PROFILE_GET:             { method: 'GET',  path: '/profile' },
PROFILE_UPDATE:          { method: 'PUT',  path: '/profile' },
PROFILE_CHANGE_PASSWORD: { method: 'PUT',  path: '/profile/password' },

  
} as const satisfies Record<string, EndpointConfig>;

export type ApiEndpointKey = keyof typeof API_ENDPOINTS;
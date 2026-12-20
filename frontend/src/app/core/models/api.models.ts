export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

// export interface MenuNode {
//   id: number;
//   title: string;
//   routePath: string | null;
//   icon: string | null;
//   displayOrder: number;
//   children: MenuNode[];
// }
export interface MenuNode {
  id: number;
  title: string;
  routePath: string | null;
  icon: string | null;
  displayOrder: number;
  submenus: MenuNode[];
}

export interface AuthSession {
  token: string;
  username: string;
  fullName: string;
  roleName: string;
  shopId: number | null;
  shopCode: string | null;
  shopName: string | null;
  permissions: string[];
  menuTree: MenuNode[];
}

export interface Product {
  id: number;
  sku: string;
  name: string;
  category: string;
  unitPrice: number;
  gstRate: number;
  stockQuantity: number;
  reorderLevel: number;
  imageUrl?: string;
}

export interface InvoiceItemRequest {
  productId: number;
  quantity: number;
}

export interface InvoiceRequest {
  customerName?: string;
  customerPhone?: string;
  discountAmount: number;
  paymentMode: 'CASH' | 'UPI' | 'CARD' | 'SPLIT';
  items: InvoiceItemRequest[];
}
export type VoucherStatus =
  | 'PURCHASED'
  | 'CLAIMED'
  | 'SELECTING'
  | 'FINALIZED'
  | 'SETTLED'
  | 'EXPIRED_REFUNDED';

export type ShipTo = 'GIVER' | 'RECIPIENT';

export interface Voucher {
  id: string;
  giverId: string;
  recipientId: string | null;
  recipientContact: string;
  budgetAmount: number;
  spentAmount: number;
  status: VoucherStatus;
  shipToDefault: ShipTo;
  shipToFinal: ShipTo | null;
  createdAt: string;
  expiresAt: string;
}

export interface AuthUser {
  id: string;
  name: string;
  email: string;
}

export interface AuthResponse {
  token: string;
  user: AuthUser;
}

export type ProductSource = 'CORE_CATALOG' | 'MARKETPLACE';

export interface Product {
  id: string;
  name: string;
  description: string | null;
  price: number;
  imageUrl: string | null;
  category: string | null;
  source: ProductSource;
  stockQuantity: number | null;
}

export interface LineItem {
  productId: string;
  source: ProductSource;
  name: string;
  price: number;
  quantity: number;
  subtotal: number;
}

export interface GiftSelection {
  id: string;
  voucherId: string;
  lineItems: LineItem[];
  runningTotal: number;
  budgetAmount: number;
  remaining: number;
  finalizedAt: string | null;
}

export interface ShippingAddress {
  recipientName: string;
  line1: string;
  line2?: string;
  city: string;
  state: string;
  postalCode: string;
  country: string;
}

export interface FinalizeResponse {
  voucher: Voucher;
  order: {
    id: string;
    status: string;
    coreItemCount: number;
    marketplaceItemCount: number;
  };
  refund: { id: string; amount: number } | null;
}

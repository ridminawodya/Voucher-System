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

import { create } from 'zustand';
import { apiFetch, ApiError } from '../lib/api';
import type { GiftSelection } from '../lib/types';

interface CartState {
  selection: GiftSelection | null;
  isLoading: boolean;
  error: string | null;
  load: (voucherId: string) => Promise<void>;
  addItem: (voucherId: string, productId: string, quantity?: number) => Promise<void>;
  removeItem: (voucherId: string, productId: string) => Promise<void>;
  updateQuantity: (voucherId: string, productId: string, quantity: number) => Promise<void>;
}

export const useCartStore = create<CartState>((set) => ({
  selection: null,
  isLoading: false,
  error: null,

  load: async (voucherId) => {
    set({ isLoading: true, error: null });
    try {
      const selection = await apiFetch<GiftSelection>(`/api/vouchers/${voucherId}/cart`);
      set({ selection, isLoading: false });
    } catch (err) {
      set({ error: err instanceof ApiError ? err.message : 'Could not load cart', isLoading: false });
    }
  },

  addItem: async (voucherId, productId, quantity = 1) => {
    set({ error: null });
    try {
      const selection = await apiFetch<GiftSelection>(`/api/vouchers/${voucherId}/cart/items`, {
        method: 'POST',
        body: { productId, quantity },
      });
      set({ selection });
    } catch (err) {
      set({ error: err instanceof ApiError ? err.message : 'Could not add item' });
      throw err;
    }
  },

  removeItem: async (voucherId, productId) => {
    set({ error: null });
    try {
      const selection = await apiFetch<GiftSelection>(
        `/api/vouchers/${voucherId}/cart/items/${productId}`,
        { method: 'DELETE' }
      );
      set({ selection });
    } catch (err) {
      set({ error: err instanceof ApiError ? err.message : 'Could not remove item' });
      throw err;
    }
  },

  updateQuantity: async (voucherId, productId, quantity) => {
    set({ error: null });
    try {
      const selection = await apiFetch<GiftSelection>(
        `/api/vouchers/${voucherId}/cart/items/${productId}?quantity=${quantity}`,
        { method: 'PUT' }
      );
      set({ selection });
    } catch (err) {
      set({ error: err instanceof ApiError ? err.message : 'Could not update quantity' });
      throw err;
    }
  },
}));

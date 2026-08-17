import { useEffect, useState, useCallback } from 'react';
import { View, Text, Pressable, ActivityIndicator, ScrollView } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { useAuthStore } from '../../../../stores/authStore';
import { apiFetch, getToken, ApiError } from '../../../../lib/api';
import type { Voucher } from '../../../../lib/types';

function daysUntil(dateIso: string): number {
  const ms = new Date(dateIso).getTime() - Date.now();
  return Math.max(0, Math.ceil(ms / (1000 * 60 * 60 * 24)));
}

function currency(amount: number): string {
  return `$${amount.toFixed(2)}`;
}

export default function VoucherClaimScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const user = useAuthStore((s) => s.user);

  const [voucher, setVoucher] = useState<Voucher | null>(null);
  const [status, setStatus] = useState<'checking-auth' | 'loading' | 'claiming' | 'ready' | 'error'>(
    'checking-auth'
  );
  const [error, setError] = useState<string | null>(null);

  const loadVoucher = useCallback(async () => {
    setStatus('loading');
    try {
      const data = await apiFetch<Voucher>(`/api/vouchers/${id}`);
      setVoucher(data);
      setStatus('ready');
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Could not load this voucher.');
      setStatus('error');
    }
  }, [id]);

  useEffect(() => {
    (async () => {
      const token = await getToken();
      if (!token) {
        router.replace({ pathname: '/(recipient)/login', params: { redirect: `/voucher/${id}` } });
        return;
      }
      loadVoucher();
    })();
  }, [id, loadVoucher]);

  const handleClaim = async () => {
    setStatus('claiming');
    try {
      const data = await apiFetch<Voucher>(`/api/vouchers/${id}/claim`, { method: 'POST' });
      setVoucher(data);
      setStatus('ready');
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Could not claim this voucher.');
      setStatus('error');
    }
  };

  if (status === 'checking-auth' || status === 'loading') {
    return (
      <View className="flex-1 bg-paper items-center justify-center">
        <ActivityIndicator color="#1F6F5C" />
      </View>
    );
  }

  if (status === 'error') {
    return (
      <View className="flex-1 bg-paper items-center justify-center px-6 gap-3">
        <Text className="text-warn text-center">{error}</Text>
        <Pressable onPress={loadVoucher}>
          <Text className="text-accent">Try again</Text>
        </Pressable>
      </View>
    );
  }

  if (!voucher) return null;

  const unclaimed = voucher.status === 'PURCHASED';
  const remaining = voucher.budgetAmount - voucher.spentAmount;

  return (
    <ScrollView className="flex-1 bg-paper" contentContainerClassName="px-6 py-10 gap-6">
      <View className="gap-1">
        <Text className="text-sm text-accent uppercase tracking-wide">Gift voucher</Text>
        <Text className="text-3xl font-semibold text-ink">{currency(voucher.budgetAmount)}</Text>
        <Text className="text-neutral">
          {unclaimed ? 'Waiting for you to claim it' : `${currency(remaining)} remaining to spend`}
        </Text>
      </View>

      <View className="bg-white/60 border border-neutral/20 rounded-xl p-4 gap-2">
        <View className="flex-row justify-between">
          <Text className="text-neutral">Status</Text>
          <Text className="text-ink font-medium">{voucher.status.replace('_', ' ')}</Text>
        </View>
        <View className="flex-row justify-between">
          <Text className="text-neutral">Expires in</Text>
          <Text className="text-ink font-medium">{daysUntil(voucher.expiresAt)} days</Text>
        </View>
        <View className="flex-row justify-between">
          <Text className="text-neutral">Default delivery</Text>
          <Text className="text-ink font-medium">
            {voucher.shipToDefault === 'GIVER' ? 'Back to giver' : 'To you'}
          </Text>
        </View>
      </View>

      {unclaimed ? (
        <Pressable
          className="bg-accent rounded-lg py-3.5 items-center"
          onPress={handleClaim}
          disabled={status === 'claiming'}
        >
          {status === 'claiming' ? (
            <ActivityIndicator color="white" />
          ) : (
            <Text className="text-white font-semibold">Claim this voucher</Text>
          )}
        </Pressable>
      ) : (
        <Pressable
          className="bg-accent rounded-lg py-3.5 items-center"
          onPress={() => router.push(`/voucher/${voucher.id}/catalog`)}
        >
          <Text className="text-white font-semibold">Start choosing your gift</Text>
        </Pressable>
      )}
    </ScrollView>
  );
}

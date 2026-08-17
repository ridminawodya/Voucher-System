import { useEffect, useState, useCallback } from 'react';
import { View, Text, Pressable, ActivityIndicator, FlatList } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { apiFetch, ApiError } from '../../../../lib/api';
import { useCartStore } from '../../../../stores/cartStore';
import type { Product, ProductSource } from '../../../../lib/types';

function currency(amount: number): string {
  return `$${amount.toFixed(2)}`;
}

const FILTERS: { label: string; value: ProductSource | null }[] = [
  { label: 'All', value: null },
  { label: 'Curated', value: 'CORE_CATALOG' },
  { label: 'Marketplace', value: 'MARKETPLACE' },
];

export default function CatalogScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const { selection, load, addItem } = useCartStore();

  const [products, setProducts] = useState<Product[]>([]);
  const [filter, setFilter] = useState<ProductSource | null>(null);
  const [status, setStatus] = useState<'loading' | 'ready' | 'error'>('loading');
  const [error, setError] = useState<string | null>(null);
  const [addingId, setAddingId] = useState<string | null>(null);

  const loadProducts = useCallback(async (source: ProductSource | null) => {
    setStatus('loading');
    try {
      const query = source ? `?source=${source}` : '';
      const data = await apiFetch<Product[]>(`/api/products${query}`);
      setProducts(data);
      setStatus('ready');
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Could not load the catalog.');
      setStatus('error');
    }
  }, []);

  useEffect(() => {
    loadProducts(filter);
  }, [filter, loadProducts]);

  useEffect(() => {
    if (id) load(id);
  }, [id, load]);

  const handleAdd = async (productId: string) => {
    if (!id) return;
    setAddingId(productId);
    try {
      await addItem(id, productId);
    } catch {
      // error surfaced via cart store state
    } finally {
      setAddingId(null);
    }
  };

  const remaining = selection?.remaining ?? null;
  const cartError = useCartStore((s) => s.error);

  return (
    <View className="flex-1 bg-paper">
      <View className="px-6 pt-14 pb-3 gap-3">
        <Text className="text-2xl font-semibold text-ink">Choose your gift</Text>
        {remaining !== null && (
          <Text className="text-neutral">{currency(remaining)} left to spend</Text>
        )}

        <View className="flex-row gap-2">
          {FILTERS.map((f) => (
            <Pressable
              key={f.label}
              onPress={() => setFilter(f.value)}
              className={`px-3.5 py-2 rounded-full border ${
                filter === f.value ? 'bg-accent border-accent' : 'border-neutral/30'
              }`}
            >
              <Text className={filter === f.value ? 'text-white text-sm' : 'text-ink text-sm'}>
                {f.label}
              </Text>
            </Pressable>
          ))}
        </View>

        {cartError && <Text className="text-warn text-sm">{cartError}</Text>}
      </View>

      {status === 'loading' ? (
        <View className="flex-1 items-center justify-center">
          <ActivityIndicator color="#1F6F5C" />
        </View>
      ) : status === 'error' ? (
        <View className="flex-1 items-center justify-center px-6 gap-3">
          <Text className="text-warn text-center">{error}</Text>
          <Pressable onPress={() => loadProducts(filter)}>
            <Text className="text-accent">Try again</Text>
          </Pressable>
        </View>
      ) : (
        <FlatList
          data={products}
          keyExtractor={(item) => item.id}
          contentContainerClassName="px-6 pb-28 gap-3"
          ListEmptyComponent={
            <Text className="text-neutral text-center mt-10">No items in this category yet.</Text>
          }
          renderItem={({ item }) => {
            const inCart = selection?.lineItems.some((li) => li.productId === item.id);
            return (
              <View className="flex-row items-center justify-between border border-neutral/20 bg-white/60 rounded-xl px-4 py-3.5">
                <View className="flex-1 pr-3 gap-0.5">
                  <Text className="text-ink font-medium">{item.name}</Text>
                  {item.description && (
                    <Text className="text-neutral text-sm" numberOfLines={1}>
                      {item.description}
                    </Text>
                  )}
                  <Text className="text-accent font-semibold mt-1">{currency(item.price)}</Text>
                </View>
                <Pressable
                  className={`px-4 py-2 rounded-lg ${inCart ? 'bg-good/15' : 'bg-accent'}`}
                  onPress={() => handleAdd(item.id)}
                  disabled={addingId === item.id}
                >
                  {addingId === item.id ? (
                    <ActivityIndicator size="small" color={inCart ? '#2C7A4B' : 'white'} />
                  ) : (
                    <Text className={inCart ? 'text-good font-medium' : 'text-white font-medium'}>
                      {inCart ? 'Added' : 'Add'}
                    </Text>
                  )}
                </Pressable>
              </View>
            );
          }}
        />
      )}

      {selection && selection.lineItems.length > 0 && (
        <Pressable
          className="absolute bottom-8 left-6 right-6 bg-ink rounded-xl px-5 py-4 flex-row items-center justify-between"
          onPress={() => router.push(`/voucher/${id}/cart`)}
        >
          <Text className="text-white font-medium">
            {selection.lineItems.length} item{selection.lineItems.length === 1 ? '' : 's'} · {currency(selection.runningTotal)}
          </Text>
          <Text className="text-white font-semibold">View cart →</Text>
        </Pressable>
      )}
    </View>
  );
}

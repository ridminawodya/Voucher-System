import { useEffect } from 'react';
import { View, Text, Pressable, ActivityIndicator, FlatList } from 'react-native';
import { router, useLocalSearchParams } from 'expo-router';
import { useCartStore } from '../../../../stores/cartStore';

function currency(amount: number): string {
  return `$${amount.toFixed(2)}`;
}

export default function CartScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const { selection, isLoading, error, load, updateQuantity, removeItem } = useCartStore();

  useEffect(() => {
    if (id) load(id);
  }, [id, load]);

  if (isLoading && !selection) {
    return (
      <View className="flex-1 bg-paper items-center justify-center">
        <ActivityIndicator color="#1F6F5C" />
      </View>
    );
  }

  const items = selection?.lineItems ?? [];

  return (
    <View className="flex-1 bg-paper">
      <View className="px-6 pt-14 pb-4 gap-1">
        <Text className="text-2xl font-semibold text-ink">Your cart</Text>
        {selection && (
          <Text className="text-neutral">
            {currency(selection.runningTotal)} of {currency(selection.budgetAmount)} used
          </Text>
        )}
        {error && <Text className="text-warn text-sm mt-1">{error}</Text>}
      </View>

      <FlatList
        data={items}
        keyExtractor={(item) => item.productId}
        contentContainerClassName="px-6 gap-3 pb-4"
        ListEmptyComponent={
          <View className="items-center mt-10 gap-3">
            <Text className="text-neutral text-center">Your cart is empty.</Text>
            <Pressable onPress={() => router.push(`/voucher/${id}/catalog`)}>
              <Text className="text-accent">Browse the catalog</Text>
            </Pressable>
          </View>
        }
        renderItem={({ item }) => (
          <View className="border border-neutral/20 bg-white/60 rounded-xl px-4 py-3.5 gap-2">
            <View className="flex-row justify-between">
              <Text className="text-ink font-medium flex-1 pr-3">{item.name}</Text>
              <Text className="text-accent font-semibold">{currency(item.subtotal)}</Text>
            </View>
            <View className="flex-row items-center justify-between">
              <View className="flex-row items-center gap-3">
                <Pressable
                  className="w-8 h-8 rounded-full border border-neutral/30 items-center justify-center"
                  onPress={() => id && updateQuantity(id, item.productId, item.quantity - 1)}
                >
                  <Text className="text-ink text-lg leading-none">−</Text>
                </Pressable>
                <Text className="text-ink w-6 text-center">{item.quantity}</Text>
                <Pressable
                  className="w-8 h-8 rounded-full border border-neutral/30 items-center justify-center"
                  onPress={() => id && updateQuantity(id, item.productId, item.quantity + 1)}
                >
                  <Text className="text-ink text-lg leading-none">+</Text>
                </Pressable>
              </View>
              <Pressable onPress={() => id && removeItem(id, item.productId)}>
                <Text className="text-warn text-sm">Remove</Text>
              </Pressable>
            </View>
          </View>
        )}
      />

      {items.length > 0 && (
        <View className="px-6 pb-8 pt-2 gap-3">
          <View className="flex-row justify-between">
            <Text className="text-neutral">Remaining budget</Text>
            <Text className="text-ink font-medium">{currency(selection?.remaining ?? 0)}</Text>
          </View>
          <Pressable
            className="bg-accent rounded-lg py-3.5 items-center"
            onPress={() => router.push(`/voucher/${id}/checkout`)}
          >
            <Text className="text-white font-semibold">Continue</Text>
          </Pressable>
        </View>
      )}
    </View>
  );
}

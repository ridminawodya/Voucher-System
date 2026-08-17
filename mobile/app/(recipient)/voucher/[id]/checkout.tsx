import { useEffect, useState } from 'react';
import { View, Text, TextInput, Pressable, ActivityIndicator, ScrollView } from 'react-native';
import { useForm, Controller, type Control } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { router, useLocalSearchParams } from 'expo-router';
import { apiFetch, ApiError } from '../../../../lib/api';
import { shippingAddressSchema, type ShippingAddressInput } from '../../../../lib/validation';
import type { FinalizeResponse, ShipTo, Voucher } from '../../../../lib/types';

function currency(amount: number): string {
  return `$${amount.toFixed(2)}`;
}

export default function CheckoutScreen() {
  const { id } = useLocalSearchParams<{ id: string }>();

  const [voucher, setVoucher] = useState<Voucher | null>(null);
  const [shipTo, setShipTo] = useState<ShipTo | null>(null);
  const [status, setStatus] = useState<'loading' | 'ready' | 'saving-ship-to' | 'finalizing' | 'error'>(
    'loading'
  );
  const [error, setError] = useState<string | null>(null);
  const [finalizeResult, setFinalizeResult] = useState<FinalizeResponse | null>(null);

  const {
    control,
    handleSubmit,
    formState: { errors },
  } = useForm<ShippingAddressInput>({ resolver: zodResolver(shippingAddressSchema) });

  useEffect(() => {
    if (!id) return;
    (async () => {
      try {
        const v = await apiFetch<Voucher>(`/api/vouchers/${id}`);
        setVoucher(v);
        setShipTo(v.shipToFinal ?? v.shipToDefault);
        setStatus('ready');
      } catch (err) {
        setError(err instanceof ApiError ? err.message : 'Could not load this voucher.');
        setStatus('error');
      }
    })();
  }, [id]);

  const chooseShipTo = async (choice: ShipTo) => {
    if (!id) return;
    setShipTo(choice);
    setStatus('saving-ship-to');
    try {
      const v = await apiFetch<Voucher>(`/api/vouchers/${id}/ship-to`, {
        method: 'POST',
        body: { shipTo: choice },
      });
      setVoucher(v);
      setStatus('ready');
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Could not save delivery choice.');
      setStatus('ready');
    }
  };

  const onFinalize = async (address?: ShippingAddressInput) => {
    if (!id) return;
    setStatus('finalizing');
    setError(null);
    try {
      const result = await apiFetch<FinalizeResponse>(`/api/vouchers/${id}/finalize`, {
        method: 'POST',
        body: address ? { shipToAddress: address } : {},
      });
      setFinalizeResult(result);
      setStatus('ready');
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Could not finalize your gift.');
      setStatus('ready');
    }
  };

  if (status === 'loading') {
    return (
      <View className="flex-1 bg-paper items-center justify-center">
        <ActivityIndicator color="#1F6F5C" />
      </View>
    );
  }

  if (finalizeResult) {
    return (
      <View className="flex-1 bg-paper items-center justify-center px-6 gap-4">
        <Text className="text-2xl font-semibold text-ink text-center">You're all set 🎁</Text>
        <Text className="text-neutral text-center">
          Your gift is being packed and will ship to{' '}
          {finalizeResult.voucher.shipToFinal === 'GIVER' ? 'the giver' : 'you'}.
        </Text>
        {finalizeResult.refund && (
          <Text className="text-neutral text-center">
            {currency(finalizeResult.refund.amount)} was refunded to the giver for what you didn't spend.
          </Text>
        )}
        <Pressable className="bg-accent rounded-lg py-3.5 px-6 items-center mt-2" onPress={() => router.replace('/')}>
          <Text className="text-white font-semibold">Done</Text>
        </Pressable>
      </View>
    );
  }

  if (!voucher) {
    return (
      <View className="flex-1 bg-paper items-center justify-center px-6">
        <Text className="text-warn text-center">{error}</Text>
      </View>
    );
  }

  const needsAddress = shipTo === 'RECIPIENT';

  return (
    <ScrollView className="flex-1 bg-paper" contentContainerClassName="px-6 pt-14 pb-10 gap-6">
      <Text className="text-2xl font-semibold text-ink">Delivery</Text>

      <View className="gap-3">
        <Pressable
          onPress={() => chooseShipTo('RECIPIENT')}
          className={`border rounded-xl px-4 py-3.5 ${
            shipTo === 'RECIPIENT' ? 'border-accent bg-accent/5' : 'border-neutral/25'
          }`}
        >
          <Text className="text-ink font-medium">Ship to me</Text>
          <Text className="text-neutral text-sm mt-0.5">Have it delivered to your address</Text>
        </Pressable>

        <Pressable
          onPress={() => chooseShipTo('GIVER')}
          className={`border rounded-xl px-4 py-3.5 ${
            shipTo === 'GIVER' ? 'border-accent bg-accent/5' : 'border-neutral/25'
          }`}
        >
          <Text className="text-ink font-medium">Ship back to the giver</Text>
          <Text className="text-neutral text-sm mt-0.5">
            They can hand it to you in person
            {voucher.shipToDefault === 'GIVER' ? ' — their original choice' : ''}
          </Text>
        </Pressable>

        {shipTo && shipTo !== voucher.shipToDefault && (
          <Text className="text-amber text-sm">
            The giver will be notified that you changed the delivery choice.
          </Text>
        )}
      </View>

      {needsAddress && (
        <View className="gap-4">
          <Text className="text-lg font-semibold text-ink">Your address</Text>

          <Field control={control} name="recipientName" label="Full name" error={errors.recipientName?.message} />
          <Field control={control} name="line1" label="Address line 1" error={errors.line1?.message} />
          <Field control={control} name="line2" label="Address line 2 (optional)" error={errors.line2?.message} />
          <View className="flex-row gap-3">
            <View className="flex-1">
              <Field control={control} name="city" label="City" error={errors.city?.message} />
            </View>
            <View className="flex-1">
              <Field control={control} name="state" label="State" error={errors.state?.message} />
            </View>
          </View>
          <View className="flex-row gap-3">
            <View className="flex-1">
              <Field control={control} name="postalCode" label="Postal code" error={errors.postalCode?.message} />
            </View>
            <View className="flex-1">
              <Field control={control} name="country" label="Country" error={errors.country?.message} />
            </View>
          </View>
        </View>
      )}

      {error && <Text className="text-warn text-sm">{error}</Text>}

      <Pressable
        className="bg-accent rounded-lg py-3.5 items-center"
        disabled={!shipTo || status === 'finalizing'}
        onPress={needsAddress ? handleSubmit((values) => onFinalize(values)) : () => onFinalize()}
      >
        {status === 'finalizing' ? (
          <ActivityIndicator color="white" />
        ) : (
          <Text className="text-white font-semibold">Confirm and send gift</Text>
        )}
      </Pressable>
    </ScrollView>
  );
}

function Field({
  control,
  name,
  label,
  error,
}: {
  control: Control<ShippingAddressInput>;
  name: keyof ShippingAddressInput;
  label: string;
  error?: string;
}) {
  return (
    <View className="gap-1.5">
      <Text className="text-sm text-neutral">{label}</Text>
      <Controller
        control={control}
        name={name}
        render={({ field: { onChange, value, onBlur } }) => (
          <TextInput
            className="border border-neutral/30 rounded-lg px-4 py-3 text-ink"
            onChangeText={onChange}
            onBlur={onBlur}
            value={value ?? ''}
          />
        )}
      />
      {error && <Text className="text-warn text-sm">{error}</Text>}
    </View>
  );
}

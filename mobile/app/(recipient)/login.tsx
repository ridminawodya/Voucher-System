import { useState } from 'react';
import { View, Text, TextInput, Pressable, ActivityIndicator } from 'react-native';
import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { router, useLocalSearchParams } from 'expo-router';
import { useAuthStore } from '../../stores/authStore';
import { loginSchema, type LoginInput } from '../../lib/validation';

export default function LoginScreen() {
  const { redirect } = useLocalSearchParams<{ redirect?: string }>();
  const login = useAuthStore((s) => s.login);
  const [submitError, setSubmitError] = useState<string | null>(null);

  const {
    control,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginInput>({ resolver: zodResolver(loginSchema) });

  const onSubmit = async (values: LoginInput) => {
    setSubmitError(null);
    try {
      await login(values.email, values.password);
      router.replace(redirect ?? '/');
    } catch {
      setSubmitError('That email and password combination doesn’t match.');
    }
  };

  return (
    <View className="flex-1 bg-paper px-6 justify-center gap-5">
      <View className="mb-4">
        <Text className="text-2xl font-semibold text-ink mb-1">Welcome back</Text>
        <Text className="text-neutral">Sign in to view your gift voucher.</Text>
      </View>

      <View className="gap-1.5">
        <Text className="text-sm text-neutral">Email</Text>
        <Controller
          control={control}
          name="email"
          render={({ field: { onChange, value, onBlur } }) => (
            <TextInput
              className="border border-neutral/30 rounded-lg px-4 py-3 text-ink"
              placeholder="you@example.com"
              autoCapitalize="none"
              keyboardType="email-address"
              onChangeText={onChange}
              onBlur={onBlur}
              value={value}
            />
          )}
        />
        {errors.email && <Text className="text-warn text-sm">{errors.email.message}</Text>}
      </View>

      <View className="gap-1.5">
        <Text className="text-sm text-neutral">Password</Text>
        <Controller
          control={control}
          name="password"
          render={({ field: { onChange, value, onBlur } }) => (
            <TextInput
              className="border border-neutral/30 rounded-lg px-4 py-3 text-ink"
              placeholder="••••••••"
              secureTextEntry
              onChangeText={onChange}
              onBlur={onBlur}
              value={value}
            />
          )}
        />
        {errors.password && <Text className="text-warn text-sm">{errors.password.message}</Text>}
      </View>

      {submitError && <Text className="text-warn text-sm">{submitError}</Text>}

      <Pressable
        className="bg-accent rounded-lg py-3.5 items-center mt-2"
        onPress={handleSubmit(onSubmit)}
        disabled={isSubmitting}
      >
        {isSubmitting ? (
          <ActivityIndicator color="white" />
        ) : (
          <Text className="text-white font-semibold">Sign in</Text>
        )}
      </Pressable>

      <Pressable
        onPress={() =>
          router.replace({ pathname: '/(recipient)/register', params: { redirect } })
        }
      >
        <Text className="text-center text-accent">Don’t have an account? Create one</Text>
      </Pressable>
    </View>
  );
}

import React, { useState } from 'react';
import { StyleSheet, Text, View, TextInput, TouchableOpacity, Alert, ActivityIndicator } from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { Ionicons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';
import { fetchLogin } from '../services/api/auth';

interface LoginScreenProps {
  onLoginSuccess: () => void;
}

export default function LoginScreen({ onLoginSuccess }: LoginScreenProps) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [isRemember, setIsRemember] = useState(false);
  const [loading, setLoading] = useState(false);

  const handleLogin = async () => {
    if (!email || !password) {
      Alert.alert('Lỗi', 'Vui lòng nhập tài khoản và mật khẩu');
      return;
    }

    try {
      setLoading(true);
      const res = await fetchLogin({ email, password });
      const token = res.data?.accessToken || res.data?.token || res.accessToken || res.token;
      const refreshToken = res.data?.refreshToken || res.refreshToken;
      
      if (token) {
        await AsyncStorage.setItem('accessToken', token);
        if (refreshToken) {
          await AsyncStorage.setItem('refreshToken', refreshToken);
        }
        onLoginSuccess();
      } else {
        throw new Error('Tài khoản hoặc mật khẩu không chính xác');
      }
    } catch (error: any) {
      const { URL_LOGIN } = require('../constants/url');
      const errDetail = error.response ? JSON.stringify(error.response.data) : error.message;
      Alert.alert('Đăng nhập thất bại', `URL: ${URL_LOGIN}\nLỗi: ${errDetail}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={styles.container}>
      <View style={styles.formContainer}>
        {/* Logo and App Name */}
        <View style={styles.logoContainer}>
          <Ionicons name="shirt" size={60} color={COLORS.primary} />
          <Text style={styles.appName}>Elora Fashion</Text>
        </View>

        <Text style={styles.title}>Đăng Nhập</Text>

        <TextInput
          style={styles.input}
          placeholder="Tài khoản"
          value={email}
          onChangeText={setEmail}
          keyboardType="email-address"
          autoCapitalize="none"
          placeholderTextColor="#9ca3af"
        />

        <TextInput
          style={styles.input}
          placeholder="Mật khẩu"
          value={password}
          onChangeText={setPassword}
          secureTextEntry
          placeholderTextColor="#9ca3af"
        />

        <View style={styles.optionsRow}>
          <TouchableOpacity 
            style={styles.checkboxContainer} 
            onPress={() => setIsRemember(!isRemember)}
          >
            <Ionicons 
              name={isRemember ? "checkbox" : "square-outline"} 
              size={20} 
              color={isRemember ? COLORS.primary : COLORS.textLight} 
            />
            <Text style={styles.checkboxText}>Ghi nhớ</Text>
          </TouchableOpacity>

          <TouchableOpacity>
            <Text style={styles.forgotPasswordText}>Quên mật khẩu?</Text>
          </TouchableOpacity>
        </View>

        <TouchableOpacity 
          style={styles.loginButton} 
          onPress={handleLogin}
          disabled={loading}
        >
          {loading ? (
            <ActivityIndicator color={COLORS.white} />
          ) : (
            <Text style={styles.loginButtonText}>Đăng nhập</Text>
          )}
        </TouchableOpacity>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#f3f4f6', // Light gray background like var(--body-color)
    padding: 20,
  },
  formContainer: {
    width: '100%',
    maxWidth: 450, // Matches sm:w-450px
    backgroundColor: COLORS.white,
    padding: 36, // matches p-4xl
    borderRadius: 12,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.1,
    shadowRadius: 12,
    elevation: 5,
    alignItems: 'center',
  },
  logoContainer: {
    alignItems: 'center',
    marginBottom: 24,
  },
  appName: {
    fontSize: 24,
    fontWeight: 'bold',
    color: COLORS.text,
    marginTop: 8,
  },
  title: {
    fontSize: 20,
    fontWeight: '600',
    color: '#6b7280', // depth="3" equivalent
    marginBottom: 24,
    textAlign: 'center',
  },
  input: {
    width: '100%',
    borderWidth: 1,
    borderColor: '#e5e7eb', // Naive UI border color
    borderRadius: 4,
    paddingVertical: 12,
    paddingHorizontal: 14,
    marginBottom: 20,
    fontSize: 16,
    color: COLORS.text,
    backgroundColor: COLORS.white,
  },
  optionsRow: {
    width: '100%',
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 24,
  },
  checkboxContainer: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  checkboxText: {
    marginLeft: 8,
    fontSize: 14,
    color: COLORS.text,
  },
  forgotPasswordText: {
    fontSize: 14,
    color: COLORS.primary,
  },
  loginButton: {
    width: '100%',
    backgroundColor: COLORS.primary,
    paddingVertical: 14,
    borderRadius: 4, // More square like naive ui
    alignItems: 'center',
  },
  loginButtonText: {
    color: COLORS.white,
    fontSize: 16,
    fontWeight: '500',
  },
});

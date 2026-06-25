import React, { useEffect, useRef } from 'react';
import { Animated, StyleSheet, Text, View } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';

interface ToastProps {
  visible: boolean;
  message: string;
  type?: 'success' | 'error' | 'info';
  onHide: () => void;
}

export default function Toast({ visible, message, type = 'error', onHide }: ToastProps) {
  const opacity = useRef(new Animated.Value(0)).current;
  const translateY = useRef(new Animated.Value(-50)).current;

  useEffect(() => {
    if (visible) {
      Animated.parallel([
        Animated.timing(opacity, {
          toValue: 1,
          duration: 300,
          useNativeDriver: true,
        }),
        Animated.spring(translateY, {
          toValue: 20,
          useNativeDriver: true,
        }),
      ]).start();

      const timer = setTimeout(() => {
        hideToast();
      }, 3000);

      return () => clearTimeout(timer);
    }
  }, [visible]);

  const hideToast = () => {
    Animated.parallel([
      Animated.timing(opacity, {
        toValue: 0,
        duration: 300,
        useNativeDriver: true,
      }),
      Animated.timing(translateY, {
        toValue: -50,
        duration: 300,
        useNativeDriver: true,
      }),
    ]).start(() => {
      onHide();
    });
  };

  const getBackgroundColor = () => {
    if (type === 'success') return COLORS.primary; // Dùng màu chủ đạo của app (như các nút)
    if (type === 'error') return COLORS.red || '#dc3545';
    return COLORS.primary || '#007bff';
  };

  const getIcon = () => {
    if (type === 'success') return 'checkmark-circle';
    if (type === 'error') return 'close-circle';
    return 'information-circle';
  };

  return (
    <Animated.View style={[
      styles.container, 
      { 
        backgroundColor: getBackgroundColor(),
        opacity,
        transform: [{ translateY }],
      }
    ]} pointerEvents={visible ? "auto" : "none"}>
      <Ionicons name={getIcon() as any} size={24} color="#fff" />
      <Text style={styles.message}>{message}</Text>
    </Animated.View>
  );
}

const styles = StyleSheet.create({
  container: {
    position: 'absolute',
    top: 30, 
    right: 20,
    padding: 15,
    borderRadius: 8,
    flexDirection: 'row',
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.25,
    shadowRadius: 3.84,
    elevation: 5,
    zIndex: 99999,
    minWidth: 200,
    maxWidth: 350,
  },
  message: {
    color: '#fff',
    fontSize: 14,
    marginLeft: 10,
    fontWeight: 'bold',
    flex: 1,
  },
});

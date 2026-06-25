import { StyleSheet, Text, View, TouchableOpacity } from 'react-native';
import { Ionicons } from '@expo/vector-icons';
import { COLORS } from '../constants/theme';

interface HeaderProps {
  title: string;
  onLogout?: () => void;
}

export default function Header({ title, onLogout }: HeaderProps) {
  return (
    <View style={[styles.header, { backgroundColor: COLORS.primary }]}>
      <TouchableOpacity style={styles.menuButton}>
        <Ionicons name="menu" size={28} color={COLORS.white} />
      </TouchableOpacity>
      <Text style={styles.headerTitle}>{title}</Text>
      <View style={{ flex: 1 }} />
      {onLogout && (
        <TouchableOpacity onPress={onLogout}>
          <Ionicons name="log-out-outline" size={28} color={COLORS.white} />
        </TouchableOpacity>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 16,
    paddingTop: 48,
  },
  menuButton: {
    marginRight: 16,
  },
  headerTitle: {
    color: 'white',
    fontSize: 20,
    fontWeight: 'bold',
  },
});

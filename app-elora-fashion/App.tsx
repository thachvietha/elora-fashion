import { StatusBar } from 'expo-status-bar';
import { StyleSheet, SafeAreaView } from 'react-native';
import { COLORS } from './src/constants/theme';
import Header from './src/components/Header';
import BottomNavigation from './src/components/BottomNavigation';
import POSScreen from './src/screens/POSScreen';

export default function App() {
  return (
    <SafeAreaView style={styles.safeArea}>
      <StatusBar style="light" backgroundColor={COLORS.primary} />
      <Header title="Elora Fashion" />
      <POSScreen />
      <BottomNavigation />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: COLORS.background,
  },
});

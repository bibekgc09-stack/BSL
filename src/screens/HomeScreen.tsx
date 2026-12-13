import React from 'react';
import { View, FlatList, Text, RefreshControl, StyleSheet, StatusBar } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { Product } from '../types';
import { ProductCard } from '../components/ProductCard';

interface HomeScreenProps {}

export const HomeScreen: React.FC<HomeScreenProps> = () => {
  const { products, setProducts, followUser, isFollowingUser } = useAuthStore();
  const user = useAuthStore(state => state.currentUser);

  React.useEffect(() => {
    const mockProducts: Product[] = [
      { id: 'p1', title: 'Smartphone X1', price: 799, description: 'Latest flagship smartphone with incredible camera and performance', image: 'https://picsum.photos/seed/smartphone/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.8 },
      { id: 'p2', title: 'Vintage Jacket', price: 120, description: 'Genuine leather vintage jacket, size M', image: 'https://picsum.photos/seed/jacket/400/300', shopId: 'shop_2', category: 'Fashion', rating: 4.5 },
      { id: 'p3', title: 'Noise Cancelling Headphones', price: 299, description: 'Premium audio experience with active noise cancellation', image: 'https://picsum.photos/seed/headphones/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.7 },
    ];
    if (products.length === 0) setProducts(mockProducts);
    if (!isFollowingUser('user_2')) followUser('user_2');
    if (!isFollowingUser('user_3')) followUser('user_3');
  }, []);

  const renderItem = ({ item }: { item: Product }) => (
    <ProductCard product={item} showFollow={true} showCart={true} />
  );

  const onRefresh = () => {
    const mockProducts: Product[] = [
      { id: 'p1', title: 'Smartphone X1', price: 799, description: 'Latest flagship smartphone with incredible camera and performance', image: 'https://picsum.photos/seed/smartphone/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.8 },
      { id: 'p2', title: 'Vintage Jacket', price: 120, description: 'Genuine leather vintage jacket, size M', image: 'https://picsum.photos/seed/jacket/400/300', shopId: 'shop_2', category: 'Fashion', rating: 4.5 },
      { id: 'p3', title: 'Noise Cancelling Headphones', price: 299, description: 'Premium audio experience with active noise cancellation', image: 'https://picsum.photos/seed/headphones/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.7 },
    ];
    setProducts(mockProducts);
  };

  return (
    <View style={styles.container}>
      <StatusBar backgroundColor="#2196F3" barStyle="light-content" />

      {/* Header */}
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Welcome, {user?.name || 'User'}</Text>
        <Text style={styles.headerSubtitle}>Discover trending products</Text>
      </View>

      {/* Product List */}
      <FlatList
        data={products}
        keyExtractor={item => item.id}
        renderItem={renderItem}
        contentContainerStyle={styles.listContainer}
        showsVerticalScrollIndicator={false}
        refreshControl={
          <RefreshControl
            refreshing={false}
            onRefresh={onRefresh}
            colors={['#2196F3']}
          />
        }
      />
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  header: {
    backgroundColor: '#2196F3',
    paddingTop: 48,
    paddingBottom: 24,
    paddingHorizontal: 20,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
  },
  headerTitle: {
    fontSize: 26,
    fontWeight: '700',
    color: '#fff',
    marginBottom: 8,
  },
  headerSubtitle: {
    fontSize: 16,
    color: '#BBDEFB',
  },
  listContainer: {
    padding: 16,
    paddingTop: 20,
  },
});

export default HomeScreen;

import React from 'react';
import { View, FlatList, ActivityIndicator, Text, RefreshControl } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { Product } from '../types';
import { ProductCard } from '../components/ProductCard';

interface HomeScreenProps {}

export const HomeScreen: React.FC<HomeScreenProps> = () => {
  const { products, setProducts, followUser, isFollowingUser } = useAuthStore();
  const user = useAuthStore(state => state.currentUser);

  React.useEffect(() => {
    const mockProducts: Product[] = [
      { id: 'p1', title: 'Smartphone X1', price: 799, description: 'Latest flagship smartphone with incredible camera', image: 'https://picsum.photos/seed/smartphone/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.8 },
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

  return (
    <View style={{flex:1, backgroundColor:'#f1f5f8'}}>
      <Text style={{fontSize:24, fontWeight:'700', color:'#1e293b', margin:20}}>Welcome, {user?.name || 'User'}</Text>
      <Text style={{fontSize:18, color:'#64748b', marginHorizontal:20, marginBottom:20, textAlign:'center'}}>Discover Products</Text>
      <FlatList data={products} keyExtractor={item => item.id} horizontal={false} renderItem={renderItem} contentContainerStyle={{paddingHorizontal:16}} />
    </View>
  );
};

export default HomeScreen;

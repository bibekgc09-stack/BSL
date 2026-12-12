import React from 'react';
import { View, FlatList, Text } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { Product } from '../types';
import { ProductCard } from '../components/ProductCard';

interface ShopScreenProps {}

export const ShopScreen: React.FC<ShopScreenProps> = () => {
  const { products, setProducts, followUser, isFollowingUser } = useAuthStore();

  React.useEffect(() => {
    const mockProducts: Product[] = [
      { id: 'p1', title: 'Smartphone X1', price: 799, description: 'Latest flagship smartphone', image: 'https://picsum.photos/seed/smartphone/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.8 },
      { id: 'p2', title: 'Vintage Jacket', price: 120, description: 'Genuine leather vintage jacket', image: 'https://picsum.photos/seed/jacket/400/300', shopId: 'shop_2', category: 'Fashion', rating: 4.5 },
      { id: 'p3', title: 'Noise Cancelling Headphones', price: 299, description: 'Premium ANC', image: 'https://picsum.photos/seed/headphones/400/300', shopId: 'shop_1', category: 'Electronics', rating: 4.7 },
    ];
    if (products.length === 0) setProducts(mockProducts);
    if (!isFollowingUser('user_1')) followUser('user_1');
    if (!isFollowingUser('user_4')) followUser('user_4');
  }, []);

  return (
    <View style={{flex:1, backgroundColor:'#f1f5f8'}}>
      <Text style={{fontSize:24, fontWeight:'700', color:'#1e293b', margin:20}}>Shop & Follow</Text>
      <Text style={{fontSize:16, color:'#64748b', marginHorizontal:20, marginBottom:20, textAlign:'center'}}>Follow shops to get updates & exclusive deals</Text>
      <FlatList data={products} keyExtractor={item => item.id} renderItem={({item}: {item: Product}) => <ProductCard product={item} showFollow={true} showCart={true} />} contentContainerStyle={{paddingHorizontal:16}} />
    </View>
  );
};

export default ShopScreen;

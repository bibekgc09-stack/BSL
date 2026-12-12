import React from 'react';
import { View, Text, Image, StyleSheet, TouchableOpacity } from 'react-native';
import { Product } from '../types';
import { useAuthStore } from '../store/authStore';
import { FollowButton } from '../components/FollowButton';

interface ProductDetailProps {
  product: Product;
  route?: any;
  navigation?: any;
}

const ProductDetailScreen: React.FC<ProductDetailProps> = ({ product: initialProduct, route }) => {
  const products = useAuthStore(state => state.products);
  const addToCart = useAuthStore(state => state.addToCart);

  const product = route?.params?.product
    ? products.find(p => p.id === route.params.product.id) || route.params.product
    : initialProduct;

  if (!product) {
    return (
      <View style={styles.container}>
        <Text>Product not found</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <Image source={{ uri: product.image }} style={styles.image} />
      
      <View style={styles.info}>
        <Text style={styles.title}>{product.title}</Text>
        <Text style={styles.price}>₹{product.price}</Text>
        <Text style={styles.description}>{product.description}</Text>
        
        <View style={styles.ratingRow}>
          {Array(5).fill(0).map((_, i) => (
            <Text key={i} style={styles.star}>⭐</Text>
          ))}
          <Text style={styles.ratingNum}>{product.rating}</Text>
        </View>

        <Text style={styles.category}>Category: {product.category}</Text>
        
        <View style={styles.actions}>
          <FollowButton userId={product.shopId} label="Follow Shop" />
          <TouchableOpacity
            onPress={() => addToCart(product)}
            style={styles.buyButton}
          >
            <Text style={styles.buyText}>Add to Cart</Text>
          </TouchableOpacity>
        </View>

        <TouchableOpacity style={styles.buyNowButton}>
          <Text style={styles.buyNowText}>Buy Now</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
  },
  image: {
    width: '100%',
    height: 300,
  },
  info: {
    padding: 20,
  },
  title: {
    fontSize: 24,
    fontWeight: '700',
    color: '#1e293b',
    marginBottom: 8,
  },
  price: {
    fontSize: 20,
    fontWeight: '700',
    color: '#6366f1',
    marginBottom: 12,
  },
  description: {
    fontSize: 16,
    color: '#64748b',
    lineHeight: 24,
    marginBottom: 16,
  },
  ratingRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 8,
  },
  star: {
    color: '#f59e0b',
    fontSize: 16,
    marginRight: 2,
  },
  ratingNum: {
    color: '#64748b',
    fontSize: 14,
    marginLeft: 4,
    fontWeight: '500',
  },
  category: {
    color: '#64748b',
    fontSize: 14,
    marginBottom: 16,
  },
  actions: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 20,
  },
  buyButton: {
    backgroundColor: '#6366f1',
    borderRadius: 8,
    paddingVertical: 10,
    paddingHorizontal: 20,
    justifyContent: 'center',
  },
  buyText: {
    color: '#fff',
    fontWeight: '600',
    fontSize: 14,
  },
  buyNowButton: {
    backgroundColor: '#f59e0b',
    borderRadius: 8,
    paddingVertical: 14,
    alignItems: 'center',
  },
  buyNowText: {
    color: '#fff',
    fontWeight: '700',
    fontSize: 16,
  },
});

export default ProductDetailScreen;

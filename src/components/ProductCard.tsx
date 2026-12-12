import React from 'react';
import { View, Text, Image, TouchableOpacity, StyleSheet } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { Product } from '../types';

interface ProductCardProps {
  product: Product;
  showFollow?: boolean;
  showCart?: boolean;
}

export const ProductCard: React.FC<ProductCardProps> = ({
  product,
  showFollow = true,
  showCart = true,
}) => {
  const isFollowingShop = useAuthStore(state => state.isFollowingShop(product.shopId));
  const toggleFollowShop = useAuthStore(state => state.toggleFollowShop);
  const addToCart = useAuthStore(state => state.addToCart);

  return (
    <View style={styles.card}>
      <Image source={{ uri: product.image }} style={styles.image} resizeMode="cover" />
      <View style={styles.info}>
        <View style={styles.row}>
          <Text style={styles.title}>{product.title}</Text>
          <Text style={styles.price}>${product.price}</Text>
        </View>
        <Text style={styles.description}>{product.description}</Text>
        <View style={styles.rating}>
          {Array(5).fill(0).map((_, i) => (
            <Text key={i} style={styles.star}>⭐</Text>
          ))}
          <Text style={styles.ratingNum}>{product.rating}</Text>
        </View>
      </View>

      {showFollow && (
        <TouchableOpacity
          onPress={() => toggleFollowShop(product.shopId)}
          style={styles.followBtn}
        >
          <Text style={styles.followText}>
            {isFollowingShop ? 'Following' : 'Follow Shop'}
          </Text>
        </TouchableOpacity>
      )}

      {showCart && (
        <TouchableOpacity onPress={() => addToCart(product)} style={styles.cartBtn}>
          <Text style={styles.cartText}>Add to Cart</Text>
        </TouchableOpacity>
      )}
    </View>
  );
};

const styles = {
  card: {
    backgroundColor: '#fff',
    borderRadius: 12,
    overflow: 'hidden',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 2,
    marginBottom: 16,
  },
  image: {
    width: '100%',
    height: 180,
  },
  info: {
    padding: 12,
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    marginBottom: 8,
  },
  title: {
    fontSize: 16,
    fontWeight: '600',
  },
  price: {
    color: '#6366f1',
    fontSize: 18,
    fontWeight: '700',
  },
  description: {
    fontSize: 13,
    color: '#64748b',
    marginTop: 4,
  },
  rating: {
    flexDirection: 'row',
    marginTop: 4,
  },
  star: {
    color: '#f59e0b',
    fontSize: 12,
    marginRight: 2,
  },
  ratingNum: {
    color: '#64748b',
    fontSize: 12,
    marginLeft: 4,
    fontWeight: '500',
  },
  followBtn: {
    paddingVertical: 6,
    paddingHorizontal: 10,
    borderRadius: 20,
    borderWidth: 1,
    borderColor: '#6366f1',
    marginTop: 8,
    alignSelf: 'flex-start',
  },
  followText: {
    fontSize: 12,
    fontWeight: '600',
    color: '#6366f1',
  },
  cartBtn: {
    paddingVertical: 8,
    paddingHorizontal: 12,
    borderRadius: 8,
    backgroundColor: '#6366f1',
    marginTop: 8,
    alignSelf: 'flex-start',
    marginBottom: 8,
  },
  cartText: {
    color: '#fff',
    fontSize: 13,
    fontWeight: '600',
  },
};

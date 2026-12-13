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
      {/* Product Image */}
      <View style={styles.imageContainer}>
        <Image source={{ uri: product.image }} style={styles.image} resizeMode="cover" />
      </View>

      <View style={styles.info}>
        {/* Title + Price */}
        <View style={styles.row}>
          <Text style={styles.title} numberOfLines={1}>{product.title}</Text>
          <Text style={styles.price}>₹{product.price}</Text>
        </View>

        {/* Description */}
        <Text style={styles.description} numberOfLines={2}>{product.description}</Text>

        {/* Rating */}
        <View style={styles.rating}>
          {Array(5).fill(0).map((_, i) => (
            <Text key={i} style={styles.star}>⭐</Text>
          ))}
          <Text style={styles.ratingNum}>{product.rating}</Text>
        </View>

        {/* Category tag */}
        <View style={styles.categoryContainer}>
          <Text style={styles.category}>{product.category}</Text>
        </View>
      </View>

      {/* Follow Shop button */}
      {showFollow && (
        <TouchableOpacity
          onPress={() => toggleFollowShop(product.shopId)}
          style={[styles.followBtn, isFollowingShop ? styles.followBtnFollowing : styles.followBtnDefault]}
          activeOpacity={0.8}
        >
          <Text style={[styles.followText, isFollowingShop ? styles.followTextFollowing : styles.followTextDefault]}>
            {isFollowingShop ? 'Following' : 'Follow Shop'}
          </Text>
        </TouchableOpacity>
      )}

      {/* Add to Cart button */}
      {showCart && (
        <TouchableOpacity
          onPress={() => addToCart(product)}
          style={styles.cartBtn}
          activeOpacity={0.8}
        >
          <Text style={styles.cartText}>Add to Cart</Text>
        </TouchableOpacity>
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  card: {
    backgroundColor: '#fff',
    borderRadius: 16,
    overflow: 'hidden',
    // Android elevation
    elevation: 4,
    // iOS shadow
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.12,
    shadowRadius: 8,
    marginBottom: 16,
    marginHorizontal: 0,
  },
  imageContainer: {
    width: '100%',
    height: 200,
    backgroundColor: '#f5f5f5',
  },
  image: {
    width: '100%',
    height: '100%',
    borderTopLeftRadius: 16,
    borderTopRightRadius: 16,
  },
  info: {
    padding: 16,
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    marginBottom: 8,
  },
  title: {
    fontSize: 18,
    fontWeight: '700',
    color: '#212121',
    flex: 1,
    marginRight: 8,
  },
  price: {
    color: '#2196F3',
    fontSize: 20,
    fontWeight: '800',
  },
  description: {
    fontSize: 14,
    color: '#757575',
    marginTop: 4,
    lineHeight: 20,
  },
  rating: {
    flexDirection: 'row',
    alignItems: 'center',
    marginTop: 12,
    paddingTop: 8,
    borderTopWidth: 1,
    borderTopColor: '#e0e0e0',
  },
  star: {
    color: '#FFC107',
    fontSize: 16,
    marginRight: 2,
  },
  ratingNum: {
    color: '#757575',
    fontSize: 14,
    marginLeft: 6,
    fontWeight: '500',
  },
  categoryContainer: {
    marginTop: 10,
  },
  category: {
    fontSize: 12,
    fontWeight: '600',
    color: '#2196F3',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  followBtn: {
    marginTop: 12,
    paddingVertical: 8,
    paddingHorizontal: 16,
    borderRadius: 20,
    alignSelf: 'flex-start',
    borderWidth: 1,
    elevation: 1,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 2,
  },
  followBtnDefault: {
    backgroundColor: '#fff',
    borderColor: '#2196F3',
  },
  followBtnFollowing: {
    backgroundColor: '#E3F2FD',
    borderColor: '#2196F3',
  },
  followText: {
    fontSize: 13,
    fontWeight: '600',
  },
  followTextDefault: {
    color: '#2196F3',
  },
  followTextFollowing: {
    color: '#1976D2',
  },
  cartBtn: {
    marginTop: 12,
    paddingVertical: 12,
    paddingHorizontal: 24,
    borderRadius: 8,
    backgroundColor: '#2196F3',
    alignSelf: 'flex-start',
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
  },
  cartText: {
    color: '#fff',
    fontSize: 14,
    fontWeight: '700',
  },
});

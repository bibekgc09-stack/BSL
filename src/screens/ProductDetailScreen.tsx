import React from 'react';
import { View, Text, Image, StyleSheet, TouchableOpacity, ScrollView, StatusBar } from 'react-native';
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
        <StatusBar backgroundColor="#2196F3" barStyle="light-content" />
        <View style={styles.header}>
          <Text style={styles.headerTitle}>Product Details</Text>
        </View>
        <View style={styles.emptyState}>
          <Text style={styles.emptyText}>Product not found</Text>
        </View>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <StatusBar backgroundColor="#2196F3" barStyle="light-content" />

      {/* Header */}
      <View style={styles.header}>
        <Text style={styles.headerTitle}>Product Details</Text>
      </View>

      <ScrollView style={styles.scrollContainer} showsVerticalScrollIndicator={false}>
        {/* Product Image */}
        <View style={styles.imageContainer}>
          <Image source={{ uri: product.image }} style={styles.image} resizeMode="cover" />
        </View>

        {/* Product Info Card */}
        <View style={styles.infoCard}>
          <View style={styles.titlePriceRow}>
            <Text style={styles.title}>{product.title}</Text>
            <Text style={styles.price}>₹{product.price}</Text>
          </View>

          <Text style={styles.description}>{product.description}</Text>

          {/* Rating */}
          <View style={styles.ratingRow}>
            {Array(5).fill(0).map((_, i) => (
              <Text key={i} style={styles.star}>⭐</Text>
            ))}
            <Text style={styles.ratingNum}>{product.rating} / 5.0</Text>
          </View>

          {/* Category */}
          <View style={styles.categoryContainer}>
            <Text style={styles.categoryLabel}>Category</Text>
            <Text style={styles.category}>{product.category}</Text>
          </View>

          {/* Actions */}
          <View style={styles.actionsSection}>
            <View style={styles.followRow}>
              <FollowButton userId={product.shopId} label="Follow Shop" />
            </View>

            <TouchableOpacity
              onPress={() => addToCart(product)}
              style={styles.cartButton}
              activeOpacity={0.8}
            >
              <Text style={styles.cartText}>Add to Cart</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.buyNowButton} activeOpacity={0.8}>
              <Text style={styles.buyNowText}>Buy Now</Text>
            </TouchableOpacity>
          </View>
        </View>
      </ScrollView>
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
    paddingBottom: 16,
    paddingHorizontal: 20,
    elevation: 4,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
  },
  headerTitle: {
    fontSize: 22,
    fontWeight: '700',
    color: '#fff',
  },
  emptyState: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  emptyText: {
    fontSize: 16,
    color: '#757575',
  },
  scrollContainer: {
    flex: 1,
  },
  imageContainer: {
    width: '100%',
    height: 320,
    backgroundColor: '#fff',
  },
  image: {
    width: '100%',
    height: '100%',
  },
  infoCard: {
    backgroundColor: '#fff',
    borderTopLeftRadius: 24,
    borderTopRightRadius: 24,
    marginTop: -24,
    padding: 24,
    elevation: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: -2 },
    shadowOpacity: 0.1,
    shadowRadius: 6,
  },
  titlePriceRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: 12,
  },
  title: {
    fontSize: 24,
    fontWeight: '700',
    color: '#212121',
    flex: 1,
    marginRight: 12,
  },
  price: {
    fontSize: 24,
    fontWeight: '800',
    color: '#2196F3',
  },
  description: {
    fontSize: 16,
    color: '#757575',
    lineHeight: 24,
    marginBottom: 16,
  },
  ratingRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 16,
    paddingBottom: 16,
    borderBottomWidth: 1,
    borderBottomColor: '#e0e0e0',
  },
  star: {
    color: '#FFC107',
    fontSize: 18,
    marginRight: 2,
  },
  ratingNum: {
    color: '#757575',
    fontSize: 15,
    marginLeft: 6,
    fontWeight: '600',
  },
  categoryContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 24,
  },
  categoryLabel: {
    fontSize: 14,
    fontWeight: '600',
    color: '#9e9e9e',
    marginRight: 8,
  },
  category: {
    fontSize: 14,
    fontWeight: '600',
    color: '#2196F3',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  actionsSection: {
    gap: 12,
  },
  followRow: {
    flexDirection: 'row',
    marginBottom: 8,
  },
  cartButton: {
    backgroundColor: '#2196F3',
    borderRadius: 8,
    paddingVertical: 14,
    alignItems: 'center',
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
  },
  cartText: {
    color: '#fff',
    fontWeight: '700',
    fontSize: 16,
    letterSpacing: 0.5,
  },
  buyNowButton: {
    backgroundColor: '#FF9800',
    borderRadius: 8,
    paddingVertical: 14,
    alignItems: 'center',
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
  },
  buyNowText: {
    color: '#fff',
    fontWeight: '700',
    fontSize: 16,
    letterSpacing: 0.5,
  },
});

export default ProductDetailScreen;

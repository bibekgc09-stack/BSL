import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet, Image } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { Product } from '../types';

interface CartItemProps {
  product: Product;
  qty: number;
  onRemove: (productId: string) => void;
  onQtyChange: (productId: string, newQty: number) => void;
}

export const CartItem: React.FC<CartItemProps> = ({ product, qty, onRemove, onQtyChange }) => {
  const removeFromCart = useAuthStore(state => state.removeFromCart);

  const handleMinus = () => {
    if (qty > 1) {
      onQtyChange(product.id, qty - 1);
    } else {
      removeFromCart(product.id);
    }
  };

  const handlePlus = () => {
    onQtyChange(product.id, qty + 1);
  };

  return (
    <View style={styles.container}>
      {/* Product Image */}
      <View style={styles.imageContainer}>
        <Image source={{ uri: product.image }} style={styles.image} resizeMode="cover" />
      </View>

      {/* Product Info */}
      <View style={styles.infoContainer}>
        <Text style={styles.title} numberOfLines={2}>{product.title}</Text>
        <Text style={styles.price}>₹{product.price}</Text>

        {/* Quantity Controls */}
        <View style={styles.qtyControls}>
          <TouchableOpacity
            onPress={handleMinus}
            disabled={qty <= 1}
            style={[styles.qtyButton, qty <= 1 && styles.qtyButtonDisabled]}
            activeOpacity={0.7}
          >
            <Text style={[styles.qtyText, qty <= 1 && styles.qtyTextDisabled]}>−</Text>
          </TouchableOpacity>
          <View style={styles.qtyDisplay}>
            <Text style={styles.qtyNumber}>{qty}</Text>
          </View>
          <TouchableOpacity
            onPress={handlePlus}
            style={styles.qtyButton}
            activeOpacity={0.7}
          >
            <Text style={styles.qtyText}>+</Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* Total + Remove */}
      <View style={styles.rightSection}>
        <Text style={styles.total}>₹{(product.price * qty).toFixed(0)}</Text>
        <TouchableOpacity
          onPress={() => removeFromCart(product.id)}
          style={styles.removeBtn}
          activeOpacity={0.7}
        >
          <Text style={styles.removeText}>Remove</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flexDirection: 'row',
    backgroundColor: '#fff',
    borderRadius: 16,
    padding: 16,
    marginBottom: 16,
    // Android elevation
    elevation: 4,
    // iOS shadow
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.1,
    shadowRadius: 6,
  },
  imageContainer: {
    width: 60,
    height: 60,
    borderRadius: 12,
    overflow: 'hidden',
    backgroundColor: '#f5f5f5',
    marginRight: 12,
  },
  image: {
    width: '100%',
    height: '100%',
  },
  infoContainer: {
    flex: 1,
    justifyContent: 'space-between',
  },
  title: {
    fontSize: 16,
    fontWeight: '600',
    color: '#212121',
    marginBottom: 4,
  },
  price: {
    fontSize: 14,
    color: '#2196F3',
    fontWeight: '700',
    marginBottom: 8,
  },
  qtyControls: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  qtyButton: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: '#E3F2FD',
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 1,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.15,
    shadowRadius: 2,
  },
  qtyButtonDisabled: {
    backgroundColor: '#f5f5f5',
  },
  qtyDisplay: {
    width: 50,
    justifyContent: 'center',
    alignItems: 'center',
  },
  qtyText: {
    fontSize: 18,
    color: '#2196F3',
    fontWeight: '700',
  },
  qtyTextDisabled: {
    color: '#bdbdbd',
  },
  qtyNumber: {
    fontSize: 16,
    fontWeight: '700',
    color: '#212121',
  },
  rightSection: {
    alignItems: 'flex-end',
    justifyContent: 'space-between',
  },
  total: {
    fontSize: 16,
    fontWeight: '800',
    color: '#212121',
  },
  removeBtn: {
    paddingVertical: 6,
    paddingHorizontal: 12,
    backgroundColor: '#FFEBEE',
    borderRadius: 6,
    elevation: 1,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 2,
  },
  removeText: {
    fontSize: 12,
    color: '#F44336',
    fontWeight: '600',
  },
});

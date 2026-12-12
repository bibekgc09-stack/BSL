import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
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
  const addToCart = useAuthStore(state => state.addToCart);

  const handleMinus = () => {
    if (qty > 1) {
      onQtyChange(product.id, qty - 1);
    } else {
      removeFromCart(product.id);
    }
  };

  const handlePlus = () => {
    onQtyChange(product.id, qty + 1);
    addToCart(product);
  };

  return (
    <View style={styles.row}>
      <View style={styles.qtyControls}>
        <TouchableOpacity
          onPress={handleMinus}
          disabled={qty <= 1}
          style={styles.qtyButton}
        >
          <Text style={styles.qtyText}>−</Text>
        </TouchableOpacity>
        <Text style={styles.qtyNumber}>{qty}</Text>
        <TouchableOpacity
          onPress={handlePlus}
          style={styles.qtyButton}
        >
          <Text style={styles.qtyText}>+</Text>
        </TouchableOpacity>
      </View>

      <View style={styles.itemInfo}>
        <Text style={styles.itemName}>{product.title}</Text>
        <Text style={styles.itemPrice}>₹{product.price}</Text>
      </View>

      <TouchableOpacity
        onPress={() => removeFromCart(product.id)}
        style={styles.removeBtn}
      >
        <Text style={styles.removeText}>Remove</Text>
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingVertical: 12,
    paddingHorizontal: 8,
    backgroundColor: '#f8fafc',
    borderRadius: 8,
    marginBottom: 12,
  },
  qtyControls: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  qtyButton: {
    width: 32,
    height: 32,
    borderRadius: 6,
    backgroundColor: '#e2e8f0',
    justifyContent: 'center',
    alignItems: 'center',
    marginHorizontal: 4,
  },
  qtyText: {
    fontSize: 18,
    color: '#64748b',
  },
  qtyNumber: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1e293b',
  },
  itemInfo: {
    flex: 1,
    marginHorizontal: 12,
  },
  itemName: {
    fontSize: 14,
    fontWeight: '600',
    color: '#1e293b',
    marginBottom: 4,
  },
  itemPrice: {
    fontSize: 14,
    color: '#6366f1',
    fontWeight: '600',
  },
  removeBtn: {
    paddingVertical: 8,
    paddingHorizontal: 10,
    backgroundColor: '#fee2e2',
    borderRadius: 6,
  },
  removeText: {
    fontSize: 12,
    color: '#ef4444',
    fontWeight: '600',
  },
});

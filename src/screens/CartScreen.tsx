import React from 'react';
import { View, FlatList, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { CartItem } from '../components/CartItem';

const CartScreen: React.FC = () => {
  const cart = useAuthStore(state => state.cart);
  const products = useAuthStore(state => state.products);
  const removeFromCart = useAuthStore(state => state.removeFromCart);

  const handleQtyChange = (productId: string, newQty: number) => {
    console.log(`Update ${productId} to qty ${newQty}`);
  };

  const total = cart.reduce((sum, item) => {
    const product = products.find(p => p.id === item.productId);
    return sum + (product ? product.price * item.qty : 0);
  }, 0);

  return (
    <View style={styles.container}>
      <Text style={styles.header}>Your Cart</Text>
      
      {cart.length === 0 ? (
        <View style={styles.empty}>
          <Text style={styles.emptyText}>Cart is empty</Text>
          <Text style={styles.emptySubText}>Add some products to get started</Text>
        </View>
      ) : (
        <>
          <FlatList
            data={cart}
            keyExtractor={(item) => item.productId}
            renderItem={({ item }) => {
              const product = products.find(p => p.id === item.productId);
              if (!product) return null;
              return (
                <CartItem
                  product={product}
                  qty={item.qty}
                  onRemove={removeFromCart}
                  onQtyChange={handleQtyChange}
                />
              );
            }}
            contentContainerStyle={styles.listContainer}
          />

          <View style={styles.totalBox}>
            <View style={styles.totalRow}>
              <Text style={styles.totalLabel}>Total</Text>
              <Text style={styles.totalAmount}>₹{total.toFixed(2)}</Text>
            </View>
            <TouchableOpacity style={styles.checkoutBtn} activeOpacity={0.8}>
              <Text style={styles.checkoutText}>Proceed to Checkout</Text>
            </TouchableOpacity>
          </View>
        </>
      )}
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f8fafc',
    padding: 20,
  },
  header: {
    fontSize: 24,
    fontWeight: '700',
    color: '#1e293b',
    marginBottom: 20,
  },
  empty: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  emptyText: {
    fontSize: 20,
    color: '#64748b',
  },
  emptySubText: {
    fontSize: 14,
    color: '#94a3b8',
    marginTop: 8,
  },
  listContainer: {
    paddingBottom: 20,
  },
  totalBox: {
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 20,
    shadowColor: '#000',
    shadowOpacity: 0.1,
    shadowOffset: { width: 0, height: 2 },
    shadowRadius: 4,
    elevation: 3,
    marginTop: 'auto',
  },
  totalRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 16,
  },
  totalLabel: {
    fontSize: 18,
    fontWeight: '600',
    color: '#1e293b',
  },
  totalAmount: {
    fontSize: 22,
    fontWeight: '700',
    color: '#6366f1',
  },
  checkoutBtn: {
    backgroundColor: '#6366f1',
    borderRadius: 10,
    paddingVertical: 14,
    alignItems: 'center',
  },
  checkoutText: {
    color: '#fff',
    fontSize: 16,
    fontWeight: '600',
  },
});

export default CartScreen;

import create from 'zustand';
import { User, Product, CartItem } from '../types';

type AuthState = {
  currentUser: User | null;
  followedUsers: Map<string, boolean>;
  followedShops: Map<string, boolean>;
  cart: CartItem[];
  products: Product[];
  setCurrentUser: (user: User | null) => void;
  followUser: (userId: string) => void;
  unfollowUser: (userId: string) => void;
  isFollowingUser: (userId: string) => boolean;
  isFollowingShop: (shopId: string) => boolean;
  toggleFollowUser: (userId: string) => void;
  toggleFollowShop: (shopId: string) => void;
  addToCart: (product: Product) => void;
  removeFromCart: (productId: string) => void;
  clearCart: () => void;
  setProducts: (products: Product[]) => void;
};

const demoUser: User = {
  id: 'user_1',
  username: 'tech_lover',
  avatar: 'https://ui-avatars.com/api/?name=Tech+Lover&background=2196F3&color=fff',
  isShop: false,
  name: 'Alex Johnson',
  bio: 'Tech enthusiast and shopaholic',
  followers: 156,
  following: 89,
};

export const useAuthStore = create<AuthState>((set, get) => ({
  currentUser: demoUser,
  followedUsers: new Map(),
  followedShops: new Map(),
  cart: [],
  products: [],

  setCurrentUser: (user: User | null) => set({ currentUser: user }),

  followUser: (userId: string) =>
    set(state => {
      const followedUsers = new Map(state.followedUsers);
      followedUsers.set(userId, true);
      return { followedUsers };
    }),

  unfollowUser: (userId: string) =>
    set(state => {
      const followedUsers = new Map(state.followedUsers);
      followedUsers.delete(userId);
      return { followedUsers };
    }),

  isFollowingUser: (userId: string) => get().followedUsers.has(userId),
  isFollowingShop: (shopId: string) => get().followedShops.has(shopId),

  toggleFollowUser: (userId: string) => {
    if (get().isFollowingUser(userId)) {
      get().unfollowUser(userId);
    } else {
      get().followUser(userId);
    }
  },

  toggleFollowShop: (shopId: string) =>
    set(state => {
      const followedShops = new Map(state.followedShops);
      if (followedShops.has(shopId)) {
        followedShops.delete(shopId);
      } else {
        followedShops.set(shopId, true);
      }
      return { followedShops };
    }),

  addToCart: (product: Product) =>
    set(state => {
      const cart = [...state.cart];
      const existing = cart.find(item => item.productId === product.id);
      if (existing) {
        existing.qty += 1;
      } else {
        cart.push({ productId: product.id, qty: 1 });
      }
      return { cart };
    }),

  removeFromCart: (productId: string) =>
    set(state => ({
      cart: state.cart.filter(item => item.productId !== productId),
    })),

  clearCart: () => set({ cart: [] }),
  setProducts: (products: Product[]) => set({ products }),
}));

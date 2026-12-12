// Shared types for the app
export interface User {
  id: string;
  username: string;
  avatar: string;
  isShop?: boolean;
  name: string;
  bio?: string;
  followers: number;
  following: number;
}

export interface Product {
  id: string;
  title: string;
  price: number;
  description: string;
  image: string;
  shopId: string;
  category: string;
  rating: number;
}

export interface CartItem {
  productId: string;
  qty: number;
}

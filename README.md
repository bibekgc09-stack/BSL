# SocialShopApp 🛍️👥

A modern **Social Media + Shopping Hybrid App** built with React Native & Expo — featuring **Follow/Unfollow** actions for users and shops — just like Instagram meets Amazon.

> ⭐ **Made with ❤️ for seamless social commerce experience.**

## ✨ Features

- **Follow Users & Shops**: Tap "Follow" to follow creators / shops instantly
- **Social Feed**: Products from followed shops shown in personalized home
- **Smart Shopping**: Product cards with ratings, prices, and Add to Cart
- **Cart Management**: Manage quantity, remove items, see total
- **User Profiles**: See followers/following stats, edit profile
- **Product Details**: Rich product page with follow shop button
- **State Management**: Zustand (lightweight, fast)
- **TypeScript**: Fully typed for reliability

## 🚀 Quick Start

```bash
# Clone repo
git clone https://github.com/bibekgc09-stack/BSL.git
cd BSL

# Install dependencies
npm install

# Start Expo dev server
npm start
```

Scan QR with **Expo Go** app to run on phone instantly!

### Scripts

| Command | Description |
|---------|-------------|
| `npm start` | Start Expo dev server |
| `npm run android` | Run on Android |
| `npm run ios` | Run on iOS |
| `npm run web` | Run in browser |
| `npm run lint` | Run ESLint |
| `npm test` | Run tests |

## 📁 Project Structure

```
SocialShopApp/
├── App.tsx                  # Main navigation (Stack)
├── src/
│   ├── components/
│   │   ├── FollowButton.tsx # Follow/Unfollow toggle
│   │   ├── ProductCard.tsx  # Product + Follow Shop
│   │   └── CartItem.tsx     # Cart row with qty controls
│   ├── screens/
│   │   ├── HomeScreen.tsx        # Personalized feed
│   │   ├── ShopScreen.tsx        # Shopping + follow shops
│   │   ├── ProductDetailScreen.tsx
│   │   ├── CartScreen.tsx
│   │   └── UserProfileScreen.tsx
│   ├── store/
│   │   └── authStore.ts     # Zustand store (user, follow, cart)
│   ├── hooks/
│   │   └── useAuth.ts       # Auth + follow helpers
│   └── types.ts
├── .github/workflows/ci.yml # CI/CD pipeline
├── package.json
└── tsconfig.json
```

## 🔄 How Follow Works

1. **FollowButton** component uses `toggleFollowUser(userId)`
2. Store keeps `Map<userId, boolean>` for instant lookup
3. Button shows **"Follow"** (blue) → **"Following"** (white)
4. Tap again → Unfollow
5. Works for both **Users** and **Shops**

Example:
```tsx
import { FollowButton } from './src/components/FollowButton';

<FollowButton userId="user_123" />
<FollowButton userId={product.shopId} label="Follow Shop" />
```

Anyone can get notified when followed shops post new products!

## 🛠️ Tech Stack

- **React Native** 0.76 + **Expo** 52
- **TypeScript** strict mode
- **Zustand** state management
- **React Navigation** (Stack)
- **GitHub Actions** CI/CD

## 📱 Screens

### 1. Home
Personalized product feed. Followed shops' products highlighted.

### 2. Shop
Browse all products. Tap "Follow Shop" on any card to follow.

### 3. Product Detail
Full info, rating, follow shop, Add to Cart / Buy Now.

### 4. Cart
Quantity controls, remove, total, checkout button.

### 5. Profile
Avatar, bio, following/followers count, followed shops list.

## 👥 Contribution

Fork → Branch → PR. Make sure `npm run lint` passes!

## 📄 License

MIT

---

**Made by [@bibekgc09-stack](https://github.com/bibekgc09-stack).** 
Follow me on GitHub & keep building! 🚀

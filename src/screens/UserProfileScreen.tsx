import React from 'react';
import { View, Text, Image, StyleSheet, TouchableOpacity } from 'react-native';
import { useAuthStore } from '../store/authStore';
import { FollowButton } from '../components/FollowButton';
import { User } from '../types';

interface UserProfileProps {
  user?: User;
}

const UserProfileScreen: React.FC<UserProfileProps> = ({ user: propUser }) => {
  const currentUser = useAuthStore(state => state.currentUser);
  const user = propUser || currentUser;
  const followedUsers = useAuthStore(state => state.followedUsers);
  const followedShops = useAuthStore(state => state.followedShops);

  if (!user) {
    return (
      <View style={styles.container}>
        <Text>Please login first</Text>
      </View>
    );
  }

  const followers = user.followers + followedUsers.size;
  
  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <Image source={{ uri: user.avatar }} style={styles.avatar} />
        <Text style={styles.name}>{user.name}</Text>
        <Text style={styles.username}>@{user.username}</Text>
        <Text style={styles.bio}>{user.bio}</Text>
      </View>

      <View style={styles.stats}>
        <View style={styles.stat}>
          <Text style={styles.statNum}>{user.following}</Text>
          <Text style={styles.statLabel}>Following</Text>
        </View>
        <View style={styles.stat}>
          <Text style={styles.statNum}>{followers}</Text>
          <Text style={styles.statLabel}>Followers</Text>
        </View>
        <View style={styles.stat}>
          <Text style={styles.statNum}>{followedShops.size}</Text>
          <Text style={styles.statLabel}>Shops</Text>
        </View>
      </View>

      <View style={styles.followSection}>
        <Text style={styles.followTitle}>
          Following {followedUsers.size} users • {followedShops.size} shops
        </Text>
        <Text style={styles.followSub}>
          {followedUsers.size > 0 
            ? 'Good - you are following. Keep exploring!'
            : 'Start following creators & shops to see their posts/products'}
        </Text>
        <FollowButton userId={user.id} />
      </View>

      <View style={styles.actions}>
        <TouchableOpacity style={styles.actionBtn}>
          <Text style={styles.actionText}>Edit Profile</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.actionBtn}>
          <Text style={styles.actionText}>Settings</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
    padding: 20,
  },
  header: {
    alignItems: 'center',
    marginBottom: 24,
  },
  avatar: {
    width: 100,
    height: 100,
    borderRadius: 50,
    marginBottom: 12,
  },
  name: {
    fontSize: 24,
    fontWeight: '700',
    color: '#1e293b',
    marginBottom: 4,
  },
  username: {
    fontSize: 14,
    color: '#64748b',
    marginBottom: 4,
  },
  bio: {
    fontSize: 15,
    color: '#334155',
    textAlign: 'center',
    marginTop: 8,
    lineHeight: 20,
  },
  stats: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    borderTopWidth: 1,
    borderBottomWidth: 1,
    borderColor: '#e2e8f0',
    paddingVertical: 16,
    marginBottom: 24,
  },
  stat: {
    alignItems: 'center',
  },
  statNum: {
    fontSize: 18,
    fontWeight: '700',
    color: '#1e293b',
  },
  statLabel: {
    fontSize: 12,
    color: '#64748b',
  },
  followSection: {
    backgroundColor: '#f8fafc',
    borderRadius: 12,
    padding: 16,
    marginBottom: 24,
  },
  followTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#1e293b',
    marginBottom: 8,
  },
  followSub: {
    fontSize: 14,
    color: '#64748b',
    marginBottom: 12,
  },
  actions: {
    flexDirection: 'row',
    gap: 12,
  },
  actionBtn: {
    flex: 1,
    backgroundColor: '#f1f5f9',
    borderRadius: 10,
    paddingVertical: 12,
    alignItems: 'center',
  },
  actionText: {
    fontSize: 14,
    fontWeight: '600',
    color: '#334155',
  },
});

export default UserProfileScreen;

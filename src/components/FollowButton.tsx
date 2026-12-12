import React from 'react';
import { View, Text, TouchableOpacity, StyleSheet } from 'react-native';
import { useAuthStore } from '../store/authStore';

interface FollowButtonProps {
  userId: string;
  label?: string;
}

export const FollowButton: React.FC<FollowButtonProps> = ({ userId, label }) => {
  const isFollowing = useAuthStore(state => state.isFollowingUser(userId));
  const toggleFollow = useAuthStore(state => state.toggleFollowUser);

  return (
    <TouchableOpacity
      onPress={() => toggleFollow(userId)}
      style={[styles.container, isFollowing ? styles.following : styles.follow]}
    >
      <Text style={[styles.text, isFollowing ? styles.textFollowing : styles.textFollow]}>
        {label || (isFollowing ? 'Following' : 'Follow')}
      </Text>
    </TouchableOpacity>
  );
};

const styles = StyleSheet.create({
  container: {
    borderRadius: 8,
    paddingVertical: 8,
    paddingHorizontal: 16,
    justifyContent: 'center',
    alignItems: 'center',
  },
  follow: {
    backgroundColor: '#6366f1',
    borderWidth: 1,
    borderColor: '#6366f1',
  },
  following: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#e2e8f0',
  },
  text: {
    fontSize: 14,
    fontWeight: '600',
  },
  textFollow: {
    color: '#fff',
  },
  textFollowing: {
    color: '#334155',
  },
});

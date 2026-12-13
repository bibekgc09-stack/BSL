import React from 'react';
import { TouchableOpacity, Text, StyleSheet } from 'react-native';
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
      activeOpacity={0.85}
      android_ripple={{
        color: isFollowing ? 'rgba(33,150,243,0.25)' : 'rgba(255,255,255,0.35)',
        borderless: false,
      }}
      style={[
        styles.container,
        isFollowing ? styles.following : styles.follow,
      ]}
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
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.2,
    shadowRadius: 2,
  },
  follow: {
    backgroundColor: '#2196F3',
    borderWidth: 1,
    borderColor: '#1976D2',
  },
  following: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#cfd8dc',
    elevation: 0,
  },
  text: {
    fontSize: 14,
    fontWeight: '600',
  },
  textFollow: {
    color: '#fff',
  },
  textFollowing: {
    color: '#212121',
  },
});

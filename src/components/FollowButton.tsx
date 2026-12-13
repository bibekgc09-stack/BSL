import React from 'react';
import { View, TouchableOpacity, Text, StyleSheet, Animated, RippleEffect } from 'react-native';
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
      style={[
        styles.container,
        isFollowing ? styles.following : styles.follow,
        { elevation: isFollowing ? 0 : 2 },
      ]}
      // Android ripple effect
      android Ripple={isFollowing ? 'default' : 'primary'}
    >
      <Animated.View style={styles.inner}>
        <Text style={[styles.text, isFollowing ? styles.textFollowing : styles.textFollow]}>
          {label || (isFollowing ? 'Following' : 'Follow')}
        </Text>
      </Animated.View>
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
    // Android native elevation
    elevation: 2,
    // Shadow color for iOS
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.2,
    shadowRadius: 2,
    backgroundColor: 'transparent',
  },
  follow: {
    backgroundColor: '#2196F3', // Android blue
    borderWidth: 1,
    borderColor: '#1976D2',
  },
  following: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#cfd8dc',
  },
  text: {
    fontSize: 14,
    fontWeight: '600',
    color: '#fff',
  },
  textFollow: {
    color: '#fff',
  },
  textFollowing: {
    color: '#212121',
  },
  inner: {
    width: '100%',
  },
});

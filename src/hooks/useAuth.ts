import { useAuthStore } from '../store/authStore';

export function useAuth() {
  const currentUser = useAuthStore(state => state.currentUser);
  const isFollowingUser = useAuthStore(state => state.isFollowingUser);
  const isFollowingShop = useAuthStore(state => state.isFollowingShop);
  const toggleFollowUser = useAuthStore(state => state.toggleFollowUser);
  const toggleFollowShop = useAuthStore(state => state.toggleFollowShop);
  const followedUsers = useAuthStore(state => state.followedUsers);

  const isFollowing = (targetUserId: string) => isFollowingUser(targetUserId);
  const handleFollow = (userId: string) => toggleFollowUser(userId);
  const handleUnfollow = (userId: string) => toggleFollowUser(userId);
  const toggleFollow = (userId: string) => toggleFollowUser(userId);

  return {
    currentUser,
    isLoggedIn: !!currentUser,
    isFollowingUser,
    isFollowingShop,
    toggleFollowUser,
    toggleFollowShop,
    handleFollow,
    handleUnfollow,
    toggleFollow,
    followingCount: followedUsers.size,
  };
}

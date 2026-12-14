# BSL real-time calling implementation status

Branch: `feature/realtime-calling`

## Changes made in this pass

- Removed the automatic fake incoming-call popup that appeared six seconds after launch.
- Added OkHttp as the Android WebSocket transport dependency.
- Added `CloudflareSignalingClient`, which connects to the deployed Cloudflare Durable Object room endpoint, announces peer readiness, sends typed JSON signaling messages, receives room events, and leaves the room cleanly.
- The signaling client is a transport layer only. It does not capture camera/microphone media or create WebRTC peer connections.

## Deployed signaling endpoint

- Health: https://bsl-video-call.bsl-video-call.workers.dev/health
- WebSocket room: `wss://bsl-video-call.bsl-video-call.workers.dev/ws/{roomId}`

The Worker accepts `offer`, `answer`, `ice-candidate`, `peer-ready`, `chat`, and `leave` JSON message types. The room currently limits membership to 12 peers.

## Remaining work before real production calls

1. Add real user authentication and use each user's Supabase auth UUID. The current repository uses a fixed demo `ME_ID`, which is not safe or unique across devices.
2. Create a shared call-room ID and pass it in the incoming-call invitation so both endpoints join the same room.
3. Add and initialize the Android WebRTC SDK; capture camera/microphone tracks; create PeerConnection, SDP offer/answer, ICE candidate exchange; render remote/local video; and apply mute/camera controls to real tracks.
4. Add TURN configuration for restrictive NATs and test across separate networks/devices.
5. For larger group calls, connect clients to an SFU. The current Durable Object Worker is signaling/presence only; it does not relay audio/video media.
6. Wire Cloudinary uploads into the Android media picker flow and secure uploads with signed server-side parameters.
7. Replace demo-open Supabase RLS and Storage policies with authenticated, participant-scoped policies.
8. Run Android Gradle build and device tests before producing a release APK.

## Important

Do not describe the app as having working live audio/video until the WebRTC media layer and two-device tests pass. The Cloudflare WebSocket client added here is the first signaling transport step, not a complete calling implementation.

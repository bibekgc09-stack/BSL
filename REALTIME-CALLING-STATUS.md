# BSL real-time calling implementation status

Branch: `feature/realtime-calling`

## Implemented in this branch

- Removed the automatic fake incoming-call popup.
- Added OkHttp WebSocket signaling client for the Cloudflare Durable Object room (accepts `https://`, `http://`, `wss://` and `ws://` base URLs).
- Added native Android WebRTC SDK dependency and a 1:1 PeerConnection engine.
- Added microphone audio capture and optional camera video capture.
- Added SDP offer/answer exchange and ICE candidate signaling, including buffering candidates that arrive before remote SDP.
- Added local and remote SurfaceViewRenderer attachment to the call screen.
- Added shared UUID room IDs to call invitations so both devices can join the same room.
- Added actual mute, camera enable/disable, camera switching, and speaker route controls.
- Added working MediaProjection screen sharing: the screen capture replaces camera frames on the existing WebRTC video track.
- Added `ScreenShareService` foreground service (type `mediaProjection`) and required manifest permissions for Android 10+ screen capture.
- Added TURN server support through Gradle properties / CI secrets (`TURN_URL`, `TURN_USERNAME`, `TURN_CREDENTIAL`); STUN remains the fallback when TURN is not configured.
- Caller/answerer signaling role guards to ignore echoed offer/answer messages; ICE `sdpMid` null handling.
- Fixed incoming-call contacts missing from the contacts list, preserved incoming voice/video type, and corrected incoming vs outgoing call-log direction.
- Video call UI now keeps the remote video visible when local camera is off or while screen sharing.

## Configuration

Add these to `local.properties` or pass as Gradle `-P` properties (GitHub Actions secrets are already wired into `build-apk.yml`):

```properties
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key
TURN_URL=turn:global.turn.example.com:3478?transport=udp,turns:global.turn.example.com:5349?transport=tcp
TURN_USERNAME=turn-user
TURN_CREDENTIAL=turn-password
```

`TURN_URL` can contain comma-separated TURN/TURNS URLs.

## Deployed signaling service

- Health: https://bsl-video-call.bsl-video-call.workers.dev/health
- WebSocket room: `wss://bsl-video-call.bsl-video-call.workers.dev/ws/{roomId}`

The Worker forwards WebSocket signaling messages. It does not carry audio/video media.

## Not yet production-complete / requires validation

1. The repository still uses a fixed demo Supabase identity (`ME_ID`) rather than Supabase Auth user IDs. Real invitations between independent user accounts require authentication and participant-scoped RLS policies.
2. Supabase and TURN secrets must be configured in GitHub Actions (`SUPABASE_URL`, `SUPABASE_ANON_KEY`, `TURN_URL`, `TURN_USERNAME`, `TURN_CREDENTIAL`) and local Gradle properties for real network calls. TURN credentials should come from a trusted backend/credential service.
3. Audio route/speakerphone behavior, camera flip, and MediaProjection foreground-service flow need testing on physical devices.
4. Two physical devices on separate networks must complete audio/video calls and screen-sharing tests before this branch is considered production-ready.
5. The current client is 1:1. Group calling needs a real SFU; a Durable Object signaling room is not a media SFU.
6. Cloudinary integration, upload signing, Supabase RLS hardening, and full two-device QA remain.
7. Android build and real-device call tests must pass for the latest commit before a release APK is published.

## Important

This branch contains the native 1:1 WebRTC media implementation with TURN and screen-share support, but it must not be described as production-verified until GitHub Actions builds successfully and two physical devices complete audio/video calls over different networks.

# BSL real-time calling implementation status

Branch: `feature/realtime-calling`

## Implemented in this branch

- Removed the automatic fake incoming-call popup.
- Added OkHttp WebSocket signaling client for the Cloudflare Durable Object room.
- Added native Android WebRTC SDK dependency and a 1:1 PeerConnection engine.
- Added microphone audio capture and optional camera video capture.
- Added SDP offer/answer exchange and ICE candidate signaling, including buffering candidates that arrive before remote SDP.
- Added local and remote SurfaceViewRenderer attachment to the call screen.
- Added shared UUID room IDs to call invitations so both devices can join the same room.
- Added actual mute, camera enable/disable, and camera switching track controls.
- Added call connection state text to the call screen.

## Deployed signaling service

- Health: https://bsl-video-call.bsl-video-call.workers.dev/health
- WebSocket room: `wss://bsl-video-call.bsl-video-call.workers.dev/ws/{roomId}`

The Worker forwards WebSocket signaling messages. It does not carry audio/video media.

## Not yet production-complete / requires validation

1. The repository still uses a fixed demo Supabase identity (`ME_ID`) rather than Supabase Auth user IDs. Real invitations between independent user accounts require authentication and participant-scoped database policies.
2. Supabase project URL and anon key must be configured as GitHub Actions secrets (`SUPABASE_URL`, `SUPABASE_ANON_KEY`) and local Gradle properties for local builds.
3. Only a public STUN server is configured. Production calls need authenticated TURN credentials from a trusted backend and tests across mobile networks/NATs.
4. Screen-share permission currently changes the UI state but the MediaProjection stream is not yet attached to the WebRTC sender.
5. Audio route/speakerphone behavior needs device testing. Filters/effects are not implemented.
6. The current client is 1:1. Group calling needs a real SFU; a Durable Object signaling room is not a media SFU.
7. Cloudinary integration, upload signing, Supabase RLS hardening, and full two-device QA remain.
8. Android build and real-device call tests must pass before this branch is considered complete or a release APK is published.

## Important

This branch contains the first native 1:1 WebRTC media implementation, but it must not be described as production-verified until GitHub Actions builds successfully and two physical devices complete audio/video calls over different networks.

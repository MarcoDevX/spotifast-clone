# Test Plan

## Flow: Authentication and Library Access
- **F01-H1**: User logs in with Spotify. Expect to see `LibraryScreen`.
- **F01-N1**: Invalid credentials/cancel. Expect to stay on `LoginScreen`.

## Flow: Playback
- **F02-H1**: User clicks Play on a track. Expect `PlayerScreen` to update.
- **F02-E1**: Offline state. Expect graceful error message.

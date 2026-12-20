# Architecture: Spotifast Clone for Android

## 1. The Stack
*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose (Declarative, perfect for Apple Music/Bitchord-like UI)
*   **Network:** Retrofit (for Spotify Web API)
*   **Database (Local):** Room (Caching library, state)
*   **Authentication:** OAuth 2.0 via AppAuth for Android
*   **Playback:** Spotify App Remote SDK (for Premium playback) & Librespot (optional, for custom/local logic)
*   **Dependency Injection:** Hilt

## 2. Data Model (Schema - Local Caching/State)

```sql
-- Track cache for offline/UI
create table tracks (
  id text primary key,
  name text not null,
  artist text not null,
  album_art_url text,
  is_liked boolean default false
);

-- Playlist cache
create table playlists (
  id text primary key,
  name text not null,
  owner_id text not null
);
```

## 3. API Routes (Functional Map)
*   **GET /me/player/devices:** List connectable devices.
*   **PUT /me/player/play:** Start playback.
*   **GET /me/playlists:** Fetch user library.

## 4. Parts that Bite
*   **Token Refresh:** Spotify access tokens expire; need robust background refresh logic.
*   **Network Resilience:** Handling Spotify API rate limits during search/scrolling.
*   **UI Sync:** Jetpack Compose state management to ensure player UI matches actual Spotify playback state.

## 5. Build Order
1.  **Vertical Slice:** Authentication flow + Fetch and display Liked Songs list.
2.  **Must-haves:** Playback control (play/pause), Spotify Connect device picker.
3.  **Should-haves:** Search, Lyrics, Custom UI (Apple Music/Bitchord theme).
4.  **Could-haves:** Local files, MilkDrop.

# Recon Map: Spotifast Clone for Android

## 1. Scope
*   **App:** Spotifast (Core functionality: Spotify Premium playback + Connect)
*   **Platform:** Android
*   **Target Audience:** Personal use (personalized UI)

## 2. Source Mapping
*   **Spotify Documentation/API:** Data model, authentication flow, Connect mechanism.
*   **Spotifast Repository (GitHub):** Reference for logic (not code), features, and architecture.
*   **UI Inspiration:** Apple Music (clean, card-based), Bitchord (to be defined by user).

## 3. Screen Inventory
| ID | Screen | Purpose | Key Components |
|---|---|---|---|
| S01 | Login | Auth with Spotify API | Webview for login, Client ID input |
| S02 | Home | Library, recommendations | Card-based lists, play buttons |
| S03 | Player | Playback control | Album art, progress bar, play/pause, connect device picker |
| S04 | Settings | Soloist setup, appearance | Toggle switches, theme selector |

## 4. User Flows
*   **F01:** Connect account (Launch -> S01 -> Spotify Auth -> S02)
*   **F02:** Play music (S02 -> Select song -> S03)
*   **F03:** Change device (S03 -> Device picker)

## 5. Inferred Data Model (Based on Spotify API)
*   **PlaybackSession:** current_track_id, device_id, position, is_playing.
*   **LibraryItem:** playlist_id, track_id, album_id.

## 6. Next Step
`/replica-architect`

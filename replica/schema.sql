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

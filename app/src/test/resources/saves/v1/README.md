Files written by 1.0 (version code 1/2); never edit — each release must still read them; add a v2 folder when the format changes.

- `Night drive.lumiloop`: a named loop (filesDir/loops), written by `LoopCodec.encode`.
- `current.autosave`: the automatically kept loop, written by `LoopCodec.encodeWithName`; it was
  saved mid-take, so the last drum note has no note-off.
- `Test Song.lumisong`: `format1.mid` imported in learn mode (filesDir/songs), written by `SongCodec.encode`.
- `players.txt`: the player list, written by `PlayerCodec.encode` (stored in SharedPreferences "lumi", key "players").

Read by `SavedFormatV1Test`.

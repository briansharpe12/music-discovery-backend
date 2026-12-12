package com.briansharpe.musicdiscovery.playlistsong.dto;
import java.time.LocalDateTime;
public record PlaylistSongResponse(
        Long playlistId,
        Long songId,
        String songTitle,
        String artistName,
        Integer position,
        LocalDateTime addedAt
) { }

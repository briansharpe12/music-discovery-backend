package com.briansharpe.musicdiscovery.playlistsong.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlaylistSongRequest(
        @NotNull
        @Positive
        Integer position
) { }
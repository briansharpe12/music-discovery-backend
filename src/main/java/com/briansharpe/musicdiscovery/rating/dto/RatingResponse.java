package com.briansharpe.musicdiscovery.rating.dto;
public record RatingResponse(
        Long userId,
        Long songId,
        String username,
        String songTitle,
        String artistName,
        Integer rating
) { }
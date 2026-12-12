package com.briansharpe.musicdiscovery.playlistsong;
import com.briansharpe.musicdiscovery.playlistsong.dto.PlaylistSongRequest;
import com.briansharpe.musicdiscovery.playlistsong.dto.PlaylistSongResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/playlists/{playlistId}/songs")
public class PlaylistSongController {

    private final PlaylistSongService playlistSongService;

    public PlaylistSongController(PlaylistSongService playlistSongService) {this.playlistSongService = playlistSongService;}

    @PostMapping("/{songId}")
    public ResponseEntity<PlaylistSongResponse> addSongToPlaylist(@PathVariable Long playlistId, @PathVariable Long songId, @Valid @RequestBody PlaylistSongRequest request) {
        PlaylistSong returnedPlaylistSong = playlistSongService.addSongToPlaylist(playlistId, songId,request.position());
        PlaylistSongResponse responseEntity = new PlaylistSongResponse(
                        returnedPlaylistSong.getId().getPlaylistId(),
                        returnedPlaylistSong.getId().getSongId(),
                        returnedPlaylistSong.getSong().getTitle(),
                        returnedPlaylistSong.getSong().getArtist().getName(),
                        returnedPlaylistSong.getPosition(),
                        returnedPlaylistSong.getAddedAt()
                        );
        return ResponseEntity.status(HttpStatus.CREATED).body(responseEntity);
    }

    @GetMapping("/{songId}")
    public ResponseEntity<PlaylistSongResponse> getPlaylistSong(@PathVariable Long playlistId, @PathVariable Long songId) {
        PlaylistSong returnedPlaylistSong = playlistSongService.getPlaylistSong(playlistId,songId);
        PlaylistSongResponse responseEntity = new PlaylistSongResponse(
                        returnedPlaylistSong.getId().getPlaylistId(),
                        returnedPlaylistSong.getId().getSongId(),
                        returnedPlaylistSong.getSong().getTitle(),
                        returnedPlaylistSong.getSong().getArtist().getName(),
                        returnedPlaylistSong.getPosition(),
                        returnedPlaylistSong.getAddedAt()
                        );
        return ResponseEntity.status(HttpStatus.OK).body(responseEntity);
    }

    @GetMapping
    public ResponseEntity<List<PlaylistSongResponse>>
    getSongsByPlaylistId(
            @PathVariable Long playlistId) {

        List<PlaylistSong> returnedPlaylistSongs =
                playlistSongService.getSongsByPlaylistId(
                        playlistId
                );

        List<PlaylistSongResponse> responseEntities =
                new ArrayList<>(returnedPlaylistSongs.size());

        for (PlaylistSong playlistSong : returnedPlaylistSongs) {

            responseEntities.add(
                    new PlaylistSongResponse(
                            playlistSong.getId().getPlaylistId(),
                            playlistSong.getId().getSongId(),
                            playlistSong.getSong().getTitle(),
                            playlistSong.getSong()
                                    .getArtist()
                                    .getName(),
                            playlistSong.getPosition(),
                            playlistSong.getAddedAt()
                    )
            );
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responseEntities);
    }


    @PutMapping("/{songId}")
    public ResponseEntity<PlaylistSongResponse> updateSongPosition(
            @PathVariable Long playlistId,
            @PathVariable Long songId,
            @Valid @RequestBody PlaylistSongRequest request) {

        PlaylistSong updatedPlaylistSong =
                playlistSongService.updateSongPosition(
                        playlistId,
                        songId,
                        request.position()
                );

        PlaylistSongResponse responseEntity =
                new PlaylistSongResponse(
                        updatedPlaylistSong.getId().getPlaylistId(),
                        updatedPlaylistSong.getId().getSongId(),
                        updatedPlaylistSong.getSong().getTitle(),
                        updatedPlaylistSong.getSong()
                                .getArtist()
                                .getName(),
                        updatedPlaylistSong.getPosition(),
                        updatedPlaylistSong.getAddedAt()
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responseEntity);
    }


    @DeleteMapping("/{songId}")
    public ResponseEntity<Void> removeSongFromPlaylist(
            @PathVariable Long playlistId,
            @PathVariable Long songId) {

        playlistSongService.removeSongFromPlaylist(
                playlistId,
                songId
        );

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }
}
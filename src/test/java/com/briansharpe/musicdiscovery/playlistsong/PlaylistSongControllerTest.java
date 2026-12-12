package com.briansharpe.musicdiscovery.playlistsong;

import com.briansharpe.musicdiscovery.artist.Artist;
import com.briansharpe.musicdiscovery.exception.ResourceNotFoundException;
import com.briansharpe.musicdiscovery.playlistsong.dto.PlaylistSongRequest;
import com.briansharpe.musicdiscovery.song.Song;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlaylistSongController.class)
class PlaylistSongControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PlaylistSongService playlistSongService;


    @Test
    void shouldAddSongToPlaylist() throws Exception {

        // Arrange
        PlaylistSong playlistSong = createMockPlaylistSong(1L,2L,"Test Song","Test Artist",1);
        when(playlistSongService.addSongToPlaylist(1L,2L,1)).thenReturn(playlistSong);
        PlaylistSongRequest request = new PlaylistSongRequest(1);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/playlists/1/songs/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.playlistId").value(1))
                .andExpect(jsonPath("$.songId").value(2))
                .andExpect(jsonPath("$.songTitle").value("Test Song"))
                .andExpect(jsonPath("$.artistName").value("Test Artist"))
                .andExpect(jsonPath("$.position").value(1));

        // Verify
        verify(playlistSongService).addSongToPlaylist(1L,2L,1);
    }


    @Test
    void shouldGetPlaylistSong() throws Exception {

        // Arrange
        PlaylistSong playlistSong = createMockPlaylistSong(1L,2L,"Test Song","Test Artist",1);
        when(playlistSongService.getPlaylistSong(1L,2L)).thenReturn(playlistSong);

        // Act + Assert
        mockMvc.perform(get("/api/playlists/1/songs/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playlistId").value(1))
                .andExpect(jsonPath("$.songId").value(2))
                .andExpect(jsonPath("$.songTitle").value("Test Song"))
                .andExpect(jsonPath("$.position").value(1));

        // Verify
        verify(playlistSongService).getPlaylistSong(1L, 2L);
    }


    @Test
    void shouldGetSongsByPlaylistId() throws Exception {

        // Arrange
        PlaylistSong playlistSong1 = createMockPlaylistSong(1L,2L,"Song One","Test Artist",1);
        PlaylistSong playlistSong2 = createMockPlaylistSong(1L,3L,"Song Two","Test Artist", 2);
        when(playlistSongService.getSongsByPlaylistId(1L)).thenReturn(List.of(playlistSong1,playlistSong2));

        // Act + Assert
        mockMvc.perform(get("/api/playlists/1/songs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].songId").value(2))
                .andExpect(jsonPath("$[0].songTitle").value("Song One"))
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[1].songId").value(3))
                .andExpect(jsonPath("$[1].songTitle").value("Song Two"))
                .andExpect(jsonPath("$[1].position").value(2));

        // Verify
        verify(playlistSongService).getSongsByPlaylistId(1L);
    }


    @Test
    void shouldUpdateSongPosition() throws Exception {

        // Arrange
        PlaylistSong playlistSong = createMockPlaylistSong(1L,2L,"Test Song","Test Artist",3);
        when(playlistSongService.updateSongPosition(1L,2L,3)).thenReturn(playlistSong);
        PlaylistSongRequest request = new PlaylistSongRequest(3);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(put("/api/playlists/1/songs/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playlistId").value(1))
                .andExpect(jsonPath("$.songId").value(2))
                .andExpect(jsonPath("$.position").value(3));

        // Verify
        verify(playlistSongService).updateSongPosition(1L,2L,3);
    }


    @Test
    void shouldRemoveSongFromPlaylist() throws Exception {
        // Act + Assert
        mockMvc.perform(delete("/api/playlists/1/songs/2")).andExpect(status().isNoContent());

        // Verify
        verify(playlistSongService).removeSongFromPlaylist(1L,2L);
    }


    @Test
    void shouldReturnNotFoundWhenPlaylistSongMissing() throws Exception {
        // Arrange
        when(playlistSongService.getPlaylistSong(1L,2L)).thenThrow(new ResourceNotFoundException("Song with id 2 was not found in playlist with id 1"));

        // Act + Assert
        mockMvc.perform(get("/api/playlists/1/songs/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Song with id 2 was not found in playlist with id 1"));

        // Verify
        verify(playlistSongService).getPlaylistSong(1L,2L);
    }


    @Test
    void shouldRejectDuplicatePlaylistSong() throws Exception {
        // Arrange
        when(playlistSongService.addSongToPlaylist(1L,2L,1))
                .thenThrow(new IllegalArgumentException("This Song is already added to this playlist"));
        PlaylistSongRequest request = new PlaylistSongRequest(1);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/playlists/1/songs/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("This Song is already added to this playlist"));

        // Verify
        verify(playlistSongService).addSongToPlaylist(1L,2L,1);
    }


    @Test
    void shouldRejectInvalidPosition() throws Exception {
        // Arrange
        PlaylistSongRequest request = new PlaylistSongRequest(0);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/playlists/1/songs/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest());

        // Verify
        verifyNoInteractions(playlistSongService);
    }


    @Test
    void shouldReturnNotFoundWhenUpdatingMissingPlaylistSong() throws Exception {
        // Arrange
        when(playlistSongService.updateSongPosition(1L,2L,3))
                .thenThrow(new ResourceNotFoundException("PlaylistSong not found"));
        PlaylistSongRequest request = new PlaylistSongRequest(3);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(put("/api/playlists/1/songs/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PlaylistSong not found"));

        // Verify
        verify(playlistSongService).updateSongPosition(1L,2L, 3);
    }


    @Test
    void shouldReturnNotFoundWhenRemovingMissingPlaylistSong() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("PlaylistSong not found"))
                .when(playlistSongService).removeSongFromPlaylist(1L,2L);

        // Act + Assert
        mockMvc.perform(delete("/api/playlists/1/songs/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("PlaylistSong not found"));

        // Verify
        verify(playlistSongService).removeSongFromPlaylist(1L,2L);
    }


    private PlaylistSong createMockPlaylistSong(Long playlistId, Long songId, String songTitle, String artistName, Integer position) {

        PlaylistSong playlistSong = mock(PlaylistSong.class);
        PlaylistSongId id = new PlaylistSongId(playlistId, songId);
        Song song = mock(Song.class);
        Artist artist = mock(Artist.class);
        when(playlistSong.getId()).thenReturn(id);
        when(playlistSong.getSong()).thenReturn(song);
        when(song.getTitle()).thenReturn(songTitle);
        when(song.getArtist()).thenReturn(artist);
        when(artist.getName()).thenReturn(artistName);
        when(playlistSong.getPosition()).thenReturn(position);
        when(playlistSong.getAddedAt()).thenReturn(LocalDateTime.now());

        return playlistSong;
    }
}
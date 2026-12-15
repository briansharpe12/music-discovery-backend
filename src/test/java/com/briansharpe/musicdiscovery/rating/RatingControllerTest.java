package com.briansharpe.musicdiscovery.rating;

import com.briansharpe.musicdiscovery.artist.Artist;
import com.briansharpe.musicdiscovery.exception.ResourceNotFoundException;
import com.briansharpe.musicdiscovery.rating.dto.RatingRequest;
import com.briansharpe.musicdiscovery.song.Song;
import com.briansharpe.musicdiscovery.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RatingController.class)
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RatingService ratingService;


    @Test
    void shouldCreateRating() throws Exception {

        // Arrange
        Rating rating = createMockRating(1L,2L,"TestUser","Test Song","Test Artist",5);
        when(ratingService.createRating(1L,2L,5)).thenReturn(rating);
        RatingRequest request = new RatingRequest(5);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.songId").value(2))
                .andExpect(jsonPath("$.username").value("TestUser"))
                .andExpect(jsonPath("$.songTitle").value("Test Song"))
                .andExpect(jsonPath("$.artistName").value("Test Artist"))
                .andExpect(jsonPath("$.rating").value(5));

        // Verify
        verify(ratingService).createRating(1L,2L,5);
    }


    @Test
    void shouldGetRating() throws Exception {

        // Arrange
        Rating rating = createMockRating(1L,2L,"TestUser","Test Song","Test Artist",4);
        when(ratingService.getRating(1L,2L)).thenReturn(rating);

        // Act + Assert
        mockMvc.perform(get("/api/ratings/user/1/song/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.songId").value(2))
                .andExpect(jsonPath("$.songTitle").value("Test Song"))
                .andExpect(jsonPath("$.rating").value(4));

        // Verify
        verify(ratingService).getRating(1L,2L);
    }


    @Test
    void shouldGetRatingsByUserId() throws Exception {

        // Arrange
        Rating rating1 = createMockRating(1L,2L,"TestUser","Song One","Test Artist",5);
        Rating rating2 = createMockRating(1L,3L,"TestUser","Song Two","Test Artist",3);
        when(ratingService.getRatingsByUserId(1L)).thenReturn(List.of(rating1,rating2));

        // Act + Assert
        mockMvc.perform(get("/api/ratings/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(1))
                .andExpect(jsonPath("$[0].songId").value(2))
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[1].userId").value(1))
                .andExpect(jsonPath("$[1].songId").value(3))
                .andExpect(jsonPath("$[1].rating").value(3));

        // Verify
        verify(ratingService).getRatingsByUserId(1L);
    }


    @Test
    void shouldGetRatingsBySongId() throws Exception {

        // Arrange
        Rating rating1 = createMockRating(1L,2L,"TestUser1","Test Song","Test Artist",4);
        Rating rating2 = createMockRating(3L,2L,"TestUser2","Test Song","Test Artist",5);
        when(ratingService.getRatingsBySongId(2L)).thenReturn(List.of(rating1,rating2));

        // Act + Assert
        mockMvc.perform(get("/api/ratings/song/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(1))
                .andExpect(jsonPath("$[0].songId").value(2))
                .andExpect(jsonPath("$[0].rating").value(4))
                .andExpect(jsonPath("$[1].userId").value(3))
                .andExpect(jsonPath("$[1].songId").value(2))
                .andExpect(jsonPath("$[1].rating").value(5));

        // Verify
        verify(ratingService).getRatingsBySongId(2L);
    }


    @Test
    void shouldUpdateRating() throws Exception {

        // Arrange
        Rating rating = createMockRating(1L,2L,"TestUser","Test Song","Test Artist",1);
        when(ratingService.updateRating(1L,2L,1)).thenReturn(rating);
        RatingRequest request = new RatingRequest(1);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(put("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.songId").value(2))
                .andExpect(jsonPath("$.rating").value(1));

        // Verify
        verify(ratingService).updateRating(1L,2L,1);
    }


    @Test
    void shouldDeleteRating() throws Exception {

        // Act + Assert
        mockMvc.perform(delete("/api/ratings/user/1/song/2")).andExpect(status().isNoContent());

        // Verify
        verify(ratingService).deleteRating(1L,2L);
    }


    @Test
    void shouldReturnNotFoundWhenRatingMissing() throws Exception {

        // Arrange
        when(ratingService.getRating(1L,2L))
                .thenThrow(new ResourceNotFoundException("Rating not found"));

        // Act + Assert
        mockMvc.perform(get("/api/ratings/user/1/song/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Rating not found"));

        // Verify
        verify(ratingService).getRating(1L,2L);
    }


    @Test
    void shouldReturnNotFoundWhenUserMissing() throws Exception {

        // Arrange
        when(ratingService.createRating(1L,2L,5))
                .thenThrow(new ResourceNotFoundException("User not found"));
        RatingRequest request = new RatingRequest(5);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found"));

        // Verify
        verify(ratingService).createRating(1L,2L,5);
    }


    @Test
    void shouldReturnNotFoundWhenSongMissing() throws Exception {

        // Arrange
        when(ratingService.createRating(1L,2L,5))
                .thenThrow(new ResourceNotFoundException("Song not found"));
        RatingRequest request = new RatingRequest(5);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Song not found"));

        // Verify
        verify(ratingService).createRating(1L,2L,5);
    }


    @Test
    void shouldRejectDuplicateRating() throws Exception {

        // Arrange
        when(ratingService.createRating(1L,2L,5))
                .thenThrow(new IllegalArgumentException("This User has already rated this Song"));
        RatingRequest request = new RatingRequest(5);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("This User has already rated this Song"));

        // Verify
        verify(ratingService).createRating(1L,2L,5);
    }


    @Test
    void shouldRejectRatingBelowMinimum() throws Exception {

        // Arrange
        RatingRequest request = new RatingRequest(0);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest());

        // Verify
        verifyNoInteractions(ratingService);
    }


    @Test
    void shouldRejectRatingAboveMaximum() throws Exception {

        // Arrange
        RatingRequest request = new RatingRequest(6);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest());

        // Verify
        verifyNoInteractions(ratingService);
    }


    @Test
    void shouldRejectNullRating() throws Exception {

        // Arrange
        RatingRequest request = new RatingRequest(null);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(post("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest());

        // Verify
        verifyNoInteractions(ratingService);
    }


    @Test
    void shouldRejectInvalidRatingUpdate() throws Exception {

        // Arrange
        RatingRequest request = new RatingRequest(6);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(put("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isBadRequest());

        // Verify
        verifyNoInteractions(ratingService);
    }


    @Test
    void shouldReturnNotFoundWhenUpdatingMissingRating() throws Exception {

        // Arrange
        when(ratingService.updateRating(1L,2L,5))
                .thenThrow(new ResourceNotFoundException("Rating not found"));
        RatingRequest request = new RatingRequest(5);
        String requestJson = objectMapper.writeValueAsString(request);

        // Act + Assert
        mockMvc.perform(put("/api/ratings/user/1/song/2").contentType(MediaType.APPLICATION_JSON).content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Rating not found"));

        // Verify
        verify(ratingService).updateRating(1L,2L,5);
    }


    @Test
    void shouldReturnNotFoundWhenDeletingMissingRating() throws Exception {

        // Arrange
        doThrow(new ResourceNotFoundException("Rating not found"))
                .when(ratingService).deleteRating(1L,2L);

        // Act + Assert
        mockMvc.perform(delete("/api/ratings/user/1/song/2"))
                .andExpect(status().isNotFound());

        // Verify
        verify(ratingService).deleteRating(1L,2L);
    }


    private Rating createMockRating(Long userId, Long songId, String username, String songTitle, String artistName, Integer ratingValue) {

        Rating rating = mock(Rating.class);
        RatingId id = new RatingId(userId,songId);
        User user = mock(User.class);
        Song song = mock(Song.class);
        Artist artist = mock(Artist.class);

        when(rating.getId()).thenReturn(id);
        when(rating.getUser()).thenReturn(user);
        when(user.getUsername()).thenReturn(username);
        when(rating.getSong()).thenReturn(song);
        when(song.getTitle()).thenReturn(songTitle);
        when(song.getArtist()).thenReturn(artist);
        when(artist.getName()).thenReturn(artistName);
        when(rating.getRating()).thenReturn(ratingValue);

        return rating;
    }
}
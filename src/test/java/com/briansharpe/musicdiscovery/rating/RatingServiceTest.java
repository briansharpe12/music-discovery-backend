package com.briansharpe.musicdiscovery.rating;
import com.briansharpe.musicdiscovery.artist.Artist;
import com.briansharpe.musicdiscovery.exception.ResourceNotFoundException;
import com.briansharpe.musicdiscovery.user.User;
import com.briansharpe.musicdiscovery.user.UserRepository;
import com.briansharpe.musicdiscovery.song.Song;
import com.briansharpe.musicdiscovery.song.SongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SongRepository songRepository;

    private RatingService ratingService;

    @BeforeEach
    void setUp() {ratingService = new RatingService(ratingRepository,userRepository,songRepository);}


    @Test
    void shouldCreateRating() {
        // Arrange
        User user = mock(User.class);
        Song song = mock(Song.class);
        when(user.getId()).thenReturn(1L);
        when(song.getId()).thenReturn(2L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(songRepository.findById(2L)).thenReturn(Optional.of(song));
        when(ratingRepository.existsByUserIdAndSongId(1L,2L)).thenReturn(false);

        Rating savedRating = new Rating(user,song,5);
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act + Assert
        Rating result = ratingService.createRating(1L,2L,5);
        assertEquals(new RatingId(1L,2L), result.getId());
        assertEquals(user, result.getUser());
        assertEquals(song, result.getSong());
        assertEquals(5, result.getRating());

        // Verify
        verify(userRepository).findById(1L);
        verify(songRepository).findById(2L);
        verify(ratingRepository).existsByUserIdAndSongId(1L,2L);
        verify(ratingRepository).save(any(Rating.class));
    }


    @Test
    void shouldThrowWhenCreatingRatingForMissingUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.createRating(1L,2L,5));

        // Verify
        verify(userRepository).findById(1L);
        verify(songRepository, never()).findById(anyLong());
        verify(ratingRepository, never()).existsByUserIdAndSongId(anyLong(),anyLong());
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldThrowWhenCreatingRatingForMissingSong() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(songRepository.findById(2L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.createRating(1L,2L,5));

        // Verify
        verify(userRepository).findById(1L);
        verify(songRepository).findById(2L);
        verify(ratingRepository, never()).existsByUserIdAndSongId(anyLong(),anyLong());
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldRejectDuplicateRating() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(songRepository.findById(2L)).thenReturn(Optional.of(song));
        when(ratingRepository.existsByUserIdAndSongId(1L,2L)).thenReturn(true);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> ratingService.createRating(1L,2L,5));

        // Verify
        verify(userRepository).findById(1L);
        verify(songRepository).findById(2L);
        verify(ratingRepository).existsByUserIdAndSongId(1L,2L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldRejectInvalidRating() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(songRepository.findById(2L)).thenReturn(Optional.of(song));
        when(ratingRepository.existsByUserIdAndSongId(1L,2L)).thenReturn(false);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> ratingService.createRating(1L,2L,6));

        // Verify
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldGetRating() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);
        Rating rating = new Rating(user,song,4);
        RatingId id = new RatingId(1L,2L);

        when(ratingRepository.findById(id)).thenReturn(Optional.of(rating));

        // Act + Assert
        Rating result = ratingService.getRating(1L,2L);
        assertEquals(rating, result);
        assertEquals(4, result.getRating());

        // Verify
        verify(ratingRepository).findById(id);
    }


    @Test
    void shouldThrowWhenRatingNotFound() {
        // Arrange
        RatingId id = new RatingId(1L,2L);
        when(ratingRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.getRating(1L,2L));

        // Verify
        verify(ratingRepository).findById(id);
    }


    @Test
    void shouldGetRatingsByUserId() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song1 = new Song("Song1",180,artist);
        Song song2 = new Song("Song2",200,artist);

        Rating rating1 = new Rating(user,song1,5);
        Rating rating2 = new Rating(user,song2,3);

        List<Rating> ratings = new ArrayList<>();
        ratings.add(rating1);
        ratings.add(rating2);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(ratingRepository.findByUserId(1L)).thenReturn(ratings);

        // Act + Assert
        List<Rating> result = ratingService.getRatingsByUserId(1L);
        assertEquals(ratings, result);
        assertEquals(2, result.size());
        assertEquals(5, result.get(0).getRating());
        assertEquals(3, result.get(1).getRating());

        // Verify
        verify(userRepository).findById(1L);
        verify(ratingRepository).findByUserId(1L);
    }


    @Test
    void shouldGetRatingsBySongId() {
        // Arrange
        User user1 = new User("TestUser1","testuser1@email.com");
        User user2 = new User("TestUser2","testuser2@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);

        Rating rating1 = new Rating(user1,song,4);
        Rating rating2 = new Rating(user2,song,5);

        List<Rating> ratings = new ArrayList<>();
        ratings.add(rating1);
        ratings.add(rating2);

        when(songRepository.findById(2L)).thenReturn(Optional.of(song));
        when(ratingRepository.findBySongId(2L)).thenReturn(ratings);

        // Act + Assert
        List<Rating> result = ratingService.getRatingsBySongId(2L);
        assertEquals(ratings, result);
        assertEquals(2, result.size());
        assertEquals(4, result.get(0).getRating());
        assertEquals(5, result.get(1).getRating());

        // Verify
        verify(songRepository).findById(2L);
        verify(ratingRepository).findBySongId(2L);
    }


    @Test
    void shouldThrowWhenGettingRatingsForMissingUser() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.getRatingsByUserId(1L));

        // Verify
        verify(userRepository).findById(1L);
        verify(ratingRepository, never()).findByUserId(anyLong());
    }


    @Test
    void shouldThrowWhenGettingRatingsForMissingSong() {
        // Arrange
        when(songRepository.findById(2L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.getRatingsBySongId(2L));

        // Verify
        verify(songRepository).findById(2L);
        verify(ratingRepository, never()).findBySongId(anyLong());
    }


    @Test
    void shouldUpdateRating() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);
        Rating rating = new Rating(user,song,3);
        RatingId id = new RatingId(1L,2L);

        when(ratingRepository.findById(id)).thenReturn(Optional.of(rating));
        when(ratingRepository.save(rating)).thenReturn(rating);

        // Act + Assert
        Rating result = ratingService.updateRating(1L,2L,1);
        assertEquals(1, result.getRating());

        // Verify
        verify(ratingRepository).findById(id);
        verify(ratingRepository).save(rating);
    }


    @Test
    void shouldThrowWhenUpdatingMissingRating() {
        // Arrange
        RatingId id = new RatingId(1L,2L);
        when(ratingRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.updateRating(1L,2L,5));

        // Verify
        verify(ratingRepository).findById(id);
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldRejectInvalidRatingUpdate() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);
        Rating rating = new Rating(user,song,3);
        RatingId id = new RatingId(1L,2L);

        when(ratingRepository.findById(id)).thenReturn(Optional.of(rating));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> ratingService.updateRating(1L,2L,0));
        assertEquals(3, rating.getRating());

        // Verify
        verify(ratingRepository).findById(id);
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldRejectNullRatingUpdate() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);
        Rating rating = new Rating(user,song,3);
        RatingId id = new RatingId(1L,2L);

        when(ratingRepository.findById(id)).thenReturn(Optional.of(rating));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> ratingService.updateRating(1L,2L,null));
        assertEquals(3, rating.getRating());

        // Verify
        verify(ratingRepository).findById(id);
        verify(ratingRepository, never()).save(any(Rating.class));
    }


    @Test
    void shouldDeleteRating() {
        // Arrange
        User user = new User("TestUser","testuser@email.com");
        Artist artist = new Artist("Test Artist");
        Song song = new Song("Test Song",180,artist);
        Rating rating = new Rating(user,song,4);
        RatingId id = new RatingId(1L,2L);

        when(ratingRepository.findById(id)).thenReturn(Optional.of(rating));

        // Act
        ratingService.deleteRating(1L,2L);

        // Verify
        verify(ratingRepository).findById(id);
        verify(ratingRepository).delete(rating);
    }


    @Test
    void shouldThrowWhenDeletingMissingRating() {
        // Arrange
        RatingId id = new RatingId(1L,2L);
        when(ratingRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class, () -> ratingService.deleteRating(1L,2L));

        // Verify
        verify(ratingRepository).findById(id);
        verify(ratingRepository, never()).delete(any(Rating.class));
    }
}
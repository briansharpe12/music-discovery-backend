package com.briansharpe.musicdiscovery.rating;
import com.briansharpe.musicdiscovery.artist.Artist;
import com.briansharpe.musicdiscovery.artist.ArtistRepository;
import com.briansharpe.musicdiscovery.song.Song;
import com.briansharpe.musicdiscovery.song.SongRepository;
import com.briansharpe.musicdiscovery.user.User;
import com.briansharpe.musicdiscovery.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RatingRepositoryTest {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private EntityManager entityManager;


    @Test
    void saveAndRetrieveRating() {
        // Arrange: Save parent entities before creating Rating relationship
        User user = new User("RatingTestUser", "ratingtest@email.com");
        User savedUser = userRepository.save(user);
        Artist artist = new Artist("Repository Test Artist");
        Artist savedArtist = artistRepository.save(artist);
        Song song = new Song("Repository Test Song",180,savedArtist);
        Song savedSong = songRepository.save(song);

        Rating rating = new Rating(savedUser,savedSong,5);
        ratingRepository.saveAndFlush(rating);
        RatingId expectedId = new RatingId(savedUser.getId(), savedSong.getId());
        entityManager.clear();

        // Act
        Rating retrievedRating = ratingRepository.findById(expectedId).orElseThrow();

        // Assert:
        // 1st: composite primary key
        assertEquals(savedUser.getId(), retrievedRating.getId().getUserId());
        assertEquals(savedSong.getId(), retrievedRating.getId().getSongId());

        // 2nd: relationships
        assertEquals(savedUser.getId(), retrievedRating.getUser().getId());
        assertEquals(savedSong.getId(), retrievedRating.getSong().getId());

        // 3rd: rating value
        assertEquals(5, retrievedRating.getRating());
    }


    @Test
    void shouldFindRatingsByUserIdAndSongId() {
        // Arrange Users + Artist + Songs
        User user1 = new User("RatingUser1","ratinguser1@email.com");
        User user2 = new User("RatingUser2","ratinguser2@email.com");
        User savedUser1 = userRepository.save(user1);
        User savedUser2 = userRepository.save(user2);

        Artist artist = new Artist("Test Artist");
        Artist savedArtist = artistRepository.save(artist);
        Song song1 = new Song("Song1",180,savedArtist);
        Song song2 = new Song("Song2",200,savedArtist);
        Song savedSong1 = songRepository.save(song1);
        Song savedSong2 = songRepository.save(song2);

        Rating rating1 = new Rating(savedUser1,savedSong1,5);
        Rating rating2 = new Rating(savedUser1,savedSong2,3);
        Rating rating3 = new Rating(savedUser2,savedSong1,4);

        ratingRepository.save(rating1);
        ratingRepository.save(rating2);
        ratingRepository.saveAndFlush(rating3);
        entityManager.clear();

        // Act
        List<Rating> userRatings = ratingRepository.findByUserId(savedUser1.getId());
        List<Rating> songRatings = ratingRepository.findBySongId(savedSong1.getId());

        // Assert
        assertEquals(2, userRatings.size());
        assertEquals(2, songRatings.size());

        for (Rating rating : userRatings) {
            assertEquals(savedUser1.getId(), rating.getUser().getId());
        }

        for (Rating rating : songRatings) {
            assertEquals(savedSong1.getId(), rating.getSong().getId());
        }

        // Verify existence query
        assertTrue(ratingRepository.existsByUserIdAndSongId(savedUser1.getId(),savedSong1.getId()));
        assertFalse(ratingRepository.existsByUserIdAndSongId(savedUser2.getId(),savedSong2.getId()));
    }


    @Test
    void shouldUpdateAndDeleteRating() {
        // Arrange
        User user = userRepository.save(new User("UpdateRatingUser","updaterating@email.com"));
        Artist artist = artistRepository.save(new Artist("Test Artist"));
        Song song = songRepository.save(new Song("Test Song",180,artist));
        Rating rating = new Rating(user,song,1);

        ratingRepository.saveAndFlush(rating);
        RatingId id = new RatingId(user.getId(),song.getId());
        entityManager.clear();

        // Act: Update existing Rating
        Rating existingRating = ratingRepository.findById(id).orElseThrow();
        existingRating.setRating(5);
        ratingRepository.saveAndFlush(existingRating);
        entityManager.clear();

        // Assert
        Rating updatedRating = ratingRepository.findById(id).orElseThrow();
        assertEquals(5, updatedRating.getRating());

        // Act + Assert: Delete Rating
        ratingRepository.delete(updatedRating);
        ratingRepository.flush();
        entityManager.clear();

        assertFalse(ratingRepository.existsById(id));
    }


    @Test
    void shouldRejectDuplicateRating() {
        // Arrange
        User user = userRepository.save(new User("DuplicateRatingUser","duplicaterating@email.com"));
        Artist artist = artistRepository.save(new Artist("Test Artist"));
        Song song = songRepository.save(new Song("Test Song",180,artist));

        ratingRepository.saveAndFlush(new Rating(user,song,3));
        entityManager.clear();

        User savedUser = userRepository.findById(user.getId()).orElseThrow();
        Song savedSong = songRepository.findById(song.getId()).orElseThrow();
        Rating duplicateRating = new Rating(savedUser,savedSong,5);

        // Act + Assert
        assertThrows(DataIntegrityViolationException.class, () -> ratingRepository.saveAndFlush(duplicateRating));
    }
}
package com.briansharpe.musicdiscovery.rating;
import com.briansharpe.musicdiscovery.exception.ResourceNotFoundException;
import com.briansharpe.musicdiscovery.user.User;
import com.briansharpe.musicdiscovery.user.UserRepository;
import com.briansharpe.musicdiscovery.song.Song;
import com.briansharpe.musicdiscovery.song.SongRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;

    public RatingService(RatingRepository ratingRepository, UserRepository userRepository, SongRepository songRepository) {
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
        this.songRepository = songRepository;
    }

    @Transactional
    public Rating createRating(Long userId, Long songId, Integer rating) {
        User user = userRepository.findById(userId).orElseThrow(()
                -> new ResourceNotFoundException("User not found with provided id: " + userId));
        Song song = songRepository.findById(songId).orElseThrow(()
                -> new ResourceNotFoundException("Song not found with provided id: " + songId));
        if (ratingRepository.existsByUserIdAndSongId(userId, songId)) {
            throw new IllegalArgumentException("This User has already rated this Song");
        }
        Rating newRating = new Rating(user, song, rating);
        return ratingRepository.save(newRating);
    }


    public Rating getRating(Long userId, Long songId) {
        RatingId id = new RatingId(userId, songId);
        return ratingRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Rating for Song with id " + songId + " was not found for User with id " + userId));
    }

    public List<Rating> getRatingsByUserId(Long userId) {
        userRepository.findById(userId).orElseThrow(()
                -> new ResourceNotFoundException("User not found with provided id: " + userId));
        return ratingRepository.findByUserId(userId);
    }

    public List<Rating> getRatingsBySongId(Long songId) {
        songRepository.findById(songId).orElseThrow(()
                -> new ResourceNotFoundException("Song not found with provided id: " + songId));
        return ratingRepository.findBySongId(songId);
    }

    @Transactional
    public Rating updateRating(Long userId, Long songId, Integer rating) {
        Rating existingRating = getRating(userId, songId);
        existingRating.setRating(rating);
        return ratingRepository.save(existingRating);
    }

    @Transactional
    public void deleteRating(Long userId, Long songId) {
        Rating existingRating = getRating(userId, songId);
        ratingRepository.delete(existingRating);
    }
}
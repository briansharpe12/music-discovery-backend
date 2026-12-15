package com.briansharpe.musicdiscovery.rating;
import com.briansharpe.musicdiscovery.rating.dto.RatingRequest;
import com.briansharpe.musicdiscovery.rating.dto.RatingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {this.ratingService = ratingService;}

    @PostMapping("/user/{userId}/song/{songId}")
    public ResponseEntity<RatingResponse> createRating(@PathVariable Long userId, @PathVariable Long songId, @Valid @RequestBody RatingRequest request) {
        Rating returnedRating = ratingService.createRating(userId,songId,request.rating());
        RatingResponse responseEntity = new RatingResponse(
                returnedRating.getId().getUserId(),
                returnedRating.getId().getSongId(),
                returnedRating.getUser().getUsername(),
                returnedRating.getSong().getTitle(),
                returnedRating.getSong().getArtist().getName(),
                returnedRating.getRating()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(responseEntity);
    }


    @GetMapping("/user/{userId}/song/{songId}")
    public ResponseEntity<RatingResponse> getRating(@PathVariable Long userId, @PathVariable Long songId) {
        Rating returnedRating = ratingService.getRating(userId,songId);
        RatingResponse responseEntity = new RatingResponse(
                returnedRating.getId().getUserId(),
                returnedRating.getId().getSongId(),
                returnedRating.getUser().getUsername(),
                returnedRating.getSong().getTitle(),
                returnedRating.getSong().getArtist().getName(),
                returnedRating.getRating()
        );
        return ResponseEntity.status(HttpStatus.OK).body(responseEntity);
    }


    @GetMapping("/user/{userId}")
    public ResponseEntity<List<RatingResponse>> getRatingsByUserId(@PathVariable Long userId) {

        List<Rating> returnedRatings = ratingService.getRatingsByUserId(userId);

        List<RatingResponse> responseEntities = new ArrayList<>(returnedRatings.size());

        for (Rating rating : returnedRatings) {

            responseEntities.add(
                    new RatingResponse(
                            rating.getId().getUserId(),
                            rating.getId().getSongId(),
                            rating.getUser().getUsername(),
                            rating.getSong().getTitle(),
                            rating.getSong().getArtist().getName(),
                            rating.getRating()
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseEntities);
    }


    @GetMapping("/song/{songId}")
    public ResponseEntity<List<RatingResponse>> getRatingsBySongId(@PathVariable Long songId) {

        List<Rating> returnedRatings = ratingService.getRatingsBySongId(songId);

        List<RatingResponse> responseEntities = new ArrayList<>(returnedRatings.size());

        for (Rating rating : returnedRatings) {

            responseEntities.add(
                    new RatingResponse(
                            rating.getId().getUserId(),
                            rating.getId().getSongId(),
                            rating.getUser().getUsername(),
                            rating.getSong().getTitle(),
                            rating.getSong().getArtist().getName(),
                            rating.getRating()
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseEntities);
    }


    @PutMapping("/user/{userId}/song/{songId}")
    public ResponseEntity<RatingResponse> updateRating(@PathVariable Long userId, @PathVariable Long songId, @Valid @RequestBody RatingRequest request) {
        Rating updatedRating = ratingService.updateRating(userId,songId,request.rating());
        RatingResponse responseEntity = new RatingResponse(
                updatedRating.getId().getUserId(),
                updatedRating.getId().getSongId(),
                updatedRating.getUser().getUsername(),
                updatedRating.getSong().getTitle(),
                updatedRating.getSong().getArtist().getName(),
                updatedRating.getRating()
        );
        return ResponseEntity.status(HttpStatus.OK).body(responseEntity);
    }


    @DeleteMapping("/user/{userId}/song/{songId}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long userId, @PathVariable Long songId) {
        ratingService.deleteRating(userId,songId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
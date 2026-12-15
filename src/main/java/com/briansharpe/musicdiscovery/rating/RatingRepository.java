package com.briansharpe.musicdiscovery.rating;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RatingRepository extends JpaRepository<Rating, RatingId> {
    List<Rating> findByUserId(Long userId);
    List<Rating> findBySongId(Long songId);
    boolean existsByUserIdAndSongId(Long userId, Long songId);
}
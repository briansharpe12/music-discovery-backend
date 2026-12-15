package com.briansharpe.musicdiscovery.rating;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class RatingId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "song_id")
    private Long songId;

    // constructors
    protected RatingId() {}
    public RatingId(Long userId, Long songId) {
        this.userId = userId;
        this.songId = songId;
    }

    // getters
    public Long getUserId() {return userId;}
    public Long getSongId() {return songId;}

    // equality
    @Override
    public boolean equals(Object o) {
        if (this == o) {return true;}
        if (o == null || getClass() != o.getClass()) {return false;}
        RatingId that = (RatingId) o;
        return Objects.equals(userId, that.userId) && Objects.equals(songId, that.songId);
    }

    @Override
    public int hashCode() {return Objects.hash(userId, songId);}
}
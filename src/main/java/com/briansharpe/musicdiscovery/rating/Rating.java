package com.briansharpe.musicdiscovery.rating;
import com.briansharpe.musicdiscovery.user.User;
import com.briansharpe.musicdiscovery.song.Song;
import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "ratings")
public class Rating implements Persistable<RatingId> {

    @EmbeddedId
    private RatingId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @MapsId("songId")
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Transient
    private boolean newRating = true;

    // constructors
    protected Rating() {}
    public Rating(User user, Song song, Integer rating) {
        setUser(user);
        setSong(song);
        setRating(rating);
        this.id = new RatingId(user.getId(), song.getId());
    }

    // lifecycle
    @PostPersist
    @PostLoad
    protected void markNotNew() {newRating = false;}

    // getters
    @Override
    public RatingId getId() {return id;}
    public User getUser() {return user;}
    public Song getSong() {return song;}
    public Integer getRating() {return rating;}

    @Override
    public boolean isNew() {return newRating;}

    // setters with validation
    private void setUser(User user) {
        if (user == null) {throw new IllegalArgumentException("User cannot be null");}
        this.user = user;
    }

    private void setSong(Song song) {
        if (song == null) {throw new IllegalArgumentException("Song cannot be null");}
        this.song = song;
    }

    public void setRating(Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {throw new IllegalArgumentException("Rating must be between 1 and 5");}
        this.rating = rating;
    }
}
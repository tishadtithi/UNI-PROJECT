package animerecommender;

import java.io.Serializable;
import java.util.UUID;

public class Anime implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String title;
    private String genre;
    private int rating;
    private String status;
    private String posterUrl;
    private String plot;

    public Anime(String title, String genre, int rating, String status, String posterUrl, String plot) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.status = status;
        this.posterUrl = posterUrl;
        this.plot = plot;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getPlot() { return plot; }
    public void setPlot(String plot) { this.plot = plot; }
}

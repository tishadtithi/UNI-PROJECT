package animerecommender;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DatabaseManager {
    private static final String FILE_PATH = "anime_db.txt";
    private static final String DELIMITER = "|||";
    private List<Anime> animeList;

    public DatabaseManager() {
        animeList = loadDatabase();
    }

    public List<Anime> getAllAnime() {
        return new ArrayList<>(animeList);
    }

    public void addAnime(Anime anime) {
        animeList.add(anime);
        saveDatabase();
    }

    public void updateAnime(Anime updated) {
        for (int i = 0; i < animeList.size(); i++) {
            if (animeList.get(i).getId().equals(updated.getId())) {
                animeList.set(i, updated);
                saveDatabase();
                return;
            }
        }
    }

    public void deleteAnime(String id) {
        animeList.removeIf(a -> a.getId().equals(id));
        saveDatabase();
    }

    public Anime getRecommendation() {
        if (animeList.isEmpty()) {
            return null;
        }
        
        List<Anime> highlyRated = new ArrayList<>();
        for (Anime a : animeList) {
            if (a.getRating() >= 8) highlyRated.add(a);
        }

        Random rand = new Random();
        if (!highlyRated.isEmpty()) {
            return highlyRated.get(rand.nextInt(highlyRated.size()));
        } else {
            return animeList.get(rand.nextInt(animeList.size()));
        }
    }

    private List<Anime> loadDatabase() {
        List<Anime> loadedList = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return loadedList;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|\\|\\|");
                if (parts.length >= 4) {
                    String id = parts[0];
                    String title = parts[1];
                    String genre = parts[2];
                    int rating = Integer.parseInt(parts[3]);
                    String posterUrl = parts.length > 4 ? parts[4] : "";
                    String status = parts.length > 5 ? parts[5] : "Plan to Watch";
                    String plot = parts.length > 6 ? parts[6].replace("\\n", "\n") : "";

                    Anime a = new Anime(title, genre, rating, status, posterUrl, plot);
                    a.setId(id);
                    loadedList.add(a);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to read from text file: " + e.getMessage());
        }
        return loadedList;
    }

    private void saveDatabase() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Anime a : animeList) {
                writer.print(a.getId());
                writer.print(DELIMITER);
                writer.print(a.getTitle());
                writer.print(DELIMITER);
                writer.print(a.getGenre());
                writer.print(DELIMITER);
                writer.print(a.getRating());
                writer.print(DELIMITER);
                writer.print(a.getPosterUrl() != null ? a.getPosterUrl() : "");
                writer.print(DELIMITER);
                writer.print(a.getStatus() != null ? a.getStatus() : "Plan to Watch");
                writer.print(DELIMITER);
                
                String safePlot = a.getPlot() != null ? a.getPlot().replace("\n", "\\n") : "";
                writer.println(safePlot);
            }
        } catch (IOException e) {
            System.err.println("Failed to write to text file: " + e.getMessage());
        }
    }
}

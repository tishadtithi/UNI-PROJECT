package animerecommender;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class AnimeCard extends JPanel {
    private Anime anime;
    private MainFrame mainFrame;
    
    public AnimeCard(Anime anime, MainFrame mainFrame) {
        this.anime = anime;
        this.mainFrame = mainFrame;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder(anime.getTitle()));
        setMaximumSize(new Dimension(800, 150));
        
        JLabel imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(100, 140));
        if (anime.getPosterUrl() != null && !anime.getPosterUrl().isEmpty()) {
            try {
                URL url = new java.net.URI(anime.getPosterUrl()).toURL();
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage().getScaledInstance(100, 140, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(img));
            } catch (Exception ex) {
                imageLabel.setText("No Image");
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            }
        } else {
            imageLabel.setText("No Image");
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        }
        add(imageLabel, BorderLayout.WEST);
        
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        
        detailsPanel.add(new JLabel("Genre: " + anime.getGenre()));
        detailsPanel.add(new JLabel("Rating: " + anime.getRating() + "/10"));
        detailsPanel.add(new JLabel("Status: " + (anime.getStatus() != null ? anime.getStatus() : "Plan to Watch")));
        
        String plotTxt = anime.getPlot() != null && !anime.getPlot().isEmpty() ? anime.getPlot() : "No synopsis available.";
        if (plotTxt.length() > 100) plotTxt = plotTxt.substring(0, 97) + "...";
        detailsPanel.add(new JLabel("<html>" + plotTxt + "</html>"));
        
        add(detailsPanel, BorderLayout.CENTER);
        
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton editBtn = new JButton("Update");
        editBtn.addActionListener(e -> mainFrame.loadAnimeIntoForm(anime));
        
        JButton delBtn = new JButton("Delete");
        delBtn.addActionListener(e -> mainFrame.deleteAnime(anime));
        
        actionsPanel.add(editBtn);
        actionsPanel.add(delBtn);
        add(actionsPanel, BorderLayout.EAST);
    }
}

package animerecommender;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class DetailsModal extends JDialog {
    
    public DetailsModal(JFrame parent, Anime anime) {
        super(parent, anime.getTitle(), true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        
        JPanel imagePanel = new JPanel();
        JLabel imageLabel = new JLabel();
        if (anime.getPosterUrl() != null && !anime.getPosterUrl().isEmpty()) {
            try {
                URL url = new java.net.URI(anime.getPosterUrl()).toURL();
                ImageIcon icon = new ImageIcon(url);
                Image img = icon.getImage().getScaledInstance(200, 280, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(img));
            } catch (Exception ex) {
                imageLabel.setText("No Image Available");
            }
        } else {
            imageLabel.setText("No Image Available");
        }
        imagePanel.add(imageLabel);
        add(imagePanel, BorderLayout.WEST);
        
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        detailsPanel.add(new JLabel("Title: " + anime.getTitle()));
        detailsPanel.add(Box.createVerticalStrut(5));
        detailsPanel.add(new JLabel("Genre: " + anime.getGenre()));
        detailsPanel.add(Box.createVerticalStrut(5));
        detailsPanel.add(new JLabel("Rating: " + anime.getRating() + "/10"));
        detailsPanel.add(Box.createVerticalStrut(5));
        detailsPanel.add(new JLabel("Status: " + (anime.getStatus() != null ? anime.getStatus() : "Plan to Watch")));
        detailsPanel.add(Box.createVerticalStrut(15));
        
        detailsPanel.add(new JLabel("Synopsis:"));
        JTextArea plotText = new JTextArea(anime.getPlot() != null ? anime.getPlot() : "No synopsis available.");
        plotText.setLineWrap(true);
        plotText.setWrapStyleWord(true);
        plotText.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(plotText);
        detailsPanel.add(scrollPane);
        
        add(detailsPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel();
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}

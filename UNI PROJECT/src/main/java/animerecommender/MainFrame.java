package animerecommender;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private DatabaseManager dbManager;
    private JPanel cardsContainer;
    
    private JTextField titleInput;
    private JTextField genreInput;
    private JSpinner ratingSpinner;
    private JTextField posterInput;
    private JComboBox<String> statusInput;
    private JTextArea plotInput;
    
    private Anime currentEditingAnime = null;
    
    public MainFrame() {
        super("Track Your Daily Animes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        try {
            Image icon = new ImageIcon("logo.png").getImage();
            setIconImage(icon);
        } catch (Exception e) {
        }
        
        dbManager = new DatabaseManager();
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JLabel titleLabel = new JLabel("Track Your Daily Animes");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JPanel rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightHeaderPanel.add(new JLabel("Search: "));
        JTextField searchField = new JTextField(15);
        rightHeaderPanel.add(searchField);
        
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> drawCards(searchField.getText()));
        rightHeaderPanel.add(searchBtn);
        
        JButton clearSearchBtn = new JButton("Clear Search");
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            drawCards();
        });
        rightHeaderPanel.add(clearSearchBtn);
        
        JButton recommendBtn = new JButton("Recommend Me!");
        recommendBtn.addActionListener(e -> handleRecommend());
        rightHeaderPanel.add(recommendBtn);
        
        headerPanel.add(rightHeaderPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        
        JPanel formPanel = buildFormPanel();
        splitPane.setLeftComponent(formPanel);
        
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        
        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        splitPane.setRightComponent(scrollPane);
        
        add(splitPane, BorderLayout.CENTER);
        
        drawCards();
    }
    
    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(15, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        formPanel.add(new JLabel("Title:"));
        titleInput = new JTextField();
        formPanel.add(titleInput);
        
        formPanel.add(new JLabel("Genre:"));
        genreInput = new JTextField();
        formPanel.add(genreInput);
        
        formPanel.add(new JLabel("Rating (1-10):"));
        ratingSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
        formPanel.add(ratingSpinner);
        
        formPanel.add(new JLabel("Status:"));
        statusInput = new JComboBox<>(new String[]{"Plan to Watch", "Watching", "Completed", "Dropped"});
        formPanel.add(statusInput);
        
        formPanel.add(new JLabel("Poster Image URL:"));
        posterInput = new JTextField();
        formPanel.add(posterInput);
        
        formPanel.add(new JLabel("Plot / Synopsis:"));
        plotInput = new JTextArea(3, 20);
        plotInput.setLineWrap(true);
        formPanel.add(new JScrollPane(plotInput));
        
        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> handleSave());
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> handleClear());
        
        actionPanel.add(saveBtn);
        actionPanel.add(clearBtn);
        formPanel.add(actionPanel);
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(formPanel, BorderLayout.NORTH);
        return wrapper;
    }
    
    public void drawCards() {
        drawCards(null);
    }

    public void drawCards(String query) {
        cardsContainer.removeAll();
        List<Anime> allAnime = dbManager.getAllAnime();
        
        for (Anime anime : allAnime) {
            if (query == null || query.isEmpty() || anime.getTitle().toLowerCase().contains(query.toLowerCase())) {
                AnimeCard card = new AnimeCard(anime, this);
                cardsContainer.add(card);
                cardsContainer.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }
        
        cardsContainer.revalidate();
        cardsContainer.repaint();
    }
    
    public void loadAnimeIntoForm(Anime anime) {
        currentEditingAnime = anime;
        titleInput.setText(anime.getTitle());
        genreInput.setText(anime.getGenre());
        ratingSpinner.setValue(anime.getRating());
        posterInput.setText(anime.getPosterUrl() != null ? anime.getPosterUrl() : "");
        statusInput.setSelectedItem(anime.getStatus() != null ? anime.getStatus() : "Plan to Watch");
        plotInput.setText(anime.getPlot() != null ? anime.getPlot() : "");
    }
    
    public void deleteAnime(Anime anime) {
        int result = JOptionPane.showConfirmDialog(this, "Delete " + anime.getTitle() + "?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            dbManager.deleteAnime(anime.getId());
            drawCards();
            handleClear();
        }
    }
    
    private void handleSave() {
        String title = titleInput.getText().trim();
        String genre = genreInput.getText().trim();
        int rating = (Integer) ratingSpinner.getValue();
        String posterUrl = posterInput.getText().trim();
        String status = (String) statusInput.getSelectedItem();
        String plot = plotInput.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (currentEditingAnime == null) {
            dbManager.addAnime(new Anime(title, genre, rating, status, posterUrl, plot));
        } else {
            currentEditingAnime.setTitle(title);
            currentEditingAnime.setGenre(genre);
            currentEditingAnime.setRating(rating);
            currentEditingAnime.setStatus(status);
            currentEditingAnime.setPosterUrl(posterUrl);
            currentEditingAnime.setPlot(plot);
            dbManager.updateAnime(currentEditingAnime);
        }

        drawCards();
        handleClear();
    }
    
    private void handleClear() {
        currentEditingAnime = null;
        titleInput.setText("");
        genreInput.setText("");
        posterInput.setText("");
        ratingSpinner.setValue(5);
        statusInput.setSelectedItem("Plan to Watch");
        plotInput.setText("");
    }
    
    private void handleRecommend() {
        Anime rec = dbManager.getRecommendation();
        if (rec == null) {
            JOptionPane.showMessageDialog(this, "Your database is empty! Add some anime first.", "No Data", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showAnimeDetailsPopup(rec);
        }
    }
    
    public void showAnimeDetailsPopup(Anime anime) {
        DetailsModal modal = new DetailsModal(this, anime);
        modal.setVisible(true);
    }
}

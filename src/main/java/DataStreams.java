import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreams extends JFrame {

    // GUI components
    private JTextArea originalTextArea;
    private JTextArea filteredTextArea;
    private JTextField searchField;
    private JButton loadButton, searchButton, quitButton;
    private Path currentFilePath;

    // Constructor sets up GUI
    public DataStreams() {
        super("Data Stream File Search");

        // === Create GUI Components ===
        originalTextArea = new JTextArea();
        filteredTextArea = new JTextArea();
        searchField = new JTextField(20);
        loadButton = new JButton("Load File");
        searchButton = new JButton("Search");
        quitButton = new JButton("Quit");

        // Make text areas read-only
        originalTextArea.setEditable(false);
        filteredTextArea.setEditable(false);

        // Add scroll bars
        JScrollPane originalScroll = new JScrollPane(originalTextArea);
        JScrollPane filteredScroll = new JScrollPane(filteredTextArea);

        // === Top panel for buttons and search field ===
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(loadButton);
        topPanel.add(searchButton);
        topPanel.add(quitButton);

        // === Split pane for side-by-side text areas ===
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, originalScroll, filteredScroll);
        splitPane.setDividerLocation(400);

        // === Add components to frame ===
        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        // === Button Actions ===
        loadButton.addActionListener(this::loadFile);
        searchButton.addActionListener(this::searchFile);
        quitButton.addActionListener(e -> System.exit(0));

        // === Window Settings ===
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // === Method to Load File ===
    private void loadFile(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            currentFilePath = chooser.getSelectedFile().toPath();

            try (Stream<String> lines = Files.lines(currentFilePath)) {
                List<String> allLines = lines.collect(Collectors.toList());
                originalTextArea.setText(String.join("\n", allLines));
                filteredTextArea.setText(""); // clear right side
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error loading file: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // === Method to Search File using Streams + Lambda ===
    private void searchFile(ActionEvent e) {
        if (currentFilePath == null) {
            JOptionPane.showMessageDialog(this, "Please load a file first.");
            return;
        }

        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search term.");
            return;
        }

        try (Stream<String> lines = Files.lines(currentFilePath)) {
            // 💡 Stream filtering using lambda
            List<String> filtered = lines
                    .filter(line -> line.toLowerCase().contains(searchTerm.toLowerCase()))
                    .collect(Collectors.toList());

            filteredTextArea.setText(String.join("\n", filtered));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading file: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // === Main Method ===
    public static void main(String[] args) {
        SwingUtilities.invokeLater(DataStreams::new);
    }
}

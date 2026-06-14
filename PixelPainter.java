import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class PixelPainter extends JFrame {

    private static final int CANVAS_SIZE = 512;
    private static final int TILE_SIZE = 16; // Default tile size
    private BufferedImage canvas;
    private Graphics2D g2d;
    private Color currentColor = Color.BLACK;
    private int currentBrushSize = 1;

    private JPanel canvasPanel;
    private JComboBox<Integer> brushSizeComboBox;
    private JButton colorButton;
    private JButton saveButton;
    private JButton loadButton;

    public PixelPainter() {
        setTitle("PixelPainter");
        setSize(CANVAS_SIZE + 100, CANVAS_SIZE + 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        canvas = new BufferedImage(CANVAS_SIZE, CANVAS_SIZE, BufferedImage.TYPE_INT_RGB);
        g2d = canvas.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, CANVAS_SIZE, CANVAS_SIZE);
        g2d.dispose();

        canvasPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(canvas, 0, 0, this);
            }
        };
        canvasPanel.setPreferredSize(new Dimension(CANVAS_SIZE, CANVAS_SIZE));
        canvasPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                drawPixel(e.getX(), e.getY());
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                drawPixel(e.getX(), e.getY());
            }
        });

        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new FlowLayout());

        brushSizeComboBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        brushSizeComboBox.setSelectedIndex(0);
        brushSizeComboBox.addActionListener(e -> currentBrushSize = (Integer) brushSizeComboBox.getSelectedItem());

        colorButton = new JButton("Choose Color");
        colorButton.addActionListener(e -> {
            Color selectedColor = JColorChooser.showDialog(this, "Choose a Color", currentColor);
            if (selectedColor != null) {
                currentColor = selectedColor;
            }
        });

        saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveCanvas());

        loadButton = new JButton("Load");
        loadButton.addActionListener(e -> loadCanvas());

        controlsPanel.add(new JLabel("Brush Size:"));
        controlsPanel.add(brushSizeComboBox);
        controlsPanel.add(colorButton);
        controlsPanel.add(saveButton);
        controlsPanel.add(loadButton);

        add(canvasPanel, BorderLayout.CENTER);
        add(controlsPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
    }

    private void drawPixel(int x, int y) {
        g2d = canvas.createGraphics();
        g2d.setColor(currentColor);
        int halfBrush = currentBrushSize / 2;
        g2d.fillRect(x - halfBrush, y - halfBrush, currentBrushSize, currentBrushSize);
        g2d.dispose();
        canvasPanel.repaint();
    }

    private void saveCanvas() {
        JFileChooser fileChooser = new JFileChooser();
        int returnValue = fileChooser.showSaveDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getPath() + ".png");
            }
            try {
                ImageIO.write(canvas, "PNG", file);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadCanvas() {
        JFileChooser fileChooser = new JFileChooser();
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                canvas = ImageIO.read(file);
                g2d = canvas.createGraphics();
                canvasPanel.repaint();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error loading file: " + ex.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PixelPainter painter = new PixelPainter();
            painter.setVisible(true);
        });
    }
}

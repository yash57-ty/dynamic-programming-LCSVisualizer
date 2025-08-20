import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class LCSVisualizer extends JFrame {
    private static final int CELL_SIZE = 50;
    private static final int DELAY = 300;
    private static final Color[] PROCESS_COLORS = {
        new Color(255, 182, 193), 
        new Color(173, 216, 230), 
        new Color(240, 230, 140), 
        new Color(144, 238, 144)  
    };
    private static final Color TRACE_COLOR = new Color(255, 105, 180); // Hot Pink
    private static final Color FINAL_COLOR = new Color(255, 215, 0);   // Gold
    private JPanel gridPanel;
    private JLabel[][] cells;
    private int[][] dp;
    private String s1, s2;

    public LCSVisualizer(String s1, String s2) {
        this.s1 = s1;
        this.s2 = s2;
        dp = new int[s1.length() + 1][s2.length() + 1];
        initializeUI();
        fillDPTable();
    }

    private void initializeUI() {
        setTitle("LCS Visualization");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
  
        gridPanel = new JPanel(new GridLayout(s1.length() + 1, s2.length() + 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setPaint(new GradientPaint(0, 0, Color.CYAN, getWidth(), getHeight(), Color.MAGENTA));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        cells = new JLabel[s1.length() + 1][s2.length() + 1];
        
       
        cells[0][0] = new JLabel("", SwingConstants.CENTER);
        cells[0][0].setForeground(Color.WHITE);
        cells[0][0].setFont(new Font("Arial", Font.BOLD, 16));
        gridPanel.add(cells[0][0]);
        
        for (int j = 1; j <= s2.length(); j++) {
            cells[0][j] = new JLabel(String.valueOf(s2.charAt(j-1)), SwingConstants.CENTER);
            cells[0][j].setForeground(Color.WHITE);
            cells[0][j].setFont(new Font("Arial", Font.BOLD, 16));
            gridPanel.add(cells[0][j]);
        }
        
        for (int i = 1; i <= s1.length(); i++) {
            
            cells[i][0] = new JLabel(String.valueOf(s1.charAt(i-1)), SwingConstants.CENTER);
            cells[i][0].setForeground(Color.WHITE);
            cells[i][0].setFont(new Font("Arial", Font.BOLD, 16));
            gridPanel.add(cells[i][0]);
            
           
            for (int j = 1; j <= s2.length(); j++) {
                cells[i][j] = new JLabel("", SwingConstants.CENTER);
                cells[i][j].setOpaque(true);
                cells[i][j].setBackground(Color.WHITE);
                cells[i][j].setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                cells[i][j].setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cells[i][j].setFont(new Font("Arial", Font.PLAIN, 14));
                gridPanel.add(cells[i][j]);
            }
        }
        
        add(gridPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void updateCell(int i, int j, int value, Color color) {
        SwingUtilities.invokeLater(() -> {
            cells[i][j].setText(String.valueOf(value));
            cells[i][j].setBackground(color);
            cells[i][j].setForeground(Color.BLACK);
        });
    }

    private void fillDPTable() {
        new Thread(() -> {
            
            for (int j = 0; j <= s2.length(); j++) {
                dp[0][j] = 0;
            }
            for (int i = 0; i <= s1.length(); i++) {
                dp[i][0] = 0;
            }

            for (int i = 1; i <= s1.length(); i++) {
                for (int j = 1; j <= s2.length(); j++) {
                    Color color = PROCESS_COLORS[(i + j) % PROCESS_COLORS.length];
                    if (s1.charAt(i-1) == s2.charAt(j-1)) {
                        dp[i][j] = dp[i-1][j-1] + 1;
                    } else {
                        dp[i][j] = Math.max(dp[i-1][j], dp[i][j-1]);
                    }
                    updateCell(i, j, dp[i][j], color);
                    try {
                        Thread.sleep(DELAY);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            highlightFinalTable();
            showTraceBack();
            showAllLCS();
        }).start();
    }

    private void highlightFinalTable() {
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                final int currentI = i;
                final int currentJ = j;
                SwingUtilities.invokeLater(() -> 
                    updateCell(currentI, currentJ, dp[currentI][currentJ], FINAL_COLOR));
                try {
                    Thread.sleep(DELAY / 2);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void showTraceBack() {
        int i = s1.length();
        int j = s2.length();
        while (i > 0 && j > 0) {
            final int currentI = i;
            final int currentJ = j;
            SwingUtilities.invokeLater(() -> 
                updateCell(currentI, currentJ, dp[currentI][currentJ], TRACE_COLOR));
            try {
                Thread.sleep(DELAY);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            if (s1.charAt(i-1) == s2.charAt(j-1)) {
                i--;
                j--;
            } else if (dp[i-1][j] > dp[i][j-1]) {
                i--;
            } else {
                j--;
            }
        }
    }

    private Set<String> findAllLCS(int i, int j, String current) {
        Set<String> results = new HashSet<>();
        if (i == 0 || j == 0) {
            results.add(current);
            return results;
        }

        if (s1.charAt(i-1) == s2.charAt(j-1)) {
            results.addAll(findAllLCS(i-1, j-1, s1.charAt(i-1) + current));
        } else {
            if (dp[i-1][j] >= dp[i][j-1]) {
                results.addAll(findAllLCS(i-1, j, current));
            }
            if (dp[i][j-1] >= dp[i-1][j]) {
                results.addAll(findAllLCS(i, j-1, current));
            }
        }
        return results;
    }

    private void showAllLCS() {
        Set<String> allLCS = findAllLCS(s1.length(), s2.length(), "");
        for (String lcs : allLCS) {
            JPanel panel = new JPanel();
            panel.setBackground(new Color(240, 248, 255));
            panel.add(new JLabel("<html><b>LCS:</b> " + lcs + "<br><b>Length:</b> " + lcs.length() + "</html>"));
            JOptionPane.showMessageDialog(this, panel, "LCS Result", 
                JOptionPane.INFORMATION_MESSAGE);
        }
        JOptionPane.showMessageDialog(this, 
            "Total unique LCS found: " + allLCS.size(),
            "LCS Complete",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        JPanel inputPanel = new JPanel(new GridLayout(2, 2));
        JTextField s1Field = new JTextField(10);
        JTextField s2Field = new JTextField(10);
        inputPanel.add(new JLabel("First String:"));
        inputPanel.add(s1Field);
        inputPanel.add(new JLabel("Second String:"));
        inputPanel.add(s2Field);

        int result = JOptionPane.showConfirmDialog(null, inputPanel, 
            "Enter Strings for LCS", JOptionPane.OK_CANCEL_OPTION);
            
        if (result == JOptionPane.OK_OPTION) {
            String s1 = s1Field.getText();
            String s2 = s2Field.getText();
            if (!s1.isEmpty() && !s2.isEmpty()) {
                SwingUtilities.invokeLater(() -> new LCSVisualizer(s1, s2));
            } else {
                JOptionPane.showMessageDialog(null, "Please enter valid strings!");
            }
        }
    }
}
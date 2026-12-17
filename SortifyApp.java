import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class SortifyApp extends JFrame {
    int[] arr, orig;
    DrawPanel panel = new DrawPanel();
    boolean sorting = false, paused = false;
    int comps = 0, swaps = 0, delay = 50, c1 = -1, c2 = -1;
    long startTime = 0;
    JLabel lblRes = new JLabel("Comparisons: 0 | Swaps: 0 | Time: 0ms");
    JLabel lblStat = new JLabel("Status: Ready");
    JComboBox<String> cbAlgo = new JComboBox<>(new String[]{"Bubble", "Selection", "Insertion"});
    JTextField txtSize = new JTextField("25", 3);
    JSlider sliderSpeed = new JSlider(1, 100, 50);

    public SortifyApp() {
        setTitle("Sortify Visualizer"); setSize(800, 500); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); setLayout(new BorderLayout());

        JButton btnGen = new JButton("New"), btnStart = new JButton("Start"), 
                btnPause = new JButton("Pause"), btnReset = new JButton("Reset");

        btnGen.addActionListener(e -> newArray());
        btnStart.addActionListener(e -> startSort());
        btnPause.addActionListener(e -> paused = !paused);
        btnReset.addActionListener(e -> reset());

        JPanel top = new JPanel();
        top.add(cbAlgo); top.add(new JLabel("Size:")); top.add(txtSize);
        top.add(btnGen); top.add(btnStart); top.add(btnPause); top.add(btnReset);
        top.add(sliderSpeed);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(lblRes); bottom.add(lblStat);

        add(top, BorderLayout.NORTH); add(panel, BorderLayout.CENTER); add(bottom, BorderLayout.SOUTH);
        newArray(); setVisible(true);
    }

    void newArray() {
        if (sorting) return;
        try {
            int n = Integer.parseInt(txtSize.getText().trim());
            arr = new int[n]; orig = new int[n];
            Random r = new Random();
            for (int i = 0; i < n; i++) arr[i] = orig[i] = r.nextInt(90) + 10;
            comps = swaps = c1 = c2 = 0; lblStat.setText("Status: Ready"); panel.repaint();
        } catch (Exception ignored) {}
    }

    void startSort() {
        if (sorting) return;
        sorting = true; comps = swaps = 0; startTime = System.currentTimeMillis();
        lblStat.setText("Status: Sorting...");
        new Thread(() -> {
            try {
                String alg = (String) cbAlgo.getSelectedItem();
                if (alg.equals("Bubble")) bubble();
                else if (alg.equals("Selection")) selection();
                else insertion();
                sorting = false; c1 = c2 = -1;
                lblStat.setText("Status: Done"); panel.repaint();
            } catch (InterruptedException ignored) {}
        }).start();
    }

    void bubble() throws InterruptedException {
        for (int i = 0; i < arr.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < arr.length - i - 1; j++) {
                step(j, j + 1);
                if (arr[j] > arr[j + 1]) { swap(j, j + 1); swapped = true; }
            }
            if (!swapped) break;
        }
    }

    void selection() throws InterruptedException {
        for (int i = 0; i < arr.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < arr.length; j++) {
                step(min, j);
                if (arr[j] < arr[min]) min = j;
            }
            if (min != i) swap(i, min);
        }
    }

    void insertion() throws InterruptedException {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i], j = i - 1;
            while (j >= 0) {
                step(j, i);
                if (arr[j] > key) { arr[j + 1] = arr[j]; swaps++; j--; update(); }
                else break;
            }
            arr[j + 1] = key;
        }
    }

    void step(int a, int b) throws InterruptedException {
        comps++; c1 = a; c2 = b; update();
    }

    void swap(int a, int b) throws InterruptedException {
        int t = arr[a]; arr[a] = arr[b]; arr[b] = t; swaps++; update();
    }

    void update() throws InterruptedException {
        panel.repaint();
        lblRes.setText(String.format("Comparisons: %d | Swaps: %d | Time: %dms", comps, swaps, System.currentTimeMillis() - startTime));
        delay = 105 - sliderSpeed.getValue();
        while (paused && sorting) Thread.sleep(50);
        Thread.sleep(delay);
    }

    void reset() {
        if (orig == null) return;
        sorting = false; paused = false; System.arraycopy(orig, 0, arr, 0, orig.length);
        comps = swaps = c1 = c2 = 0; lblStat.setText("Status: Reset"); panel.repaint();
    }

    class DrawPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (arr == null) return;
            int w = getWidth(), h = getHeight(), n = arr.length, bw = Math.max(2, w / n - 2);
            for (int i = 0; i < n; i++) {
                g.setColor(i == c1 || i == c2 ? Color.RED : Color.BLUE);
                int bh = (int) ((double) arr[i] / 100 * (h - 40));
                g.fillRect(i * (w / n) + 2, h - bh - 10, bw, bh);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SortifyApp::new);
    }
}
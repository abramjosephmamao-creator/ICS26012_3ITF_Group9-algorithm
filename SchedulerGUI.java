
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SchedulerGUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createFrame().setVisible(true));
    }

    static JFrame createFrame() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("SJF (Non-Preemptive)", new CpuPanel("SJF", false));
        tabs.addTab("SRTF (Preemptive)", new CpuPanel("SRTF", false));
        tabs.addTab("Priority (Preemptive)", new CpuPanel("PRIORITY", true));
        tabs.addTab("SCAN", new ScanPanel("SCAN"));
        tabs.addTab("LOOK", new ScanPanel("LOOK"));
        tabs.addTab("About", createAboutPanel());

        JFrame frame = new JFrame("CPU and Disk Scheduling");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(tabs);
        frame.setSize(950, 700);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    static JScrollPane titled(Component view, String title) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    static JPanel createAboutPanel() {
        Object[][] members = {
            {"Diasanta, Christal Marian B.", "SCAN (Disk)"},
            {"Mama-o, Abram Joseph L.", "SRTF (CPU)"},
            {"Padilla, Jozef Benedict M.", "LOOK (Disk)"},
            {"Valencia, Jamiel P.", "Priority Preemptive (CPU)"},
            {"Velasquez, Charles Justin V.", "SJF (CPU)"}
        };

        DefaultTableModel model = new DefaultTableModel(members, new Object[]{"Name", "Algorithm"}) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);

        JLabel heading = new JLabel("CPU and Disk Scheduling - Group Members", JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 18f));

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(titled(table, "Members"), BorderLayout.CENTER);
        return panel;
    }

    static class CpuPanel extends JPanel {

        final String algorithm;
        final DefaultTableModel input, output;
        final JTable inputTable;
        final JPanel gantt = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        final JTextArea summary = new JTextArea(6, 20);

        CpuPanel(String algorithm, boolean hasPriority) {
            super(new BorderLayout(8, 8));
            this.algorithm = algorithm;
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            input = new DefaultTableModel(new Object[]{"PID", "Arrival Time", "Burst Time"}, 0);
            if (hasPriority) {
                input.addColumn("Priority (lower = higher)");
            }
            output = new DefaultTableModel(
                    new Object[]{"PID", "AT", "BT", "CT", "TAT", "WT", "RT"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };

            inputTable = new JTable(input);
            inputTable.setRowHeight(22);
            inputTable.putClientProperty("terminateEditOnFocusLost", true);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
            buttons.add(button("Add Process", this::addRow));
            buttons.add(button("Remove Last", this::removeRow));
            buttons.add(button("Calculate", this::calculate));
            buttons.add(button("Reset / Clear", this::reset));

            JScrollPane inputPane = titled(inputTable, "Input");
            inputPane.setPreferredSize(new Dimension(900, 170));
            JPanel top = new JPanel(new BorderLayout());
            top.add(inputPane, BorderLayout.CENTER);
            top.add(buttons, BorderLayout.SOUTH);

            gantt.setBackground(Color.WHITE);
            JScrollPane ganttPane = titled(gantt, "Gantt Chart");
            ganttPane.setPreferredSize(new Dimension(900, 120));
            summary.setEditable(false);

            JPanel results = new JPanel(new BorderLayout(8, 8));
            results.add(ganttPane, BorderLayout.NORTH);
            results.add(titled(new JTable(output), "Results"), BorderLayout.CENTER);
            results.add(titled(summary, "Summary"), BorderLayout.SOUTH);

            add(top, BorderLayout.NORTH);
            add(results, BorderLayout.CENTER);
            reset();
        }

        void stopEditing() {
            if (inputTable.isEditing()) {
                inputTable.getCellEditor().stopCellEditing();
            }
        }

        void drawGantt(String[] pid, List<int[]> timeline) {
            gantt.removeAll();

            final int unit = 40;
            final int barH = 40;
            final int pad = 15;
            final int top = 5;
            final Color[] palette = {
                new Color(135, 206, 250), new Color(144, 238, 144), new Color(255, 218, 120),
                new Color(255, 160, 160), new Color(200, 170, 240), new Color(120, 220, 210),
                new Color(250, 190, 130), new Color(190, 210, 120)
            };

            int end = timeline.isEmpty() ? 0 : timeline.get(timeline.size() - 1)[2];

            JPanel canvas = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    FontMetrics fm = g2.getFontMetrics();

                    for (int[] seg : timeline) {
                        boolean idle = seg[0] == -1;
                        int x = pad + seg[1] * unit;
                        int w = (seg[2] - seg[1]) * unit;

                        g2.setColor(idle ? Color.LIGHT_GRAY : palette[seg[0] % palette.length]);
                        g2.fillRect(x, top, w, barH);
                        g2.setColor(Color.BLACK);
                        g2.drawRect(x, top, w, barH);

                        String name = idle ? "Idle" : pid[seg[0]];
                        Shape oldClip = g2.getClip();
                        g2.clipRect(x, top, w, barH);
                        g2.drawString(name, x + (w - fm.stringWidth(name)) / 2,
                                top + (barH + fm.getAscent() - fm.getDescent()) / 2);
                        g2.setClip(oldClip);

                        String t = String.valueOf(seg[1]);
                        g2.drawString(t, x - fm.stringWidth(t) / 2, top + barH + fm.getHeight());
                    }

                    if (!timeline.isEmpty()) {
                        String t = String.valueOf(end);
                        g2.drawString(t, pad + end * unit - fm.stringWidth(t) / 2,
                                top + barH + fm.getHeight());
                    }
                }
            };
            canvas.setBackground(Color.WHITE);
            canvas.setPreferredSize(new Dimension(end * unit + 2 * pad, top + barH + 25));

            gantt.add(canvas);
            gantt.revalidate();
            gantt.repaint();
        }

        void addRow() {
            stopEditing();
            input.addRow(new Object[input.getColumnCount()]);
        }

        void removeRow() {
            stopEditing();
            if (input.getRowCount() > 1) {
                input.removeRow(input.getRowCount() - 1);
            }
        }

        void calculate() {
            stopEditing();
            output.setRowCount(0);
            gantt.removeAll();
            summary.setText("");

            if (algorithm.equals("SRTF")) {
                calculateSRTF();
            } else if (algorithm.equals("SJF")) {
                calculateSJF();
            } else if (algorithm.equals("PRIORITY")) {
                calculatePRIORITY();
            } else {
                summary.setText(algorithm + " is not connected yet.");
            }

            gantt.revalidate();
            gantt.repaint();
        }

        void calculateSRTF() {
            int n = input.getRowCount();
            String[] pid = new String[n];
            int[] at = new int[n];
            int[] bt = new int[n];

            try {
                for (int i = 0; i < n; i++) {
                    Object name = input.getValueAt(i, 0);
                    pid[i] = (name == null || name.toString().trim().isEmpty())
                            ? "P" + (i + 1) : name.toString().trim();
                    at[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 1)).trim());
                    bt[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 2)).trim());
                    if (at[i] < 0 || bt[i] <= 0) {
                        throw new NumberFormatException();
                    }
                }
            } catch (NumberFormatException e) {
                summary.setText("Enter whole numbers: Arrival >= 0, Burst > 0.");
                return;
            }

            int[][] r = SRTF.schedule(at, bt);
            double totalTat = 0, totalWt = 0, totalRt = 0;

            for (int i = 0; i < n; i++) {
                int ct = r[0][i];
                int tat = ct - at[i];
                int wt = tat - bt[i];
                int rt = r[1][i] - at[i];
                output.addRow(new Object[]{pid[i], at[i], bt[i], ct, tat, wt, rt});
                totalTat += tat;
                totalWt += wt;
                totalRt += rt;
            }
            drawGantt(pid, SRTF.timeline);
            summary.setText(String.format("Average TAT: %.2f%nAverage WT: %.2f%nAverage RT: %.2f",
                    totalTat / n, totalWt / n, totalRt / n));
        }

        void calculateSJF() {
            int n = input.getRowCount();
            String[] pid = new String[n];
            int[] at = new int[n];
            int[] bt = new int[n];

            try {
                for (int i = 0; i < n; i++) {
                    Object name = input.getValueAt(i, 0);
                    pid[i] = (name == null || name.toString().trim().isEmpty())
                            ? "P" + (i + 1) : name.toString().trim();
                    at[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 1)).trim());
                    bt[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 2)).trim());
                    if (at[i] < 0 || bt[i] <= 0) {
                        throw new NumberFormatException();
                    }
                }
            } catch (NumberFormatException e) {
                summary.setText("Enter whole numbers: Arrival >= 0, Burst > 0.");
                return;
            }

            int[][] r = SJF.schedule(at, bt);
            double totalTat = 0, totalWt = 0, totalRt = 0;;

            for (int i = 0; i < n; i++) {
                int ct = r[0][i];
                int tat = ct - at[i];
                int wt = tat - bt[i];
                int rt = r[1][i] - at[i];
                output.addRow(new Object[]{pid[i], at[i], bt[i], ct, tat, wt, rt});
                totalTat += tat;
                totalWt += wt;
                totalRt += rt;
            }
            drawGantt(pid, SJF.timeline);
            summary.setText(String.format("Average TAT: %.2f%nAverage WT: %.2f%nAverage RT: %.2f",
                    totalTat / n, totalWt / n, totalRt / n));
        }

        void reset() {
            stopEditing();
            input.setRowCount(0);
            for (int i = 0; i < 3; i++) {
                addRow();
            }
            output.setRowCount(0);
            gantt.removeAll();
            gantt.revalidate();
            gantt.repaint();
            summary.setText("");
        }

        void calculatePRIORITY() {
            int n = input.getRowCount();
            String[] pid = new String[n];
            int[] at = new int[n];
            int[] bt = new int[n];
            int[] pr = new int[n];

            try {
                for (int i = 0; i < n; i++) {
                    Object name = input.getValueAt(i, 0);
                    pid[i] = (name == null || name.toString().trim().isEmpty())
                            ? "P" + (i + 1) : name.toString().trim();
                    at[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 1)).trim());
                    bt[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 2)).trim());
                    pr[i] = Integer.parseInt(String.valueOf(input.getValueAt(i, 3)).trim());
                    if (at[i] < 0 || bt[i] <= 0 || pr[i] <= 0) {
                        throw new NumberFormatException();
                    }
                }
            } catch (NumberFormatException e) {
                summary.setText("Enter whole numbers: Arrival >= 0, Burst > 0, Priority > 0.");
                return;
            }

            int[][] r = PRIORITY.schedule(at, bt, pr);
            double totalTat = 0, totalWt = 0, totalRt = 0;;

            for (int i = 0; i < n; i++) {
                int ct = r[0][i];
                int tat = ct - at[i];
                int wt = tat - bt[i];
                int rt = r[1][i] - at[i];
                output.addRow(new Object[]{pid[i], at[i], bt[i], ct, tat, wt, rt});
                totalTat += tat;
                totalWt += wt;
                totalRt += rt;
            }
            drawGantt(pid, PRIORITY.timeline);
            summary.setText(String.format("Average TAT: %.2f%nAverage WT: %.2f%nAverage RT: %.2f",
                    totalTat / n, totalWt / n, totalRt / n));

        }
    }

    static class PathGraph extends JPanel {

        static final int W = 800;
        private List<Integer> path = new ArrayList<>();
        private int min, max;

        PathGraph() {
            setBackground(Color.WHITE);
        }

        void setPath(List<Integer> path, int min, int max) {
            this.path = new ArrayList<>(path);
            this.min = min;
            this.max = max;
            setPreferredSize(new Dimension(W, 60 + path.size() * 35));
            revalidate();
            repaint();
        }

        void clear() {
            path = new ArrayList<>();
            setPreferredSize(new Dimension(0, 0));
            revalidate();
            repaint();
        }

        private int xOf(int track, int left, int w) {
            if (max == min) {
                return left + w / 2;
            }
            return left + (int) Math.round((track - min) * (double) w / (max - min));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (path.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            FontMetrics fm = g2.getFontMetrics();

            int left = 40, right = 40, top = 40, stepH = 35;
            int w = W - left - right;

            g2.setColor(Color.GRAY);
            g2.drawLine(left, 22, left + w, 22);
            g2.setColor(Color.BLACK);
            String a = String.valueOf(min), b = String.valueOf(max);
            g2.drawString(a, left - fm.stringWidth(a) / 2, 15);
            g2.drawString(b, left + w - fm.stringWidth(b) / 2, 15);

            g2.setColor(new Color(30, 100, 200));
            for (int i = 0; i < path.size() - 1; i++) {
                g2.drawLine(xOf(path.get(i), left, w), top + i * stepH,
                        xOf(path.get(i + 1), left, w), top + (i + 1) * stepH);
            }

            for (int i = 0; i < path.size(); i++) {
                int x = xOf(path.get(i), left, w);
                int y = top + i * stepH;
                g2.setColor(i == 0 ? new Color(220, 50, 50) : new Color(30, 100, 200));
                g2.fillOval(x - 4, y - 4, 8, 8);
                g2.setColor(Color.BLACK);
                String label = (i == 0 ? "Start " : "") + path.get(i);
                int lx = (x > left + w - 60) ? x - 8 - fm.stringWidth(label) : x + 8;
                g2.drawString(label, lx, y + 4);
            }
        }
    }

    static class ScanPanel extends JPanel {

        final JTextField requests = new JTextField(30);
        final JTextField head = new JTextField(8);
        final JTextField diskSize = new JTextField(8);
        final JComboBox<String> direction = new JComboBox<>(new String[]{"Left", "Right"});
        final PathGraph graph = new PathGraph();
        final JTextArea result = new JTextArea(5, 20);

        final String algorithm;

        ScanPanel(String algorithm) {
            super(new BorderLayout(8, 8));
            this.algorithm = algorithm;
            setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createTitledBorder("Input"));
            addField(form, 0, "Request tracks (comma or space separated):", requests);
            addField(form, 1, "Initial head position:", head);
            if (algorithm.equals("SCAN")) {
                addField(form, 2, "Disk size (number of tracks):", diskSize);
            }
            addField(form, 3, "Direction:", direction);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
            buttons.add(button("Calculate", this::calculate));
            buttons.add(button("Reset / Clear", this::reset));

            JPanel top = new JPanel(new BorderLayout());
            top.add(form, BorderLayout.CENTER);
            top.add(buttons, BorderLayout.SOUTH);

            result.setEditable(false);
            result.setLineWrap(true);
            result.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));

            JScrollPane resultPane = titled(result, "Result");
            resultPane.setPreferredSize(new Dimension(900, 200));

            add(top, BorderLayout.NORTH);
            add(titled(graph, "Head Movement Graph"), BorderLayout.CENTER);
            add(resultPane, BorderLayout.SOUTH);
        }

        void addField(JPanel form, int row, String label, JComponent field) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridy = row;
            c.insets = new Insets(3, 6, 3, 6);
            c.anchor = GridBagConstraints.WEST;
            form.add(new JLabel(label), c);
            c.gridx = 1;
            c.weightx = 1;
            form.add(field, c);
        }

        void calculate() {
            if (algorithm.equals("SCAN")) {
                calculateSCAN();
            } else if (algorithm.equals("LOOK")) {
                calculateLOOK();
            } else {
                result.setText(algorithm + " is not connected yet.");
            }
        }

        void calculateSCAN() {
            String[] parts = requests.getText().trim().split("[,\\s]+");
            int n = parts.length;
            int[] tracks = new int[n];
            int start, size;

            try {
                size = Integer.parseInt(diskSize.getText().trim());
                start = Integer.parseInt(head.getText().trim());
                if (start < 0 || start >= size) {
                    throw new NumberFormatException();
                }
                for (int i = 0; i < n; i++) {
                    tracks[i] = Integer.parseInt(parts[i]);
                    if (tracks[i] < 0 || tracks[i] >= size) {
                        throw new NumberFormatException();
                    }
                }
            } catch (NumberFormatException e) {
                result.setText("Enter whole numbers. Head and requests must be from 0 to disk size - 1.");
                graph.clear();
                return;
            }

            boolean goLeft = direction.getSelectedItem().equals("Left");
            List<Integer> order = SCAN.schedule(tracks, start, size, goLeft);
            showResult(start, order, 0, size - 1);
        }

        void calculateLOOK() {
            String[] parts = requests.getText().trim().split("[,\\s]+");
            List<Integer> tracks = new ArrayList<>();
            LOOK.ScheduleResult r;
            int start;

            try {
                start = Integer.parseInt(head.getText().trim());
                for (String part : parts) {
                    tracks.add(Integer.parseInt(part));
                }
                LOOK.Direction dir = direction.getSelectedItem().equals("Left")
                        ? LOOK.Direction.LEFT : LOOK.Direction.RIGHT;
                r = LOOK.schedule(tracks, start, LOOK.MAX_DISK_SIZE, dir);
            } catch (IllegalArgumentException e) {
                result.setText("Enter whole numbers from 0 to " + (LOOK.MAX_DISK_SIZE - 1) + ".");
                graph.clear();
                return;
            }

            List<Integer> order = r.getSeekSequence();
            int lo = start, hi = start;
            for (int t : order) {
                lo = Math.min(lo, t);
                hi = Math.max(hi, t);
            }
            showResult(start, order, lo, hi);
        }

        void showResult(int start, List<Integer> order, int min, int max) {
            StringBuilder sequence = new StringBuilder(String.valueOf(start));
            StringBuilder steps = new StringBuilder();
            List<Integer> path = new ArrayList<>();
            path.add(start);

            steps.append(String.format("%-6s %-8s %-8s %-16s %s%n",
                    "Step", "From", "To", "Calculation", "Movement"));

            int current = start, total = 0, step = 1;
            for (int track : order) {
                int move = Math.abs(track - current);
                steps.append(String.format("%-6d %-8d %-8d %-16s %d%n",
                        step++, current, track, "|" + track + " - " + current + "|", move));
                total += move;
                current = track;
                sequence.append(" -> ").append(track);
                path.add(track);
            }

            double average = (double) total / order.size();

            result.setText("Order of service (seek sequence): " + sequence
                    + "\n\n" + steps
                    + "\nTotal head movement: " + total
                    + String.format("%nAverage seek distance: %.2f", average));
            result.setCaretPosition(0);

            graph.setPath(path, min, max);
        }

        void reset() {
            requests.setText("");
            head.setText("");
            diskSize.setText("");
            direction.setSelectedIndex(0);
            graph.clear();
            result.setText("");
        }
    }
}

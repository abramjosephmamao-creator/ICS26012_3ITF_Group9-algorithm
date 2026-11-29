
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SJF {

    public static List<int[]> timeline = new ArrayList<>();

    static final int MAX_VALUE = 1_000_000;

    static String center(String s, int w) {
        int left = (w - s.length()) / 2;
        int right = w - s.length() - left;
        return " ".repeat(Math.max(0, left)) + s + " ".repeat(Math.max(0, right));
    }

    static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {
                System.out.println("\nNo more input available. Program ended.");
                System.exit(0);
            }
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("  Error: input cannot be empty. Enter a whole number from "
                        + min + " to " + max + ".");
                continue;
            }
            int value;
            try {
                value = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a valid whole number. "
                        + "Enter a whole number from " + min + " to " + max + ".");
                continue;
            }
            if (value < min || value > max) {
                System.out.println("  Error: " + value + " is out of range. "
                        + "Enter a whole number from " + min + " to " + max + ".");
                continue;
            }
            return value;
        }
    }

    static int[][] schedule(int[] at, int[] bt) {
        timeline.clear();

        int n = at.length;
        int[][] result = new int[2][n];
        boolean[] done = new boolean[n];
        int time = 0, completed = 0;

        while (completed < n) {
            int idx = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && at[i] <= time
                        && (idx == -1 || bt[i] < bt[idx]
                        || (bt[i] == bt[idx] && at[i] < at[idx]))) {
                    idx = i;
                }
            }

            if (idx == -1) {
                int next = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i] && at[i] < next) {
                        next = at[i];
                    }
                }
                timeline.add(new int[]{-1, time, next});
                time = next;
                continue;
            }

            result[1][idx] = time;
            timeline.add(new int[]{idx, time, time + bt[idx]});
            time += bt[idx];
            result[0][idx] = time;
            done[idx] = true;
            completed++;
        }
        return result;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n;
        int[][] A = new int[100][7];
        int total_wt = 0, total_tat = 0, total_rt = 0, busy = 0;
        float avg_wt, avg_tat, avg_rt;

        n = readInt(in, "Enter number of processes (1-100): ", 1, 100);

        for (int i = 0; i < n; i++) {
            System.out.println("--- Process " + (i + 1) + " of " + n + " ---");

            int pid;
            while (true) {
                pid = readInt(in, "PID (1-" + MAX_VALUE + "): ", 1, MAX_VALUE);
                boolean duplicate = false;
                for (int j = 0; j < i; j++) {
                    if (A[j][0] == pid) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    break;
                }
                System.out.println("  Error: PID " + pid + " is already used. Enter a different PID.");
            }
            A[i][0] = pid;
            A[i][1] = readInt(in, "P" + pid + " Arrival Time (0-" + MAX_VALUE + "): ", 0, MAX_VALUE);
            A[i][2] = readInt(in, "P" + pid + " Burst Time (1-" + MAX_VALUE + "): ", 1, MAX_VALUE);
        }

        boolean[] done = new boolean[n];
        int[] order = new int[n];
        int[] start = new int[n];

        int firstArrival = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            firstArrival = Math.min(firstArrival, A[i][1]);
        }

        int time = 0, completed = 0;

        while (completed < n) {
            int index = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && A[i][1] <= time) {
                    if (index == -1
                            || A[i][2] < A[index][2]
                            || (A[i][2] == A[index][2] && A[i][1] < A[index][1])) {
                        index = i;
                    }
                }
            }

            if (index == -1) {
                int next = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i] && A[i][1] < next) {
                        next = A[i][1];
                    }
                }
                time = next;
                continue;
            }

            start[completed] = time;
            A[index][6] = time - A[index][1];
            time += A[index][2];
            A[index][3] = time;
            A[index][4] = A[index][3] - A[index][1];
            A[index][5] = A[index][4] - A[index][2];

            total_tat += A[index][4];
            total_wt += A[index][5];
            total_rt += A[index][6];
            busy += A[index][2];

            done[index] = true;
            order[completed++] = index;
        }

        avg_wt = (float) total_wt / n;
        avg_tat = (float) total_tat / n;
        avg_rt = (float) total_rt / n;

        int totalTime = time - firstArrival;

        System.out.println("\nP\tAT\tBT\tCT\tTAT\tWT\tRT");
        for (int k = 0; k < n; k++) {
            int i = order[k];
            System.out.println("P" + A[i][0] + "\t"
                    + A[i][1] + "\t" + A[i][2] + "\t"
                    + A[i][3] + "\t" + A[i][4] + "\t"
                    + A[i][5] + "\t" + A[i][6]);
        }

        System.out.println("\nGantt Chart:");

        int scale = 1;
        if (totalTime > 80) {
            scale = (int) Math.ceil(totalTime / 80.0);
        }

        StringBuilder bar = new StringBuilder("|");
        StringBuilder times = new StringBuilder();
        int prevEnd = firstArrival;

        for (int k = 0; k < n; k++) {
            int i = order[k];
            if (start[k] > prevEnd) {
                int w = Math.max(4, (start[k] - prevEnd) / scale);
                bar.append(center("idle", w)).append("|");
                times.append(String.format("%-" + (w + 1) + "d", prevEnd));
            }
            int w = Math.max(4, A[i][2] / scale);
            bar.append(center("P" + A[i][0], w)).append("|");
            times.append(String.format("%-" + (w + 1) + "d", start[k]));
            prevEnd = A[i][3];
        }
        times.append(prevEnd);

        String border = "-".repeat(bar.length());
        System.out.println(border);
        System.out.println(bar);
        System.out.println(border);
        System.out.println(times);
        if (scale > 1) {
            System.out.println("(Scale: 1 character = " + scale + " time units; minimum box width is 4)");
        }

        System.out.println();
        System.out.printf("Average Turnaround Time = %.2f%n", avg_tat);
        System.out.printf("Average Waiting Time    = %.2f%n", avg_wt);
        System.out.printf("Average Response Time   = %.2f%n", avg_rt);
        System.out.printf("CPU Utilization         = %.2f%%%n", (busy * 100.0) / totalTime);
        System.out.printf("Throughput              = %.4f processes/unit time%n", (double) n / totalTime);
    }
}

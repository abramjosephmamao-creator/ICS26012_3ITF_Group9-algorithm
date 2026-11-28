import java.util.*;

public class SJF {

    // Centers text inside a box of width w
    static String center(String s, int w) {
        int left = (w - s.length()) / 2;
        int right = w - s.length() - left;
        return " ".repeat(Math.max(0, left)) + s + " ".repeat(Math.max(0, right));
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int n;
        // Matrix columns:
        // 0 = Process Id, 1 = Arrival Time, 2 = Burst Time,
        // 3 = Completion Time, 4 = Turn Around Time, 5 = Waiting Time,
        // 6 = Response Time
        int[][] A = new int[100][7];
        int total_wt = 0, total_tat = 0, total_rt = 0, busy = 0;
        float avg_wt, avg_tat, avg_rt;

        System.out.println("Enter number of process (1-100):");
        n = input.nextInt();
        while (n < 1 || n > 100) {
            System.out.println("Please enter a number from 1 to 100:");
            n = input.nextInt();
        }

        for (int i = 0; i < n; i++) {
            System.out.print("Process " + (i + 1) + " PID: ");
            A[i][0] = input.nextInt();
            System.out.print("P" + A[i][0] + " Arrival Time: ");
            A[i][1] = input.nextInt();
            System.out.print("P" + A[i][0] + " Burst Time: ");
            A[i][2] = input.nextInt();
            while (A[i][2] <= 0) {
                System.out.print("Burst time must be greater than 0. Re-enter: ");
                A[i][2] = input.nextInt();
            }
        }

        boolean[] done = new boolean[n]; // has this process already run?
        int[] order = new int[n];        // execution order (row indexes of A)
        int[] start = new int[n];        // start time of each execution slot

        int firstArrival = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            firstArrival = Math.min(firstArrival, A[i][1]);
        }

        int time = 0, completed = 0;

        // Scheduling: pick the shortest job among processes that have arrived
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
                // No process has arrived yet: CPU is idle, jump to next arrival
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
            A[index][6] = time - A[index][1];          // RT  = start - AT
            time += A[index][2];
            A[index][3] = time;                        // CT
            A[index][4] = A[index][3] - A[index][1];   // TAT = CT - AT
            A[index][5] = A[index][4] - A[index][2];   // WT  = TAT - BT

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

        int totalTime = time - firstArrival; // span from first arrival to last completion

        // ---------- RESULTS TABLE (in execution order) ----------
        System.out.println("\nP\tAT\tBT\tCT\tTAT\tWT\tRT");
        for (int k = 0; k < n; k++) {
            int i = order[k];
            System.out.println("P" + A[i][0] + "\t"
                    + A[i][1] + "\t" + A[i][2] + "\t"
                    + A[i][3] + "\t" + A[i][4] + "\t"
                    + A[i][5] + "\t" + A[i][6]);
        }

        // ---------- GANTT CHART (box width proportional to duration) ----------
        System.out.println("\nGantt Chart:");

        // Scale down if the schedule is long so the chart fits on screen
        int scale = 1;
        if (totalTime > 80) {
            scale = (int) Math.ceil(totalTime / 80.0);
        }

        StringBuilder bar = new StringBuilder("|");
        StringBuilder times = new StringBuilder();
        int prevEnd = firstArrival;

        for (int k = 0; k < n; k++) {
            int i = order[k];
            if (start[k] > prevEnd) { // gap where the CPU was idle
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

        // ---------- AVERAGES AND SYSTEM METRICS ----------
        System.out.println();
        System.out.printf("Average Waiting Time    = %.2f%n", avg_wt);
        System.out.printf("Average Turnaround Time = %.2f%n", avg_tat);
        System.out.printf("Average Response Time   = %.2f%n", avg_rt);
        System.out.printf("CPU Utilization         = %.2f%%%n", (busy * 100.0) / totalTime);
        System.out.printf("Throughput              = %.4f processes/unit time%n", (double) n / totalTime);
    }
}
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

class Process {
    int id, arrivalTime, burstTime, remainingTime, waitingTime, turnaroundTime, completionTime;

    public Process(int id, int arrivalTime, int burstTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }
}

public class SRTF {

    static final int MAX_VALUE = 1_000_000; // upper limit for times and PIDs (prevents overflow)

    // Reads one whole number within [min, max]. Re-prompts with a clear message on
    // empty, non-numeric, decimal, or out-of-range input. Never throws on bad input.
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

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = readInt(sc, "Enter number of process (1-100): ", 1, 100);

        Process[] processes = new Process[n];

        System.out.println("\nEnter Arrival Time and Burst Time:");

        for (int i = 0; i < n; i++) {
            int arrivalTime = readInt(sc, "P" + (i + 1) + " Arrival Time: ", 0, MAX_VALUE);
            int burstTime = readInt(sc, "P" + (i + 1) + " Burst Time: ", 1, MAX_VALUE);

            processes[i] = new Process(i + 1, arrivalTime, burstTime);
        }

        Arrays.sort(processes, Comparator.comparingInt(p -> p.arrivalTime));

        int currentTime = 0, completed = 0;

        // Gantt chart: one label and one end time per continuous block
        List<String> ganttLabels = new ArrayList<>();
        List<Integer> ganttEnds = new ArrayList<>();

        while (completed < n) {
            int idx = -1;

            for (int i = 0; i < n; i++) {
                if (processes[i].arrivalTime <= currentTime &&
                    processes[i].remainingTime > 0 &&
                    (idx == -1 || processes[i].remainingTime < processes[idx].remainingTime)) {
                    idx = i;
                }
            }

            String label = (idx == -1) ? "IDLE" : "P" + processes[idx].id;

            if (idx != -1) {
                processes[idx].remainingTime--;
                currentTime++;

                if (processes[idx].remainingTime == 0) {
                    processes[idx].completionTime = currentTime;
                    processes[idx].turnaroundTime =
                            currentTime - processes[idx].arrivalTime;
                    processes[idx].waitingTime =
                            processes[idx].turnaroundTime - processes[idx].burstTime;
                    completed++;
                }
            } else {
                currentTime++;
            }

            // Extend the last block if the same process is still running
            int last = ganttLabels.size() - 1;
            if (last >= 0 && ganttLabels.get(last).equals(label)) {
                ganttEnds.set(last, currentTime);
            } else {
                ganttLabels.add(label);
                ganttEnds.add(currentTime);
            }
        }

        printGanttChart(ganttLabels, ganttEnds);

        double totalWT = 0, totalTAT = 0;

        System.out.println();

        System.out.printf("%-8s%-10s%-10s%-10s%-10s%-10s%n",
                "P", "AT", "BT", "CT", "WT", "TAT");

        for (Process p : processes) {
            totalWT += p.waitingTime;
            totalTAT += p.turnaroundTime;

            System.out.printf("%-8s%-10d%-10d%-10d%-10d%-10d%n",
                    "P" + p.id,
                    p.arrivalTime,
                    p.burstTime,
                    p.completionTime,
                    p.waitingTime,
                    p.turnaroundTime);
        }

        System.out.println("\nWaiting Time (WT): " + totalWT);
        System.out.println("Turnaround Time (TAT): " + totalTAT);

        System.out.println("\nAverage Waiting Time: " + (totalWT / n));
        System.out.println("Average Turnaround Time: " + (totalTAT / n));
    }

    static void printGanttChart(List<String> labels, List<Integer> ends) {
        StringBuilder border = new StringBuilder("+");
        StringBuilder names = new StringBuilder("|");
        StringBuilder times = new StringBuilder("0");

        for (int i = 0; i < labels.size(); i++) {
            border.append("-------+");
            names.append(String.format("  %-5s|", labels.get(i)));
            // Right-align each end time under its closing border
            times.append(String.format("%8d", ends.get(i)));
        }

        System.out.println("\n\nGantt Chart:");
        System.out.println(border);
        System.out.println(names);
        System.out.println(border);
        System.out.println(times);
    }
}
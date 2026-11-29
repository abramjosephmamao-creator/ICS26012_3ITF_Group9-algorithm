
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Process {

    int pid;
    int arrivalTime;
    int burstTime;
    int priority;
    int remainingTime;
    int completionTime;
    int turnaroundTime;
    int waitingTime;
    int responseTime;
    boolean started = false;

    Process(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
    }
}

public class PRIORITY {

    public static List<int[]> timeline = new ArrayList<>();

    static int[][] schedule(int[] at, int[] bt, int[] pr) {
        timeline.clear();

        int n = at.length;
        int[][] result = new int[2][n];
        int[] remaining = bt.clone();
        int time = 0, completed = 0;
        int last = -2, segStart = 0;

        while (completed < n) {
            int idx = -1;
            for (int i = 0; i < n; i++) {
                if (at[i] <= time && remaining[i] > 0
                        && (idx == -1 || pr[i] < pr[idx]
                        || (pr[i] == pr[idx] && at[i] < at[idx]))) {
                    idx = i;
                }
            }

            if (idx != last) {
                if (last != -2) {
                    timeline.add(new int[]{last, segStart, time});
                }
                segStart = time;
                last = idx;
            }

            if (idx != -1) {
                if (remaining[idx] == bt[idx]) {
                    result[1][idx] = time;
                }
                remaining[idx]--;
                if (remaining[idx] == 0) {
                    result[0][idx] = time + 1;
                    completed++;
                }
            }
            time++;
        }
        timeline.add(new int[]{last, segStart, time});
        return result;
    }

    static class GanttEntry {

        String process;
        int start;
        int end;

        GanttEntry(String process, int start, int end) {
            this.process = process;
            this.start = start;
            this.end = end;
        }
    }

    static Scanner scanner = new Scanner(System.in);

    static int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message);

            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();

                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                scanner.next();
            }

            System.out.println("Invalid input. Please enter a number from "
                    + min + " to " + max + ".");
        }
    }

    static Process selectProcess(ArrayList<Process> processes, int currentTime) {
        Process selected = null;

        for (Process p : processes) {
            if (p.arrivalTime <= currentTime && p.remainingTime > 0) {
                if (selected == null
                        || p.priority < selected.priority
                        || (p.priority == selected.priority
                        && p.arrivalTime < selected.arrivalTime)
                        || (p.priority == selected.priority
                        && p.arrivalTime == selected.arrivalTime
                        && p.pid < selected.pid)) {
                    selected = p;
                }
            }
        }

        return selected;
    }

    static void addGanttEntry(ArrayList<GanttEntry> gantt,
            String process, int time) {
        if (!gantt.isEmpty()) {
            GanttEntry last = gantt.get(gantt.size() - 1);

            if (last.process.equals(process) && last.end == time) {
                last.end++;
                return;
            }
        }

        gantt.add(new GanttEntry(process, time, time + 1));
    }

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println(" PRIORITY PREEMPTIVE CPU SCHEDULING");
        System.out.println("======================================");

        int n = readInt("Enter number of processes (1-100): ", 1, 100);

        ArrayList<Process> processes = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            System.out.println("\nProcess P" + i);

            int arrival = readInt("Arrival Time: ", 0, 1000000);
            int burst = readInt("Burst Time: ", 1, 1000000);
            int priority = readInt(
                    "Priority (lower number = higher priority): ",
                    1, 1000000);

            processes.add(new Process(i, arrival, burst, priority));
        }

        ArrayList<GanttEntry> gantt = new ArrayList<>();

        int currentTime = 0;
        int completed = 0;
        int totalBurstTime = 0;

        for (Process p : processes) {
            totalBurstTime += p.burstTime;
        }

        while (completed < n) {
            Process current = selectProcess(processes, currentTime);

            if (current == null) {
                addGanttEntry(gantt, "IDLE", currentTime);
                currentTime++;
                continue;
            }

            if (!current.started) {
                current.responseTime = currentTime - current.arrivalTime;
                current.started = true;
            }

            addGanttEntry(gantt, "P" + current.pid, currentTime);

            current.remainingTime--;
            currentTime++;

            if (current.remainingTime == 0) {
                current.completionTime = currentTime;
                current.turnaroundTime
                        = current.completionTime - current.arrivalTime;
                current.waitingTime
                        = current.turnaroundTime - current.burstTime;

                completed++;
            }
        }

        System.out.println("\n========== GANTT CHART ==========");

        for (GanttEntry entry : gantt) {
            System.out.print("| " + entry.process + " ");
        }

        System.out.println("|");

        System.out.print(gantt.get(0).start);

        for (GanttEntry entry : gantt) {
            System.out.printf("%" + (entry.process.length() + 3) + "d",
                    entry.end);
        }

        System.out.println("\n");

        System.out.println("========== PROCESS TABLE ==========");

        System.out.printf("%-8s %-8s %-8s %-8s %-8s %-8s %-8s %-8s%n",
                "PID", "AT", "BT", "PR", "CT", "TAT", "WT", "RT");

        double totalTAT = 0;
        double totalWT = 0;
        double totalRT = 0;

        for (Process p : processes) {
            System.out.printf("%-8s %-8d %-8d %-8d %-8d %-8d %-8d %-8d%n",
                    "P" + p.pid,
                    p.arrivalTime,
                    p.burstTime,
                    p.priority,
                    p.completionTime,
                    p.turnaroundTime,
                    p.waitingTime,
                    p.responseTime);

            totalTAT += p.turnaroundTime;
            totalWT += p.waitingTime;
            totalRT += p.responseTime;
        }

        System.out.println("\n========== PERFORMANCE RESULTS ==========");

        System.out.printf("Average Turnaround Time: %.2f%n", totalTAT / n);
        System.out.printf("Average Waiting Time: %.2f%n", totalWT / n);
        System.out.printf("Average Response Time: %.2f%n", totalRT / n);

        double cpuUtilization
                = ((double) totalBurstTime / currentTime) * 100;

        double throughput = (double) n / currentTime;

        System.out.printf("CPU Utilization: %.2f%%%n", cpuUtilization);
        System.out.printf("Throughput: %.4f processes per time unit%n",
                throughput);

        System.out.println("\nScheduling completed successfully!");
    }
}

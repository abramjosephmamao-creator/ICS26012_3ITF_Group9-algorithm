
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class LOOK {

    public static final int DEFAULT_DISK_SIZE = 200;
    public static final int MAX_DISK_SIZE = 1_000_000;
    public static final int MAX_REQUESTS = 1_000;

    public static final int SAMPLE_DISK_SIZE = 200;
    public static final int SAMPLE_INITIAL_HEAD = 50;
    public static final Direction SAMPLE_DIRECTION = Direction.RIGHT;
    public static final int[] SAMPLE_REQUESTS = {176, 79, 34, 60, 92, 11, 41, 114};

    public enum Direction {
        LEFT,
        RIGHT
    }

    public static final class SeekStep {

        private final int stepNumber;
        private final int fromCylinder;
        private final int toCylinder;
        private final int movement;

        public SeekStep(int stepNumber, int fromCylinder, int toCylinder) {
            this.stepNumber = stepNumber;
            this.fromCylinder = fromCylinder;
            this.toCylinder = toCylinder;
            this.movement = Math.abs(toCylinder - fromCylinder);
        }

        public int getStepNumber() {
            return stepNumber;
        }

        public int getFromCylinder() {
            return fromCylinder;
        }

        public int getToCylinder() {
            return toCylinder;
        }

        public int getMovement() {
            return movement;
        }
    }

    public static final class ScheduleResult {

        private final int diskSize;
        private final int initialHead;
        private final Direction initialDirection;
        private final List<Integer> seekSequence;
        private final List<Integer> headPath;
        private final List<SeekStep> steps;
        private final long totalHeadMovement;
        private final double averageSeekDistance;

        public ScheduleResult(
                int diskSize,
                int initialHead,
                Direction initialDirection,
                List<Integer> seekSequence,
                List<Integer> headPath,
                List<SeekStep> steps,
                long totalHeadMovement) {
            this.diskSize = diskSize;
            this.initialHead = initialHead;
            this.initialDirection = initialDirection;
            this.seekSequence = Collections.unmodifiableList(seekSequence);
            this.headPath = Collections.unmodifiableList(headPath);
            this.steps = Collections.unmodifiableList(steps);
            this.totalHeadMovement = totalHeadMovement;
            this.averageSeekDistance = seekSequence.isEmpty()
                    ? 0.0
                    : (double) totalHeadMovement / seekSequence.size();
        }

        public int getDiskSize() {
            return diskSize;
        }

        public int getInitialHead() {
            return initialHead;
        }

        public Direction getInitialDirection() {
            return initialDirection;
        }

        public List<Integer> getSeekSequence() {
            return seekSequence;
        }

        public List<Integer> getHeadPath() {
            return headPath;
        }

        public List<SeekStep> getSteps() {
            return steps;
        }

        public long getTotalHeadMovement() {
            return totalHeadMovement;
        }

        public double getAverageSeekDistance() {
            return averageSeekDistance;
        }
    }

    public static ScheduleResult schedule(
            List<Integer> requests,
            int initialHead,
            int diskSize,
            Direction initialDirection) {

        validateInputs(requests, initialHead, diskSize, initialDirection);

        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();

        for (int cylinder : requests) {
            if (initialDirection == Direction.RIGHT) {
                if (cylinder >= initialHead) {
                    right.add(cylinder);
                } else {
                    left.add(cylinder);
                }
            } else {
                if (cylinder <= initialHead) {
                    left.add(cylinder);
                } else {
                    right.add(cylinder);
                }
            }
        }

        Collections.sort(right);
        left.sort(Collections.reverseOrder());

        List<Integer> seekSequence = new ArrayList<>(requests.size());
        if (initialDirection == Direction.RIGHT) {
            seekSequence.addAll(right);
            seekSequence.addAll(left);
        } else {
            seekSequence.addAll(left);
            seekSequence.addAll(right);
        }

        List<Integer> headPath = new ArrayList<>(seekSequence.size() + 1);
        List<SeekStep> steps = new ArrayList<>(seekSequence.size());

        int currentHead = initialHead;
        headPath.add(currentHead);

        long totalMovement = 0;
        int stepNumber = 1;
        for (int target : seekSequence) {
            SeekStep step = new SeekStep(stepNumber++, currentHead, target);
            steps.add(step);
            totalMovement += step.getMovement();
            currentHead = target;
            headPath.add(currentHead);
        }

        return new ScheduleResult(
                diskSize,
                initialHead,
                initialDirection,
                seekSequence,
                headPath,
                steps,
                totalMovement
        );
    }

    private static void validateInputs(
            List<Integer> requests,
            int initialHead,
            int diskSize,
            Direction initialDirection) {

        if (diskSize < 1 || diskSize > MAX_DISK_SIZE) {
            throw new IllegalArgumentException(
                    "Disk size must be between 1 and " + MAX_DISK_SIZE + ".");
        }
        if (initialHead < 0 || initialHead >= diskSize) {
            throw new IllegalArgumentException(
                    "Initial head position must be between 0 and " + (diskSize - 1) + ".");
        }
        if (initialDirection == null) {
            throw new IllegalArgumentException("Initial direction must be LEFT or RIGHT.");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Request queue must contain at least 1 cylinder.");
        }
        for (int i = 0; i < requests.size(); i++) {
            Integer cylinder = requests.get(i);
            if (cylinder == null || cylinder < 0 || cylinder >= diskSize) {
                throw new IllegalArgumentException(
                        "Request #" + (i + 1) + " (" + cylinder + ") is out of range [0, "
                        + (diskSize - 1) + "].");
            }
        }
    }

    public static List<Integer> getSampleRequests() {
        List<Integer> sample = new ArrayList<>(SAMPLE_REQUESTS.length);
        for (int req : SAMPLE_REQUESTS) {
            sample.add(req);
        }
        return sample;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== LOOK Disk Scheduling Simulator ===");
            System.out.println("1. Enter Custom Input");
            System.out.println("2. Load Sample Data");
            System.out.println("3. Exit");

            int choice = readInt(in, "Select option (1-3): ", 1, 3);
            if (choice == 3) {
                System.out.println("Exiting LOOK simulator.");
                break;
            }

            ScheduleResult result;
            if (choice == 2) {
                List<Integer> sampleQueue = getSampleRequests();
                System.out.println("\nLoaded Sample Data:");
                System.out.println("  Disk Size         : " + SAMPLE_DISK_SIZE
                        + " (cylinders 0-" + (SAMPLE_DISK_SIZE - 1) + ")");
                System.out.println("  Initial Head      : " + SAMPLE_INITIAL_HEAD);
                System.out.println("  Initial Direction : " + SAMPLE_DIRECTION);
                System.out.println("  Request Queue     : " + sampleQueue);

                result = schedule(sampleQueue, SAMPLE_INITIAL_HEAD, SAMPLE_DISK_SIZE, SAMPLE_DIRECTION);
            } else {
                int diskSize = readIntWithDefault(
                        in,
                        "Enter disk size N (press Enter for default " + DEFAULT_DISK_SIZE + "): ",
                        1,
                        MAX_DISK_SIZE,
                        DEFAULT_DISK_SIZE);

                int maxCylinder = diskSize - 1;
                int initialHead = readInt(
                        in,
                        "Enter initial head position (0-" + maxCylinder + "): ",
                        0,
                        maxCylinder);

                Direction direction = readDirection(
                        in,
                        "Enter initial direction (L = Left/Decreasing, R = Right/Increasing): ");

                int count = readInt(
                        in,
                        "Enter number of requests (1-" + MAX_REQUESTS + ", supports 20+): ",
                        1,
                        MAX_REQUESTS);

                List<Integer> requests = readRequests(in, count, maxCylinder);
                result = schedule(requests, initialHead, diskSize, direction);
            }

            printResults(result);
        }
    }

    private static int readInt(Scanner in, String prompt, int min, int max) {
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
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("  Error: " + value + " is out of range. Enter a value from "
                            + min + " to " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a valid whole number.");
            }
        }
    }

    private static int readIntWithDefault(
            Scanner in, String prompt, int min, int max, int defaultValue) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {
                System.out.println("\nNo more input available. Program ended.");
                System.exit(0);
            }
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("  Error: " + value + " is out of range. Enter a value from "
                            + min + " to " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  Error: \"" + line + "\" is not a valid whole number.");
            }
        }
    }

    private static Direction readDirection(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {
                System.out.println("\nNo more input available. Program ended.");
                System.exit(0);
            }
            String input = in.nextLine().trim().toUpperCase();
            if (input.equals("L") || input.equals("LEFT") || input.equals("DOWN")) {
                return Direction.LEFT;
            }
            if (input.equals("R") || input.equals("RIGHT") || input.equals("UP")) {
                return Direction.RIGHT;
            }
            System.out.println("  Error: invalid direction. Enter L (Left) or R (Right).");
        }
    }

    private static List<Integer> readRequests(Scanner in, int count, int maxCylinder) {
        List<Integer> requests = new ArrayList<>(count);
        System.out.println("Enter cylinder numbers (0-" + maxCylinder
                + "), separated by spaces/commas or one per line:");

        while (requests.size() < count) {
            System.out.print("  Request " + (requests.size() + 1) + " of " + count + ": ");
            if (!in.hasNextLine()) {
                System.out.println("\nNo more input available. Program ended.");
                System.exit(0);
            }
            String line = in.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("  Error: input cannot be empty.");
                continue;
            }

            String[] tokens = line.split("[\\s,]+");
            List<Integer> batch = new ArrayList<>();
            boolean validBatch = true;

            for (String token : tokens) {
                if (token.isEmpty()) {
                    continue;
                }
                try {
                    int val = Integer.parseInt(token);
                    if (val < 0 || val > maxCylinder) {
                        System.out.println("  Error: cylinder " + val
                                + " is out of range [0, " + maxCylinder + "]. Re-enter line.");
                        validBatch = false;
                        break;
                    }
                    batch.add(val);
                } catch (NumberFormatException e) {
                    System.out.println("  Error: \"" + token
                            + "\" is not a valid whole number. Re-enter line.");
                    validBatch = false;
                    break;
                }
            }

            if (!validBatch) {
                continue;
            }

            if (requests.size() + batch.size() > count) {
                System.out.println("  Error: too many values entered (expected at most "
                        + (count - requests.size()) + " more). Re-enter line.");
                continue;
            }
            requests.addAll(batch);
        }
        return requests;
    }

    private static void printResults(ScheduleResult result) {
        System.out.println("\n================ LOOK SCHEDULING RESULTS ================");
        System.out.println("Disk Range         : 0 to " + (result.getDiskSize() - 1));
        System.out.println("Initial Head       : " + result.getInitialHead());
        System.out.println("Initial Direction  : " + result.getInitialDirection());

        StringBuilder seqBuilder = new StringBuilder();
        seqBuilder.append(result.getInitialHead());
        for (int cyl : result.getSeekSequence()) {
            seqBuilder.append(" -> ").append(cyl);
        }
        System.out.println("Order of Service   : " + result.getSeekSequence());
        System.out.println("Full Head Path     : " + seqBuilder);

        System.out.println("\nStep-by-Step Head Movement:");
        System.out.printf("%-6s %-10s %-10s %-18s %-10s%n",
                "Step", "From", "To", "Calculation", "Movement");
        System.out.println("-".repeat(58));
        for (SeekStep step : result.getSteps()) {
            String calc = "|" + step.getToCylinder() + " - " + step.getFromCylinder() + "|";
            System.out.printf("%-6d %-10d %-10d %-18s %-10d%n",
                    step.getStepNumber(),
                    step.getFromCylinder(),
                    step.getToCylinder(),
                    calc,
                    step.getMovement());
        }
        System.out.println("-".repeat(58));
        System.out.println("Total Head Movement   : " + result.getTotalHeadMovement() + " cylinders");
        System.out.printf("Average Seek Distance : %.2f cylinders%n", result.getAverageSeekDistance());

        printHeadPathGraph(result);
    }

    private static void printHeadPathGraph(ScheduleResult result) {
        int maxCylinder = result.getDiskSize() - 1;
        int plotWidth = 50;

        System.out.println("\nHead Path Graph (scaled 0 to " + maxCylinder + "):");
        String leftLabel = "0";
        String rightLabel = String.valueOf(maxCylinder);
        int gap = Math.max(1, plotWidth - leftLabel.length() - rightLabel.length() + 1);
        System.out.println("            " + leftLabel + " ".repeat(gap) + rightLabel);
        System.out.println("            +" + "-".repeat(plotWidth - 1) + "+");

        List<Integer> path = result.getHeadPath();
        for (int i = 0; i < path.size(); i++) {
            int cyl = path.get(i);
            int pos = (maxCylinder == 0)
                    ? 0
                    : (int) Math.round((cyl / (double) maxCylinder) * plotWidth);

            char[] row = new char[plotWidth + 1];
            for (int c = 0; c <= plotWidth; c++) {
                row[c] = ' ';
            }
            row[pos] = (i == 0) ? 'S' : '*';

            String label = (i == 0) ? "Start" : ("Step " + i);
            System.out.printf("%-10s |%s| (%d)%n", label, new String(row), cyl);
        }
        System.out.println("            (S = Initial Head, * = Serviced Request)");
    }
}

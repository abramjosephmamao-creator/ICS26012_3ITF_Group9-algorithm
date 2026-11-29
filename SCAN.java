
import java.util.*;

public class SCAN {

    static java.util.List<Integer> schedule(int[] requests, int head, int diskSize, boolean goLeft) {
        int[] sorted = requests.clone();
        Arrays.sort(sorted);
        java.util.List<Integer> left = new ArrayList<>();
        java.util.List<Integer> right = new ArrayList<>();

        for (int track : sorted) {
            if (track < head) {
                left.add(track);
            } else {
                right.add(track);
            }
        }
        Collections.reverse(left);

        while (!right.isEmpty() && right.get(0) == head) {
            left.add(0, right.remove(0));
        }

        if (goLeft) {
            left.add(0);
        } else {
            right.add(diskSize - 1);
        }

        java.util.List<Integer> order = new ArrayList<>(goLeft ? left : right);
        order.addAll(goLeft ? right : left);
        return order;
    }
    static int disk_size;

    static void SCAN(int arr[], int head, String direction) {

        int size = arr.length;
        int seek_count = 0;
        int distance, cur_track;

        Vector<Integer> left = new Vector<Integer>();
        Vector<Integer> right = new Vector<Integer>();
        Vector<Integer> seek_sequence = new Vector<Integer>();

        if (direction.equals("left")) {
            left.add(0);
        } else if (direction.equals("right")) {
            right.add(disk_size - 1);
        }

        for (int i = 0; i < size; i++) {

            if (arr[i] < head) {
                left.add(arr[i]);
            } else if (arr[i] > head) {
                right.add(arr[i]);
            } else {
                seek_sequence.add(arr[i]);
            }
        }

        Collections.sort(left);
        Collections.sort(right);

        int run = 2;

        while (run-- > 0) {

            if (direction.equals("left")) {

                for (int i = left.size() - 1; i >= 0; i--) {

                    cur_track = left.get(i);

                    seek_sequence.add(cur_track);

                    distance = Math.abs(cur_track - head);
                    seek_count += distance;

                    head = cur_track;
                }

                direction = "right";
            } else if (direction.equals("right")) {

                for (int i = 0; i < right.size(); i++) {

                    cur_track = right.get(i);

                    seek_sequence.add(cur_track);

                    distance = Math.abs(cur_track - head);
                    seek_count += distance;

                    head = cur_track;
                }

                direction = "left";
            }
        }

        System.out.println("\nTotal number of seek operations = "
                + seek_count);

        System.out.println("Seek Sequence is:");

        for (int i = 0; i < seek_sequence.size(); i++) {
            System.out.println(seek_sequence.get(i));
        }

    }

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter disk size: ");
        disk_size = input.nextInt();

        System.out.print("Enter number of disk requests: ");
        int size = input.nextInt();

        int arr[] = new int[size];

        System.out.println("Enter disk requests:");

        for (int i = 0; i < size; i++) {
            arr[i] = input.nextInt();
        }

        System.out.print("Enter initial head position: ");
        int head = input.nextInt();

        System.out.print("Enter direction (left/right): ");
        String direction = input.next().toLowerCase();

        if (disk_size <= 0 || size <= 0) {
            System.out.println("Invalid disk size or request count.");
            return;
        }

        if (head < 0 || head >= disk_size) {
            System.out.println("Invalid head position.");
            return;
        }

        for (int i = 0; i < size; i++) {
            if (arr[i] < 0 || arr[i] >= disk_size) {
                System.out.println("Invalid disk request: " + arr[i]);
                return;
            }
        }

        if (!direction.equals("left") && !direction.equals("right")) {
            System.out.println("Invalid direction.");
            return;
        }

        SCAN(arr, head, direction);

        input.close();
    }
}

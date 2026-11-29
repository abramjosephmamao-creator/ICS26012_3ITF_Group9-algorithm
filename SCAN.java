
import java.util.*;

class SCAN {

    static int disk_size;

    static void SCAN(int arr[], int head, String direction) {

        int size = arr.length;
        int seek_count = 0;
        int distance, cur_track;

        Vector<Integer> left = new Vector<Integer>();
        Vector<Integer> right = new Vector<Integer>();
        Vector<Integer> seek_sequence = new Vector<Integer>();

        // Add disk boundary before reversing direction
        if (direction.equals("left"))
            left.add(0);
        else if (direction.equals("right"))
            right.add(disk_size - 1);

        // Divide requests based on head position
        for (int i = 0; i < size; i++) {

            if (arr[i] < head)
                left.add(arr[i]);

            else if (arr[i] > head)
                right.add(arr[i]);

            else
                seek_sequence.add(arr[i]);
        }

        // Sort left and right requests
        Collections.sort(left);
        Collections.sort(right);

        // Run two times to scan both directions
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
            }

            else if (direction.equals("right")) {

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

        // Display results
        System.out.println("\nTotal number of seek operations = "
                            + seek_count);

        System.out.println("Seek Sequence is:");

        for (int i = 0; i < seek_sequence.size(); i++) {
            System.out.println(seek_sequence.get(i));
        }
    }

    // Driver code
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        // Input disk size
        System.out.print("Enter disk size: ");
        disk_size = input.nextInt();

        // Input number of requests
        System.out.print("Enter number of disk requests: ");
        int size = input.nextInt();

        int arr[] = new int[size];

        // Input disk requests
        System.out.println("Enter disk requests:");

        for (int i = 0; i < size; i++) {
            arr[i] = input.nextInt();
        }

        // Input initial head position
        System.out.print("Enter initial head position: ");
        int head = input.nextInt();

        // Input initial direction
        System.out.print("Enter direction (left/right): ");
        String direction = input.next().toLowerCase();

        // Validate input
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

        // Call SCAN algorithm
        SCAN(arr, head, direction);

        input.close();
    }
}

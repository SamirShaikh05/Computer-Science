import java.util.Arrays;
import java.util.List;

public class FCFS {
    public static void schedule(List<Process> processes) {
        int currentTime = 0;

        // Sort by Arrival Time (if tie, keep original PID order)
        processes.sort((p1, p2) -> Integer.compare(p1.at, p2.at));

        for (Process p : processes) {
            // If CPU is idle until this process arrives, jump forward
            if (currentTime < p.at) {
                currentTime = p.at;
            }

            // Execute the process completely, then record Completion Time
            currentTime += p.bt;
            p.ct = currentTime;
        }
    }

    public static void main(String[] args) {
        // Test Case: P1 has a huge burst time (10), causing Convoy Effect for P2 & P3
        List<Process> processes = Arrays.asList(
            new Process(1, 0, 10),
            new Process(2, 1, 2),
            new Process(3, 2, 1)
        );

        schedule(processes);
        Process.printMetrics(processes);
    }
}

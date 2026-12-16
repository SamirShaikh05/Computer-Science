import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public class ROUNDROBIN {
    public static void schedule(List<Process> processes, int quantum) {
        processes.sort((p1, p2) -> Integer.compare(p1.at, p2.at));

        Deque<Process> readyQueue = new ArrayDeque<>();
        int n = processes.size();
        int currentTime = 0;
        int completedCount = 0;
        int idx = 0; // Tracks next process to arrive
        int contextSwitches = 0;
        Process lastProcess = null;

        // Add processes arriving at t = 0
        while (idx < n && processes.get(idx).at <= currentTime) {
            readyQueue.addLast(processes.get(idx++));
        }

        while (completedCount < n) {
            // If readyQueue is empty, CPU is idle -> jump to next arrival
            if (readyQueue.isEmpty()) {
                currentTime = processes.get(idx).at;
                while (idx < n && processes.get(idx).at <= currentTime) {
                    readyQueue.addLast(processes.get(idx++));
                }
                continue;
            }

            Process p = readyQueue.removeFirst();

            // Count context switch only when CPU switches to a DIFFERENT process
            if (lastProcess != null && lastProcess != p) {
                contextSwitches++;
            }
            lastProcess = p;

            // Record first time this process touches the CPU (for Response Time)
            if (p.startTime == -1) {
                p.startTime = currentTime;
            }

            // Execute for at most 'quantum' using remaining time (rt), NOT bt
            int timeSlice = Math.min(p.rt, quantum);
            p.rt -= timeSlice;
            currentTime += timeSlice;

            // 1. First, enqueue any NEW processes that arrived during this slice
            while (idx < n && processes.get(idx).at <= currentTime) {
                readyQueue.addLast(processes.get(idx++));
            }

            // 2. Then, if current process isn't finished, put it at the back
            if (p.rt > 0) {
                readyQueue.addLast(p);
            } else {
                p.ct = currentTime;
                completedCount++;
            }
        }

        Process.printMetrics(processes, contextSwitches);
    }

    public static void main(String[] args) {
        List<Process> processes = Arrays.asList(
            new Process(1, 0, 10),
            new Process(2, 1, 2),
            new Process(3, 2, 1)
        );

        schedule(processes, 4);
    }
}

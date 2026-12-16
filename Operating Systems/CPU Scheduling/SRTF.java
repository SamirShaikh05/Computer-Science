import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

public class SRTF {
    public static void schedule(List<Process> processes) {
        processes.sort((p1, p2) -> Integer.compare(p1.at, p2.at));

        PriorityQueue<Process> pq = new PriorityQueue<>((p1, p2) -> {
            if (p1.rt != p2.rt)
                return Integer.compare(p1.rt, p2.rt);
            if (p1.at != p2.at)
                return Integer.compare(p1.at, p2.at);
            return Integer.compare(p1.pid, p2.pid);
        });

        int currentTime = 0;
        int n = processes.size();
        int completedCount = 0;
        int contextSwitches = 0;
        Process lastProcess = null;
        int idx = 0;

        while (completedCount < n) {
            // 1. Add all processes that have arrived up to currentTime
            while (idx < n && processes.get(idx).at <= currentTime) {
                pq.add(processes.get(idx++));
            }

            // 2. If CPU is idle, jump straight to the next arrival time
            if (pq.isEmpty()) {
                currentTime = processes.get(idx).at;
                continue;
            }

            // 3. Pick process with shortest remaining time
            Process p = pq.poll();
            if (lastProcess != null && lastProcess != p) {
                contextSwitches++;
            }
            lastProcess = p;

            if (p.startTime == -1) {
                p.startTime = currentTime;
            }

            // 4. Run for 1 tick
            p.rt -= 1;
            currentTime++;

            // 5. Complete or put back in PQ to compete on next tick
            if (p.rt == 0) {
                completedCount++;
                p.ct = currentTime;
            } else {
                pq.add(p);
            }
        }

        Process.printMetrics(processes, contextSwitches);
    }

    public static void main(String[] args) {
        List<Process> processes = Arrays.asList(
                new Process(1, 0, 10),
                new Process(2, 1, 2),
                new Process(3, 2, 1));
        schedule(processes);
    }
}


// Prioriy Based preemption

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class PriorityPreemptive {
    public static void schedule(List<Process> processes, int ageingInterval) {
        processes.sort((p1, p2) -> Integer.compare(p1.at, p2.at));

        // Max-heap on priority (higher number = higher priority), tie-break by AT then PID
        PriorityQueue<Process> pq = new PriorityQueue<>((p1, p2) -> {
            if (p1.prior != p2.prior)
                return Integer.compare(p2.prior, p1.prior);
            if (p1.at != p2.at)
                return Integer.compare(p1.at, p2.at);
            return Integer.compare(p1.pid, p2.pid);
        });

        // Tracks consecutive ticks each waiting process has sat in pq without running
        Map<Integer, Integer> waitStreak = new HashMap<>();

        int currentTime = 0;
        int n = processes.size();
        int completedCount = 0;
        int contextSwitches = 0;
        Process lastProcess = null;
        int idx = 0;

        while (completedCount < n) {
            // 1. Add newly arrived processes
            while (idx < n && processes.get(idx).at <= currentTime) {
                Process arriving = processes.get(idx++);
                pq.add(arriving);
                waitStreak.put(arriving.pid, 0);
            }

            // 2. If CPU is idle, jump to next arrival
            if (pq.isEmpty()) {
                currentTime = processes.get(idx).at;
                continue;
            }

            // 3. Pick highest-priority process
            Process p = pq.poll();
            waitStreak.put(p.pid, 0); // Reset wait streak since it is running now

            if (lastProcess != null && lastProcess != p) {
                contextSwitches++;
            }
            lastProcess = p;

            if (p.startTime == -1) {
                p.startTime = currentTime;
            }

            // 4. Execute for 1 tick
            p.rt--;
            currentTime++;

            // 5. Apply Ageing to all processes currently waiting in pq
            if (!pq.isEmpty() && ageingInterval > 0) {
                List<Process> waiting = new ArrayList<>(pq);
                pq.clear(); // Clear & re-add so PriorityQueue re-sorts updated priorities

                for (Process w : waiting) {
                    int waited = waitStreak.get(w.pid) + 1;
                    if (waited >= ageingInterval) {
                        w.prior++; // Boost priority by 1
                        waited = 0;
                        System.out.printf("[t=%d] Ageing: P%d priority boosted to %d\n",
                                currentTime, w.pid, w.prior);
                    }
                    waitStreak.put(w.pid, waited);
                }
                pq.addAll(waiting);
            }

            // 6. Complete or return current process to pq
            if (p.rt == 0) {
                completedCount++;
                p.ct = currentTime;
            } else {
                pq.add(p);
            }
        }

        System.out.println();
        Process.printMetrics(processes, contextSwitches);
    }

    public static void main(String[] args) {
        // P1 arrives early with low priority (1), while higher-priority jobs (4) keep arriving
        List<Process> processes = Arrays.asList(
                new Process(1, 0, 3, 1),
                new Process(2, 1, 4, 4),
                new Process(3, 2, 4, 4),
                new Process(4, 5, 3, 4));

        // Boost waiting process priority by +1 every 3 ticks
        schedule(processes, 3);
    }
}

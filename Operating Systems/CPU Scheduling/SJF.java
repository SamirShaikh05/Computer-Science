import java.util.List;
import java.util.Arrays;

public class SJF {
    public SJF() {
        // Default constructor
    }
    
    public static void schedule(List<Process> processes) {
        int currentTime = 0;
        int minbt = Integer.MAX_VALUE;
        int selectedProcessIndex = -1;
        int completedProcesses = 0;
        boolean[] isCompleted = new boolean[processes.size()];

        while(completedProcesses < processes.size()) {
            // Find the process with the shortest burst time that has arrived and is not completed
            for (int i = 0; i < processes.size(); i++) {
                Process proc = processes.get(i);
                if (!isCompleted[i] && proc.at <= currentTime && proc.bt < minbt) {
                    minbt = proc.bt;
                    selectedProcessIndex = i;
                }
            }

            if (selectedProcessIndex != -1) {
                Process selectedProcess = processes.get(selectedProcessIndex);
                currentTime += selectedProcess.bt;
                selectedProcess.ct = currentTime;
                isCompleted[selectedProcessIndex] = true;

                // Reset for next iteration
                minbt = Integer.MAX_VALUE;
                selectedProcessIndex = -1;
                completedProcesses++;
            }
            else {
                // If no process is ready to execute, increment currentTime
                currentTime++;
            }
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
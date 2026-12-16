import java.util.List;

public class Process {
    int pid, at, bt, rt, prior, ct, tat, wt;
    int startTime = -1; // -1 means it hasn't touched the CPU yet
    int responseTime;

    public Process(int pid, int at, int bt) {
        this(pid, at, bt, 0);
    }

    public Process(int pid, int at, int bt, int prior) {
        this.pid = pid;
        this.at = at;
        this.bt = bt;
        this.rt = bt;
        this.prior = prior;
    }

    // Overloaded method so your existing FCFS code still compiles
    public static void printMetrics(List<Process> processes) {
        printMetrics(processes, 0);
    }

    public static void printMetrics(List<Process> processes, int contextSwitches) {
        double totalTat = 0, totalWt = 0, totalRt = 0;
        int totalBurst = 0;
        int firstArrival = Integer.MAX_VALUE;
        int lastCompletion = 0;

        System.out.println("PID\tAT\tBT\tCT\tTAT\tWT\tRT");
        for (Process p : processes) {
            p.tat = p.ct - p.at;
            p.wt = p.tat - p.bt;
            p.responseTime = (p.startTime == -1) ? p.wt : (p.startTime - p.at);

            totalTat += p.tat;
            totalWt += p.wt;
            totalRt += p.responseTime;
            totalBurst += p.bt;

            firstArrival = Math.min(firstArrival, p.at);
            lastCompletion = Math.max(lastCompletion, p.ct);

            System.out.printf("P%d\t%d\t%d\t%d\t%d\t%d\t%d\n",
                    p.pid, p.at, p.bt, p.ct, p.tat, p.wt, p.responseTime);
        }

        int n = processes.size();
        int totalTime = lastCompletion - firstArrival;
        double cpuUtilization = ((double) totalBurst / totalTime) * 100.0;
        double throughput = (double) n / totalTime;

        System.out.println("--------------------------------------------------");
        System.out.printf("Average TAT:     %.2f\n", totalTat / n);
        System.out.printf("Average WT:      %.2f\n", totalWt / n);
        System.out.printf("Average RT:      %.2f\n", totalRt / n);
        System.out.printf("CPU Utilization: %.2f%%\n", cpuUtilization);
        System.out.printf("Throughput:      %.2f processes/unit time\n", throughput);
        System.out.printf("Context Switches:%d\n", contextSwitches);
    }
}


package priorityscheduling;

import java.util.*;

public class PriorityScheduling
{
    // MAIN PROGRAM
    public static void main(String[] args)
    {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of patients: ");
        int n = sc.nextInt();

        if (n <= 0)
            return;

        int[] at = new int[n];
        int[] bt = new int[n];
        int[] priority = new int[n];

        System.out.println("Enter AT, BT and Priority:");

        for (int i = 0; i < n; i++)
        {
            System.out.print("P" + (i+1) + ": ");

            at[i] = sc.nextInt();
            bt[i] = sc.nextInt();
            priority[i] = sc.nextInt();

            if (at[i] < 0 || bt[i] <= 0 ||
                    priority[i] < 1 || priority[i] > 3)
            {
                System.out.println("Invalid input.");
                return;
            }
        }

        schedule(at, bt, priority, true);

        schedule(at, bt, priority, false);

        sc.close();
    }


    // PRIORITY SCHEDULING
    static void schedule(int[] at, int[] bt,
                         int[] priority, boolean preemptive)
    {
        int n = at.length;

        // Remaining burst time
        int[] rt = bt.clone();

        int[] ct = new int[n];
        int[] tat = new int[n];
        int[] wt = new int[n];

        int time = 0, completed = 0;
        int totalWT = 0, totalTAT = 0;

        if (preemptive)
            System.out.println("\nPREEMPTIVE PRIORITY");
        else
            System.out.println("\nNON-PREEMPTIVE PRIORITY");

        System.out.println("Gantt Chart:");
        System.out.print(time);

        while (completed < n)
        {
            int p = -1;

            // Find highest priority arrived process
            for (int i = 0; i < n; i++)
            {
                if (at[i] <= time && rt[i] > 0)
                {
                    if (p == -1 ||
                            priority[i] < priority[p] ||
                            (priority[i] == priority[p] &&
                                    at[i] < at[p]))
                    {
                        p = i;
                    }
                }
            }

            // CPU is idle
            if (p == -1)
            {
                time++;
                System.out.print(" | Idle | " + time);
                continue;
            }

            // Preemptive: execute for one unit
            // Non-preemptive: execute completely
            int duration = preemptive ? 1 : rt[p];

            time += duration;
            rt[p] -= duration;

            System.out.print(" | P" + (p+1) + " | " + time);

            // Process completed
            if (rt[p] == 0)
            {
                completed++;

                ct[p] = time;
                tat[p] = ct[p] - at[p];
                wt[p] = tat[p] - bt[p];
            }
        }

        // Display results
        System.out.println("\n\nPID\tAT\tBT\tPR\tCT\tTAT\tWT");

        for (int i = 0; i < n; i++)
        {
            System.out.println("P" + (i+1) + "\t" +
                    at[i] + "\t" +
                    bt[i] + "\t" +
                    priority[i] + "\t" +
                    ct[i] + "\t" +
                    tat[i] + "\t" +
                    wt[i]);

            totalWT += wt[i];
            totalTAT += tat[i];
        }

        System.out.printf("Average WT: %.2f\n",
                (double)totalWT / n);

        System.out.printf("Average TAT: %.2f\n",
                (double)totalTAT / n);
    }
}

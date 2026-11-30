
package roundrobin;

import java.util.*;

public class RoundRobin
{
    // MAIN PROGRAM
    public static void main(String[] args)
    {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of calls: ");
        int n = sc.nextInt();

        if (n <= 0)
            return;

        int[] at = new int[n];
        int[] bt = new int[n];

        System.out.println("Enter AT and BT:");

        for (int i = 0; i < n; i++)
        {
            System.out.print("P" + (i+1) + ": ");

            at[i] = sc.nextInt();
            bt[i] = sc.nextInt();

            if (at[i] < 0 || bt[i] <= 0)
            {
                System.out.println("Invalid input.");
                return;
            }
        }

        System.out.print("Enter time quantum: ");
        int quantum = sc.nextInt();

        if (quantum <= 0)
        {
            System.out.println("Invalid time quantum.");
            return;
        }

        roundRobin(at, bt, quantum);

        sc.close();
    }


    // ROUND ROBIN SCHEDULING
    static void roundRobin(int[] at, int[] bt, int quantum)
    {
        int n = at.length;

        // Remaining burst time
        int[] rt = bt.clone();

        int[] ct = new int[n];
        int[] tat = new int[n];
        int[] wt = new int[n];

        // Tracks processes already added to queue
        boolean[] added = new boolean[n];

        Queue<Integer> ready = new LinkedList<>();

        int time = 0, completed = 0;
        int totalWT = 0, totalTAT = 0;

        System.out.println("\nROUND ROBIN SCHEDULING");
        System.out.println("Gantt Chart:");
        System.out.print(time);

        while (completed < n)
        {
            // Add newly arrived processes
            while (true)
            {
                int p = -1;

                for (int i = 0; i < n; i++)
                {
                    if (!added[i] && at[i] <= time)
                    {
                        if (p == -1 || at[i] < at[p])
                            p = i;
                    }
                }

                if (p == -1)
                    break;

                ready.add(p);
                added[p] = true;
            }

            // CPU is idle
            if (ready.isEmpty())
            {
                time++;
                System.out.print(" | Idle | " + time);
                continue;
            }

            // Remove first process from queue
            int p = ready.poll();

            // Execute for quantum or remaining time
            int duration = Math.min(quantum, rt[p]);

            time += duration;
            rt[p] -= duration;

            System.out.print(" | P" + (p+1) + " | " + time);

            // Add processes arriving during execution
            while (true)
            {
                int next = -1;

                for (int i = 0; i < n; i++)
                {
                    if (!added[i] && at[i] <= time)
                    {
                        if (next == -1 || at[i] < at[next])
                            next = i;
                    }
                }

                if (next == -1)
                    break;

                ready.add(next);
                added[next] = true;
            }

            // Process completed
            if (rt[p] == 0)
            {
                completed++;

                ct[p] = time;
                tat[p] = ct[p] - at[p];
                wt[p] = tat[p] - bt[p];
            }
            else
            {
                // Unfinished process goes to end
                ready.add(p);
            }
        }

        // Display results
        System.out.println("\n\nPID\tAT\tBT\tCT\tTAT\tWT");

        for (int i = 0; i < n; i++)
        {
            System.out.println("P" + (i+1) + "\t" +
                    at[i] + "\t" +
                    bt[i] + "\t" +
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

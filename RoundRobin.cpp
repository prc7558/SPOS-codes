
#include <iostream>
#include <vector>
#include <queue>
#include <algorithm>
#include <iomanip>

using namespace std;


// ROUND ROBIN SCHEDULING
void roundRobin(vector<int> at, vector<int> bt, int quantum)
{
    int n = at.size();

    // Remaining burst time
    vector<int> rt = bt;

    vector<int> ct(n), tat(n), wt(n);

    // Tracks processes already added to queue
    vector<bool> added(n, false);

    queue<int> ready;

    int time = 0, completed = 0;
    int totalWT = 0, totalTAT = 0;

    cout << "\nROUND ROBIN SCHEDULING\n";
    cout << "Gantt Chart:\n";
    cout << time;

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

            ready.push(p);
            added[p] = true;
        }

        // CPU is idle
        if (ready.empty())
        {
            time++;
            cout << " | Idle | " << time;
            continue;
        }

        // Remove first process from queue
        int p = ready.front();
        ready.pop();

        // Execute for quantum or remaining time
        int duration = min(quantum, rt[p]);

        time += duration;
        rt[p] -= duration;

        cout << " | P" << p+1 << " | " << time;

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

            ready.push(next);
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
            ready.push(p);
        }
    }

    // Display results
    cout << "\n\nPID\tAT\tBT\tCT\tTAT\tWT\n";

    for (int i = 0; i < n; i++)
    {
        cout << "P" << i+1 << "\t"
             << at[i] << "\t"
             << bt[i] << "\t"
             << ct[i] << "\t"
             << tat[i] << "\t"
             << wt[i] << endl;

        totalWT += wt[i];
        totalTAT += tat[i];
    }

    cout << fixed << setprecision(2);

    cout << "Average WT: "
         << (double)totalWT / n << endl;

    cout << "Average TAT: "
         << (double)totalTAT / n << endl;
}


// MAIN PROGRAM
int main()
{
    int n, quantum;

    cout << "Enter number of calls: ";
    cin >> n;

    if (n <= 0)
        return 0;

    vector<int> at(n), bt(n);

    cout << "Enter AT and BT:\n";

    for (int i = 0; i < n; i++)
    {
        cout << "P" << i+1 << ": ";
        cin >> at[i] >> bt[i];

        if (at[i] < 0 || bt[i] <= 0)
        {
            cout << "Invalid input.\n";
            return 0;
        }
    }

    cout << "Enter time quantum: ";
    cin >> quantum;

    if (quantum <= 0)
    {
        cout << "Invalid time quantum.\n";
        return 0;
    }

    roundRobin(at, bt, quantum);

    return 0;
}

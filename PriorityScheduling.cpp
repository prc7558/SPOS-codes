
#include <iostream>
#include <vector>
#include <iomanip>

using namespace std;


// PRIORITY SCHEDULING
void schedule(vector<int> at, vector<int> bt,
              vector<int> priority, bool preemptive)
{
    int n = at.size();

    // Remaining burst time
    vector<int> rt = bt;

    vector<int> ct(n), tat(n), wt(n);

    int time = 0, completed = 0;
    int totalWT = 0, totalTAT = 0;

    if (preemptive)
        cout << "\nPREEMPTIVE PRIORITY\n";
    else
        cout << "\nNON-PREEMPTIVE PRIORITY\n";

    cout << "Gantt Chart:\n";
    cout << time;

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
            cout << " | Idle | " << time;
            continue;
        }

        // Preemptive: execute for one unit
        // Non-preemptive: execute completely
        int duration = preemptive ? 1 : rt[p];

        time += duration;
        rt[p] -= duration;

        cout << " | P" << p+1 << " | " << time;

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
    cout << "\n\nPID\tAT\tBT\tPR\tCT\tTAT\tWT\n";

    for (int i = 0; i < n; i++)
    {
        cout << "P" << i+1 << "\t"
             << at[i] << "\t"
             << bt[i] << "\t"
             << priority[i] << "\t"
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
    int n;

    cout << "Enter number of patients: ";
    cin >> n;

    if (n <= 0)
        return 0;

    vector<int> at(n), bt(n), priority(n);

    cout << "Enter AT, BT and Priority:\n";

    for (int i = 0; i < n; i++)
    {
        cout << "P" << i+1 << ": ";
        cin >> at[i] >> bt[i] >> priority[i];

        if (at[i] < 0 || bt[i] <= 0 ||
            priority[i] < 1 || priority[i] > 3)
        {
            cout << "Invalid input.\n";
            return 0;
        }
    }

    schedule(at, bt, priority, true);

    schedule(at, bt, priority, false);

    return 0;
}

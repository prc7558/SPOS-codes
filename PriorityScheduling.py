
# PRIORITY SCHEDULING
def schedule(at, bt, priority, preemptive):

    n = len(at)

    # Remaining burst time
    rt = bt.copy()

    ct = [0] * n

    time = completed = 0
    totalWT = totalTAT = 0

    if preemptive:
        print("\nPREEMPTIVE PRIORITY")
    else:
        print("\nNON-PREEMPTIVE PRIORITY")

    print("Gantt Chart:")
    print(time, end="")

    while completed < n:

        p = -1

        # Find highest priority arrived process
        for i in range(n):

            if at[i] <= time and rt[i] > 0:

                if (p == -1 or
                    priority[i] < priority[p] or
                    (priority[i] == priority[p] and
                     at[i] < at[p])):

                    p = i

        # CPU is idle
        if p == -1:

            time += 1
            print(f" | Idle | {time}", end="")
            continue

        # Decide execution duration
        if preemptive:
            duration = 1
        else:
            duration = rt[p]

        # Execute selected process
        time += duration
        rt[p] -= duration

        print(f" | P{p+1} | {time}", end="")

        # Process completed
        if rt[p] == 0:

            completed += 1
            ct[p] = time

    # DISPLAY RESULTS
    print("\n\nPID\tAT\tBT\tPR\tCT\tTAT\tWT")

    for i in range(n):

        tat = ct[i] - at[i]
        wt = tat - bt[i]

        print(f"P{i+1}", at[i], bt[i], priority[i],
              ct[i], tat, wt, sep="\t")

        totalWT += wt
        totalTAT += tat

    print(f"Average WT: {totalWT / n:.2f}")
    print(f"Average TAT: {totalTAT / n:.2f}")


# MAIN PROGRAM
n = int(input("Enter number of patients: "))

if n <= 0:
    print("Invalid input.")
    exit()

at = []
bt = []
priority = []

print("Enter AT, BT and Priority:")

for i in range(n):

    a, b, p = map(int, input(f"P{i+1}: ").split())

    if a < 0 or b <= 0 or p not in [1, 2, 3]:
        print("Invalid input.")
        exit()

    at.append(a)
    bt.append(b)
    priority.append(p)

schedule(at, bt, priority, True)

schedule(at, bt, priority, False)

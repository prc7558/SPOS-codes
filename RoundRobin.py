
# ADD NEWLY ARRIVED PROCESSES TO QUEUE
def addArrivals(at, time, ready, added):

    while True:

        p = -1

        # Find earliest arrived process not yet added
        for i in range(len(at)):

            if not added[i] and at[i] <= time:

                if p == -1 or at[i] < at[p]:
                    p = i

        if p == -1:
            break

        ready.append(p)
        added[p] = True


# ROUND ROBIN SCHEDULING
def roundRobin(at, bt, quantum):

    n = len(at)

    # Remaining burst time
    rt = bt.copy()

    ct = [0] * n
    added = [False] * n

    ready = []

    time = completed = 0
    totalWT = totalTAT = 0

    print("\nROUND ROBIN SCHEDULING")
    print("Gantt Chart:")
    print(time, end="")

    while completed < n:

        # Add newly arrived processes
        addArrivals(at, time, ready, added)

        # CPU is idle
        if not ready:

            time += 1
            print(f" | Idle | {time}", end="")
            continue

        # Remove first process from queue
        p = ready.pop(0)

        # Execute for quantum or remaining burst time
        duration = min(quantum, rt[p])

        time += duration
        rt[p] -= duration

        print(f" | P{p+1} | {time}", end="")

        # Add processes arriving during execution
        addArrivals(at, time, ready, added)

        # Process completed
        if rt[p] == 0:

            completed += 1
            ct[p] = time

        else:

            # Unfinished process goes to end
            ready.append(p)

    # DISPLAY RESULTS
    print("\n\nPID\tAT\tBT\tCT\tTAT\tWT")

    for i in range(n):

        tat = ct[i] - at[i]
        wt = tat - bt[i]

        print(f"P{i+1}", at[i], bt[i],
              ct[i], tat, wt, sep="\t")

        totalWT += wt
        totalTAT += tat

    print(f"Average WT: {totalWT / n:.2f}")
    print(f"Average TAT: {totalTAT / n:.2f}")


# MAIN PROGRAM
n = int(input("Enter number of calls: "))

if n <= 0:
    print("Invalid input.")
    exit()

at = []
bt = []

print("Enter AT and BT:")

for i in range(n):

    a, b = map(int, input(f"P{i+1}: ").split())

    if a < 0 or b <= 0:
        print("Invalid input.")
        exit()

    at.append(a)
    bt.append(b)

quantum = int(input("Enter time quantum: "))

if quantum <= 0:
    print("Invalid time quantum.")
    exit()

roundRobin(at, bt, quantum)


# SAFETY ALGORITHM
def isSafe():

    # Temporary copy of available resources
    work = available.copy()

    finish = [False] * n
    safeSequence = []

    while len(safeSequence) < n:

        found = False

        for i in range(n):

            if finish[i]:
                continue

            canExecute = True

            # Check if all required resources are available
            for j in range(m):

                if need[i][j] > work[j]:
                    canExecute = False
                    break

            # Complete process and release resources
            if canExecute:

                for j in range(m):
                    work[j] += allocation[i][j]

                finish[i] = True
                safeSequence.append(i)
                found = True

        # No unfinished process can execute
        if not found:
            print("\nSystem is in an UNSAFE state.")
            return False

    print("\nSystem is in a SAFE state.")

    print("Safe Sequence:", " -> ".join(
        f"P{i}" for i in safeSequence))

    return True


# RESOURCE REQUEST ALGORITHM
def requestResources():

    p = int(input("\nEnter process number: "))

    if p < 0 or p >= n:
        print("Invalid process number.")
        return

    request = list(map(int, input(
        "Enter requested resources: ").split()))

    if len(request) != m:
        print("Invalid number of resources.")
        return

    # Validate request
    for j in range(m):

        if request[j] < 0 or request[j] > need[p][j]:
            print("Invalid request or exceeds maximum need.")
            return

        if request[j] > available[j]:
            print("Resources unavailable. Process must wait.")
            return

    # Temporarily allocate resources
    for j in range(m):

        available[j] -= request[j]
        allocation[p][j] += request[j]
        need[p][j] -= request[j]

    # Check safety after allocation
    if isSafe():

        print("Request GRANTED.")

    else:

        # Restore original resources
        for j in range(m):

            available[j] += request[j]
            allocation[p][j] -= request[j]
            need[p][j] += request[j]

        print("Request DENIED. Original state restored.")


# INPUT MATRIX
def getMatrix(name):

    matrix = []

    print("\nEnter", name, "Matrix:")

    for i in range(n):

        row = list(map(int, input().split()))

        if len(row) != m or any(x < 0 for x in row):
            print("Invalid matrix input.")
            exit()

        matrix.append(row)

    return matrix


# MAIN PROGRAM
print("Bank Loan Resource Management")

n = int(input("Enter number of processes: "))
m = int(input("Enter number of resource types: "))

if n <= 0 or m <= 0:
    print("Invalid input.")
    exit()

allocation = getMatrix("Allocation")
maximum = getMatrix("Maximum")

available = list(map(int, input(
    "\nEnter Available Resources: ").split()))

if len(available) != m or any(x < 0 for x in available):
    print("Invalid available resources.")
    exit()

# CALCULATE NEED MATRIX
need = []

for i in range(n):

    row = []

    for j in range(m):

        value = maximum[i][j] - allocation[i][j]

        if value < 0:
            print("Allocation exceeds maximum demand.")
            exit()

        row.append(value)

    need.append(row)

# DISPLAY NEED MATRIX
print("\nNEED MATRIX")

for i in range(n):
    print(f"P{i}:", *need[i])

# CHECK INITIAL SAFETY
isSafe()

# ACCEPT ADDITIONAL RESOURCE REQUESTS
while input("\nRequest additional resources? (y/n): ").lower() == "y":

    requestResources()

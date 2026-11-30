
#include <iostream>
#include <vector>

using namespace std;


// NUMBER OF PROCESSES AND RESOURCES
int n, m;

// RESOURCE MATRICES
vector<vector<int>> allocation;
vector<vector<int>> maximum;
vector<vector<int>> need;

// AVAILABLE RESOURCES
vector<int> available;


// CALCULATE NEED MATRIX
void calculateNeed()
{
    for (int i = 0; i < n; i++)
    {
        for (int j = 0; j < m; j++)
        {
            need[i][j] = maximum[i][j] - allocation[i][j];
        }
    }
}


// DISPLAY NEED MATRIX
void displayNeed()
{
    cout << "\nNEED MATRIX\n";

    for (int i = 0; i < n; i++)
    {
        cout << "P" << i << ": ";

        for (int j = 0; j < m; j++)
        {
            cout << need[i][j] << " ";
        }

        cout << endl;
    }
}


// SAFETY ALGORITHM
bool isSafe()
{
    // Temporary copy of available resources
    vector<int> work = available;

    // Initially all processes are unfinished
    vector<bool> finish(n, false);

    vector<int> safeSequence;

    while (safeSequence.size() < n)
    {
        bool found = false;

        for (int i = 0; i < n; i++)
        {
            // Skip completed processes
            if (finish[i])
                continue;

            bool canExecute = true;

            // Check if all required resources are available
            for (int j = 0; j < m; j++)
            {
                if (need[i][j] > work[j])
                {
                    canExecute = false;
                    break;
                }
            }

            // Execute process and release its resources
            if (canExecute)
            {
                for (int j = 0; j < m; j++)
                {
                    work[j] += allocation[i][j];
                }

                finish[i] = true;
                safeSequence.push_back(i);
                found = true;
            }
        }

        // No unfinished process can execute
        if (!found)
        {
            cout << "\nSystem is in an UNSAFE state.\n";
            return false;
        }
    }

    // All processes completed successfully
    cout << "\nSystem is in a SAFE state.\n";
    cout << "Safe Sequence: ";

    for (int i = 0; i < n; i++)
    {
        cout << "P" << safeSequence[i];

        if (i < n - 1)
            cout << " -> ";
    }

    cout << endl;

    return true;
}


// RESOURCE REQUEST ALGORITHM
void requestResources()
{
    int p;

    cout << "\nEnter process number: ";
    cin >> p;

    // Validate process number
    if (p < 0 || p >= n)
    {
        cout << "Invalid process number.\n";
        return;
    }

    vector<int> request(m);

    cout << "Enter requested resources: ";

    for (int j = 0; j < m; j++)
    {
        cin >> request[j];
    }

    // Check whether request is valid
    for (int j = 0; j < m; j++)
    {
        if (request[j] < 0 || request[j] > need[p][j])
        {
            cout << "Request exceeds maximum need or is invalid.\n";
            return;
        }

        if (request[j] > available[j])
        {
            cout << "Resources unavailable. Process must wait.\n";
            return;
        }
    }

    // Temporarily allocate requested resources
    for (int j = 0; j < m; j++)
    {
        available[j] -= request[j];
        allocation[p][j] += request[j];
        need[p][j] -= request[j];
    }

    // Check safety after allocation
    if (isSafe())
    {
        cout << "Request GRANTED.\n";
    }
    else
    {
        // Restore original resources
        for (int j = 0; j < m; j++)
        {
            available[j] += request[j];
            allocation[p][j] -= request[j];
            need[p][j] += request[j];
        }

        cout << "Request DENIED. Original state restored.\n";
    }
}


// INPUT RESOURCE MATRICES
bool getInput()
{
    cout << "Enter number of processes: ";
    cin >> n;

    cout << "Enter number of resource types: ";
    cin >> m;

    if (n <= 0 || m <= 0)
        return false;

    // Create matrices according to input size
    allocation.resize(n, vector<int>(m));
    maximum.resize(n, vector<int>(m));
    need.resize(n, vector<int>(m));
    available.resize(m);


    cout << "\nEnter Allocation Matrix:\n";

    for (int i = 0; i < n; i++)
    {
        for (int j = 0; j < m; j++)
        {
            cin >> allocation[i][j];

            if (allocation[i][j] < 0)
                return false;
        }
    }


    cout << "\nEnter Maximum Matrix:\n";

    for (int i = 0; i < n; i++)
    {
        for (int j = 0; j < m; j++)
        {
            cin >> maximum[i][j];

            if (maximum[i][j] < allocation[i][j])
                return false;
        }
    }


    cout << "\nEnter Available Resources: ";

    for (int j = 0; j < m; j++)
    {
        cin >> available[j];

        if (available[j] < 0)
            return false;
    }

    return !cin.fail();
}


// MAIN PROGRAM
int main()
{
    cout << "Bank Loan Resource Management\n";

    if (!getInput())
    {
        cout << "Invalid input.\n";
        return 0;
    }

    calculateNeed();

    displayNeed();

    isSafe();

    // Accept additional resource requests
    char choice;

    while (true)
    {
        cout << "\nRequest additional resources? (y/n): ";
        cin >> choice;

        if (choice != 'y' && choice != 'Y')
            break;

        requestResources();
    }

    return 0;
}

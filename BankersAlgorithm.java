
package bankersalgorithm;

import java.util.*;

public class BankersAlgorithm
{
    static Scanner sc = new Scanner(System.in);

    // NUMBER OF PROCESSES AND RESOURCES
    static int n, m;

    // RESOURCE MATRICES
    static int[][] allocation;
    static int[][] maximum;
    static int[][] need;

    // AVAILABLE RESOURCES
    static int[] available;


    // MAIN PROGRAM
    public static void main(String[] args)
    {
        System.out.println("Bank Loan Resource Management");

        if (!getInput())
        {
            System.out.println("Invalid input.");
            return;
        }

        calculateNeed();

        displayNeed();

        isSafe();

        // Accept additional resource requests
        while (true)
        {
            System.out.print(
                    "\nRequest additional resources? (y/n): ");

            String choice = sc.next();

            if (!choice.equalsIgnoreCase("y"))
                break;

            requestResources();
        }

        sc.close();
    }


    // INPUT RESOURCE MATRICES
    static boolean getInput()
    {
        System.out.print("Enter number of processes: ");
        n = sc.nextInt();

        System.out.print("Enter number of resource types: ");
        m = sc.nextInt();

        if (n <= 0 || m <= 0)
            return false;

        // Create matrices according to input size
        allocation = new int[n][m];
        maximum = new int[n][m];
        need = new int[n][m];
        available = new int[m];


        System.out.println("\nEnter Allocation Matrix:");

        for (int i = 0; i < n; i++)
        {
            for (int j = 0; j < m; j++)
            {
                allocation[i][j] = sc.nextInt();

                if (allocation[i][j] < 0)
                    return false;
            }
        }


        System.out.println("\nEnter Maximum Matrix:");

        for (int i = 0; i < n; i++)
        {
            for (int j = 0; j < m; j++)
            {
                maximum[i][j] = sc.nextInt();

                if (maximum[i][j] < allocation[i][j])
                    return false;
            }
        }


        System.out.print("\nEnter Available Resources: ");

        for (int j = 0; j < m; j++)
        {
            available[j] = sc.nextInt();

            if (available[j] < 0)
                return false;
        }

        return true;
    }


    // CALCULATE NEED MATRIX
    static void calculateNeed()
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
    static void displayNeed()
    {
        System.out.println("\nNEED MATRIX");

        for (int i = 0; i < n; i++)
        {
            System.out.print("P" + i + ": ");

            for (int j = 0; j < m; j++)
            {
                System.out.print(need[i][j] + " ");
            }

            System.out.println();
        }
    }


    // SAFETY ALGORITHM
    static boolean isSafe()
    {
        // Temporary copy of available resources
        int[] work = available.clone();

        // Initially all processes are unfinished
        boolean[] finish = new boolean[n];

        ArrayList<Integer> safeSequence = new ArrayList<>();

        while (safeSequence.size() < n)
        {
            boolean found = false;

            for (int i = 0; i < n; i++)
            {
                // Skip completed processes
                if (finish[i])
                    continue;

                boolean canExecute = true;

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
                    safeSequence.add(i);
                    found = true;
                }
            }

            // No unfinished process can execute
            if (!found)
            {
                System.out.println(
                        "\nSystem is in an UNSAFE state.");

                return false;
            }
        }

        // All processes completed successfully
        System.out.println("\nSystem is in a SAFE state.");
        System.out.print("Safe Sequence: ");

        for (int i = 0; i < n; i++)
        {
            System.out.print("P" + safeSequence.get(i));

            if (i < n - 1)
                System.out.print(" -> ");
        }

        System.out.println();

        return true;
    }


    // RESOURCE REQUEST ALGORITHM
    static void requestResources()
    {
        System.out.print("\nEnter process number: ");
        int p = sc.nextInt();

        // Validate process number
        if (p < 0 || p >= n)
        {
            System.out.println("Invalid process number.");
            return;
        }

        int[] request = new int[m];

        System.out.print("Enter requested resources: ");

        for (int j = 0; j < m; j++)
        {
            request[j] = sc.nextInt();
        }

        // Check whether request is valid
        for (int j = 0; j < m; j++)
        {
            if (request[j] < 0 || request[j] > need[p][j])
            {
                System.out.println(
                        "Request exceeds maximum need or is invalid.");

                return;
            }

            if (request[j] > available[j])
            {
                System.out.println(
                        "Resources unavailable. Process must wait.");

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
            System.out.println("Request GRANTED.");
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

            System.out.println(
                    "Request DENIED. Original state restored.");
        }
    }
}

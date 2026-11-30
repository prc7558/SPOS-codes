package pagereplacement;

import java.util.*;

public class PageReplacement
{
    // DISPLAY FINAL RESULTS
    static void display(String name, int hits, int faults)
    {
        int total = hits + faults;

        System.out.println("\nAlgorithm: " + name);
        System.out.println("Page Hits: " + hits);
        System.out.println("Page Faults: " + faults);

        System.out.printf("Page Hit Percentage: %.2f%%\n",
                          hits * 100.0 / total);

        System.out.printf("Page Fault Percentage: %.2f%%\n",
                          faults * 100.0 / total);
    }


    // FIFO PAGE REPLACEMENT
    static void FIFO(ArrayList<Integer> pages, int size)
    {
        ArrayList<Integer> frames = new ArrayList<>();
        int hits = 0, faults = 0;

        for (int page : pages)
        {
            // Check if page is already present
            if (frames.contains(page))
            {
                hits++;
            }
            else
            {
                faults++;

                // Remove oldest page if memory is full
                if (frames.size() == size)
                {
                    frames.remove(0);
                }

                // Insert new page
                frames.add(page);
            }
        }

        display("FIFO", hits, faults);
    }


    // LRU PAGE REPLACEMENT
    static void LRU(ArrayList<Integer> pages, int size)
    {
        ArrayList<Integer> frames = new ArrayList<>();
        int hits = 0, faults = 0;

        for (int page : pages)
        {
            // Move recently used page to the end
            if (frames.contains(page))
            {
                hits++;
                frames.remove(Integer.valueOf(page));
                frames.add(page);
            }
            else
            {
                faults++;

                // Remove least recently used page
                if (frames.size() == size)
                {
                    frames.remove(0);
                }

                // Insert new page
                frames.add(page);
            }
        }

        display("LRU", hits, faults);
    }


    // OPTIMAL PAGE REPLACEMENT
    static void Optimal(ArrayList<Integer> pages, int size)
    {
        ArrayList<Integer> frames = new ArrayList<>();
        int hits = 0, faults = 0;

        for (int i = 0; i < pages.size(); i++)
        {
            int page = pages.get(i);

            if (frames.contains(page))
            {
                hits++;
            }
            else
            {
                faults++;

                if (frames.size() == size)
                {
                    // Get all future page requests
                    List<Integer> future =
                        pages.subList(i + 1, pages.size());

                    int farthest = -1;
                    int victim = frames.get(0);

                    for (int frame : frames)
                    {
                        // Remove page if never used again
                        if (!future.contains(frame))
                        {
                            victim = frame;
                            break;
                        }

                        // Find next occurrence of page
                        int index = future.indexOf(frame);

                        // Select page used farthest in future
                        if (index > farthest)
                        {
                            farthest = index;
                            victim = frame;
                        }
                    }

                    frames.remove(Integer.valueOf(victim));
                }

                // Insert new page
                frames.add(page);
            }
        }

        display("Optimal", hits, faults);
    }


    // MAIN PROGRAM
    public static void main(String[] args)
    {
        Scanner sc = new Scanner(System.in);
        ArrayList<Integer> pages = new ArrayList<>();

        System.out.println("College Computer Lab - Page Replacement");

        System.out.print("Enter page sequence: ");

        // Read entire sequence from one line
        Scanner input = new Scanner(sc.nextLine());

        while (input.hasNextInt())
        {
            pages.add(input.nextInt());
        }

        System.out.print("Enter number of frames: ");
        int size = sc.nextInt();

        // Validate input
        if (pages.isEmpty() || input.hasNext() || size <= 0)
        {
            System.out.println("Invalid page sequence or memory size.");
        }
        else
        {
            FIFO(pages, size);
            LRU(pages, size);
            Optimal(pages, size);
        }

        input.close();
        sc.close();
    }
}
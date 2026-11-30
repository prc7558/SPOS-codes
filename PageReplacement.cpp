
#include <iostream>
#include <vector>
#include <algorithm>
#include <sstream>
#include <iomanip>
#include <string>

using namespace std;


// DISPLAY FINAL RESULTS
void display(string name, int hits, int faults)
{
    int total = hits + faults;

    cout << "\nAlgorithm: " << name << endl;
    cout << "Page Hits: " << hits << endl;
    cout << "Page Faults: " << faults << endl;

    cout << fixed << setprecision(2);

    cout << "Page Hit Percentage: "
         << hits * 100.0 / total << "%" << endl;

    cout << "Page Fault Percentage: "
         << faults * 100.0 / total << "%" << endl;
}


// FIFO PAGE REPLACEMENT
void FIFO(vector<int> pages, int size)
{
    vector<int> frames;
    int hits = 0, faults = 0;

    for (int page : pages)
    {
        // Check if page is already present
        if (find(frames.begin(), frames.end(), page) != frames.end())
        {
            hits++;
        }
        else
        {
            faults++;

            // Remove oldest page if memory is full
            if (frames.size() == size)
            {
                frames.erase(frames.begin());
            }

            // Insert new page
            frames.push_back(page);
        }
    }

    display("FIFO", hits, faults);
}


// LRU PAGE REPLACEMENT
void LRU(vector<int> pages, int size)
{
    vector<int> frames;
    int hits = 0, faults = 0;

    for (int page : pages)
    {
        // Find page in memory
        auto pos = find(frames.begin(), frames.end(), page);

        if (pos != frames.end())
        {
            hits++;

            // Move recently used page to the end
            frames.erase(pos);
            frames.push_back(page);
        }
        else
        {
            faults++;

            // Remove least recently used page
            if (frames.size() == size)
            {
                frames.erase(frames.begin());
            }

            // Insert new page
            frames.push_back(page);
        }
    }

    display("LRU", hits, faults);
}


// OPTIMAL PAGE REPLACEMENT
void Optimal(vector<int> pages, int size)
{
    vector<int> frames;
    int hits = 0, faults = 0;

    for (int i = 0; i < pages.size(); i++)
    {
        int page = pages[i];

        // Check if page is already present
        if (find(frames.begin(), frames.end(), page) != frames.end())
        {
            hits++;
        }
        else
        {
            faults++;

            if (frames.size() == size)
            {
                int farthest = -1;
                int victim = 0;

                // Check future use of every frame
                for (int j = 0; j < frames.size(); j++)
                {
                    int k;

                    // Find next occurrence of frame
                    for (k = i + 1; k < pages.size(); k++)
                    {
                        if (pages[k] == frames[j])
                            break;
                    }

                    // Remove page if never used again
                    if (k == pages.size())
                    {
                        victim = j;
                        break;
                    }

                    // Select page used farthest in future
                    if (k > farthest)
                    {
                        farthest = k;
                        victim = j;
                    }
                }

                // Remove selected page
                frames.erase(frames.begin() + victim);
            }

            // Insert new page
            frames.push_back(page);
        }
    }

    display("Optimal", hits, faults);
}


// MAIN PROGRAM
int main()
{
    vector<int> pages;
    string line;
    int page, size;

    cout << "College Computer Lab - Page Replacement\n";

    cout << "Enter page sequence: ";
    getline(cin, line);

    // Read all numbers from the input line
    stringstream input(line);

    while (input >> page)
    {
        pages.push_back(page);
    }

    cout << "Enter number of frames: ";

    // Validate input
    if (!(cin >> size) || pages.empty() ||
        !input.eof() || size <= 0)
    {
        cout << "Invalid page sequence or memory size.\n";
        return 0;
    }

    FIFO(pages, size);
    LRU(pages, size);
    Optimal(pages, size);

    return 0;
}

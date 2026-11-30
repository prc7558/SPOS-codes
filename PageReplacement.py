# DISPLAY FINAL RESULTS
def display(name, hits, faults):
    total = hits + faults

    print("\nAlgorithm:", name)
    print("Page Hits:", hits)
    print("Page Faults:", faults)
    print(f"Page Hit Percentage: {hits / total * 100:.2f}%")
    print(f"Page Fault Percentage: {faults / total * 100:.2f}%")


# FIFO PAGE REPLACEMENT
def FIFO(pages, size):
    frames = []
    hits = faults = 0

    for page in pages:

        # Check if page is already present
        if page in frames:
            hits += 1

        else:
            faults += 1

            # Remove the oldest page if memory is full
            if len(frames) == size:
                frames.pop(0)

            # Insert new page
            frames.append(page)

    display("FIFO", hits, faults)


# LRU PAGE REPLACEMENT
def LRU(pages, size):
    frames = []
    hits = faults = 0

    for page in pages:

        # Move recently used page to the end
        if page in frames:
            hits += 1
            frames.remove(page)
            frames.append(page)

        else:
            faults += 1

            # Remove least recently used page
            if len(frames) == size:
                frames.pop(0)

            # Insert new page
            frames.append(page)

    display("LRU", hits, faults)


# OPTIMAL PAGE REPLACEMENT
def Optimal(pages, size):
    frames = []
    hits = faults = 0

    for i in range(len(pages)):
        page = pages[i]

        if page in frames:
            hits += 1

        else:
            faults += 1

            if len(frames) == size:

                # Get all future page requests
                future = pages[i + 1:]

                farthest = -1
                victim = frames[0]

                for frame in frames:

                    # Remove page if never used again
                    if frame not in future:
                        victim = frame
                        break

                    # Find next occurrence of page
                    index = future.index(frame)

                    # Select page used farthest in future
                    if index > farthest:
                        farthest = index
                        victim = frame

                frames.remove(victim)

            # Insert new page
            frames.append(page)

    display("Optimal", hits, faults)


# MAIN PROGRAM
print("College Computer Lab - Page Replacement")

pages = list(map(int, input("Enter page sequence: ").split()))
size = int(input("Enter number of frames: "))

# Validate input
if len(pages) == 0 or size <= 0:
    print("Invalid page sequence or memory size.")

else:
    FIFO(pages, size)
    LRU(pages, size)
    Optimal(pages, size)

# Hamiltonian Cycle Finder

## Overview
This project implements a parallel algorithm to find a **Hamiltonian cycle** in a directed graph. A Hamiltonian cycle is a cycle that visits each vertex exactly once and returns to the starting vertex. The solution uses **multithreading** to speed up the search process and provides performance measurements for graphs of varying sizes.

---

## Algorithms

### Directed Graph Representation
The graph is represented using an adjacency list:
- **Container:** A list of lists where each sublist contains the neighbors of a node.
- **Nodes:** A list of integers representing the vertices in the graph.

### Hamiltonian Cycle Generation
The method `DirectedGraph.generateRandomHamiltonian(int size)` ensures the graph contains at least one Hamiltonian cycle:
1. Randomize the node order.
2. Connect nodes sequentially to form a cycle.
3. Add extra random edges to increase complexity.

### Hamiltonian Cycle Search
The cycle search starts from each vertex and is parallelized across multiple threads:
1. Each thread explores paths from a specific starting node.
2. Uses a depth-first search (DFS) approach:
    - Tracks visited nodes in a path.
    - Checks if all nodes have been visited and if the last node connects to the starting node.
3. If a Hamiltonian cycle is found:
    - Updates a shared result list with the cycle.
    - Stops all threads using a shared flag.

---

## Synchronization in Parallelized Variants

### Shared Resources
1. **Result List:** A shared list to store the discovered Hamiltonian cycle.
2. **AtomicBoolean:** A flag to indicate if a cycle has been found, allowing threads to stop further exploration.
3. **ReentrantLock:** Ensures thread-safe updates to the shared result list.

### Synchronization Techniques
1. **AtomicBoolean (`aBoolean`):**
    - Thread-safe variable used to coordinate between threads.
    - Ensures that once a cycle is found, all threads terminate their search.

2. **ReentrantLock:**
    - Protects writes to the shared `result` list to avoid race conditions.
    - Ensures only one thread updates the result at a time.

---

## Performance Measurements

### Test Setup
- **Graph Sizes:** Generated with `10 × i` vertices, where \( i = 1, 2, ..., 5000 \).
- **Threads:** Fixed number of threads (`NR_THREADS = 5`).
- **Timeout:** Each graph search is limited to 10 seconds.

### Output
The program measures the time taken to find a Hamiltonian cycle for each graph size and outputs it in milliseconds. Example:


### Observations
1. **Small Graphs:** Fast search due to fewer vertices and simpler paths.
2. **Larger Graphs:** Execution time increases due to higher complexity and larger search space.
3. **Timeouts:** If a cycle is not found within 10 seconds, the program terminates the search for that graph.

---

## How to Run

1. **Compile the Project:**
   ```bash
   javac -d out src/org/example/*.java


---

## Improvements and Limitations

### Improvements
1. **Dynamic Thread Allocation:** Use adaptive thread pools for better resource utilization.
2. **Optimized Graph Generation:** Generate more diverse random graphs.

### Limitations
1. **Timeout Sensitivity:** Large graphs might require longer timeouts for accurate results.
2. **Scalability:** Fixed thread count limits performance for massive graphs.
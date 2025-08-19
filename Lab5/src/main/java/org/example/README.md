# Polynomial Multiplication Algorithms

This project implements polynomial multiplication using both **regular (O(n²))** and **Karatsuba (divide-and-conquer)** algorithms. Each algorithm is implemented in two variants: **sequential** and **parallelized**.

## Algorithms Overview

### 1. Simple Multiplication

#### Description
- Uses the **classical O(n²)** approach for polynomial multiplication.
- Multiplies every term from the first polynomial with every term from the second polynomial and adds the results to the corresponding indices in the result polynomial.

#### Implementation Details
- A nested loop is used:
    - Outer loop iterates over terms of the first polynomial.
    - Inner loop iterates over terms of the second polynomial.
- Contributions from terms are summed into the correct index of the result polynomial.

#### Complexity
- **Time Complexity:** \(O(n^2)\)
    - \(n\): Number of coefficients in the polynomials.
- **Space Complexity:** \(O(n)\) (to store the result polynomial).

---

### 2. Karatsuba Multiplication

#### Description
- A **divide-and-conquer** approach to polynomial multiplication that reduces the number of multiplications compared to the simple method.
- Splits each polynomial into two parts:
    - **Low terms**: Terms with lower powers.
    - **High terms**: Terms with higher powers.

#### Steps
1. Split the polynomials \(P\) and \(Q\) into:
    - \(P = {lowP1} + x^m * {highP1}\)
    - \(Q = {lowP2} + x^m * {highP2}\)
2. Compute three intermediate products:
    - \(z1 = {karatsuba(lowP1, lowP2)}\)
    - \(z2 = {karatsuba(lowP1 + highP1, lowP2 + highP2)}\)
    - \(z3 = {karatsuba(highP1, highP2)}\)
3. Combine the results:
   \[
   {Result} = z3 * x^{2m} + (z2 - z3 - z1) * x^m + z1
   \]

#### Complexity
- **Time Complexity:** \(O(n^{\log_2 3})
- **Space Complexity:** \(O(n)\) (for storing the intermediate results).

---

### 3. Parallelization

#### Simple Multiplication (Threaded)
- **Approach:** Divides the computation of result polynomial coefficients among multiple threads.
- **Thread Tasks:**
    - Each thread computes a range of coefficients independently by summing contributions from terms of the input polynomials.
- **Synchronization:** Threads write to different indices of the result polynomial, reducing contention.

#### Karatsuba Multiplication (Threaded)
- **Approach:** Recursive calls are parallelized using threads, with a limit on the recursion depth to avoid excessive overhead.
- **Thread Tasks:**
    - Each of the three subproblems (\(z1, z2, z3\)) is computed in a separate thread.
- **Max Depth:** Stops parallelization after a certain recursion depth (`MAX_DEPTH`) to balance thread overhead and computational gain.

---

## Performance Comparison

1. **Sequential vs. Parallel:**
    - Sequential algorithms are simpler but slower for large inputs.
    - Parallel algorithms utilize multiple cores to speed up computation but introduce thread management overhead.
2. **Simple vs. Karatsuba:**
    - Karatsuba is faster for large polynomials due to reduced computational complexity.
    - Simple algorithms may perform better for small polynomials because of lower constant overhead.

---

## Synchronization in Parallel Algorithms

- **Thread-Safe Access:**
    - Shared data structures (like the result polynomial) are accessed by multiple threads.
    - Proper synchronization is ensured to maintain correctness in parallel computations.
- **Executor Service:**
    - A thread pool is used to manage threads efficiently, with tasks distributed based on the range of coefficients to calculate.

---

## Implementation Notes

- **Thread Pool Size:** The thread pool size is fixed (`NR_THREADS = 5`), but it can be dynamically adjusted based on the system's available CPU cores.
- **Optimization Opportunities:**
    - Further minimize synchronization bottlenecks.
    - Dynamically adjust the recursion depth for the parallelized Karatsuba algorithm based on input size.


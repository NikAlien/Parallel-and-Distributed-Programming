package org.example;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

public class CycleFinder {
    private final DirectedGraph graph;
    private final int startingNode;
    private Set<Integer> visited = new LinkedHashSet<>();
    private List<Integer> resultPath = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();
    private ExecutorService executor;
    private final int maxDepth = 2;

    public CycleFinder(DirectedGraph graph, int startingNode) {
        this.graph = graph;
        this.startingNode = startingNode;
    }

    private void visitNodeConcurrently(int node, int depth) {
        lock.lock();
        if (!resultPath.isEmpty()) {
            lock.unlock();
            return;
        }
        lock.unlock();

        if (depth < maxDepth) {
            visited.add(node);
            if (visited.size() != graph.getNodesCount()) {
                List<Future<?>> futures = new ArrayList<>();
                for (Integer neighbour : graph.getNeighbours(node)) {
                    if (!visited.contains(neighbour)) {
                        futures.add(executor.submit(() -> visitNodeConcurrently(neighbour, depth + 1)));
                    }
                }
                for (Future<?> future : futures) {
                    try {
                        future.get();
                    } catch (InterruptedException | ExecutionException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            } else if (graph.getNeighbours(node).contains(startingNode)) {
                lock.lock();
                resultPath.addAll(visited);
                lock.unlock();
            }
        } else {
            visitNode(node);
        }
    }

    public List<Integer> getListConcurrently(int threadsNumber) throws InterruptedException {
        executor = Executors.newFixedThreadPool(threadsNumber);
        resultPath.clear();
        visitNodeConcurrently(startingNode, 0);
        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.DAYS);
        return resultPath;
    }

    private void visitNode(int node) {
        lock.lock();
        if (!resultPath.isEmpty()) {
            lock.unlock();
            return;
        }
        lock.unlock();

        visited.add(node);
        if (visited.size() != graph.getNodesCount()) {
            for (Integer neighbour : graph.getNeighbours(node)) {
                if (!visited.contains(neighbour)) {
                    visitNode(neighbour);
                }
            }
        } else if (graph.getNeighbours(node).contains(startingNode)) {
            lock.lock();
            resultPath.addAll(visited);
            lock.unlock();
        }
        visited.remove(node);
    }

    public List<Integer> getList() {
        resultPath.clear();
        visitNode(startingNode);
        return resultPath;
    }
}


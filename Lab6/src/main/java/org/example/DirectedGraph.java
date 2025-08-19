package org.example;

import java.util.*;

public class DirectedGraph {
    private final int nodesCount;
    private final Map<Integer, Set<Integer>> adjacencyList;

    public DirectedGraph(int nodesCount, List<Pair<Integer, Integer>> edges) {
        this.nodesCount = nodesCount;
        this.adjacencyList = new HashMap<>();
        for (Pair<Integer, Integer> edge : edges) {
            adjacencyList.computeIfAbsent(edge.getFirst(), k -> new HashSet<>()).add(edge.getSecond());
        }
    }

    public static DirectedGraph getRandomGraph(int nodesCount, int edgesCount) {
        Random random = new Random();
        List<Pair<Integer, Integer>> edges = new ArrayList<>();
        while (edges.size() < edgesCount) {
            int from = random.nextInt(nodesCount);
            int to = random.nextInt(nodesCount);
            if (from != to && !edges.contains(new Pair<>(from, to))) {
                edges.add(new Pair<>(from, to));
            }
        }
        return new DirectedGraph(nodesCount, edges);
    }

    public Set<Integer> getNeighbours(int node) {
        return adjacencyList.getOrDefault(node, new HashSet<>());
    }

    public int getNodesCount() {
        return nodesCount;
    }
}


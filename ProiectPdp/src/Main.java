import mpi.*;

import java.util.*;

public class Main {

    private static final int NUM_COLORS = 4;

    public static void main(String[] args) {
        // Initialize MPI
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();
        long startTime = System.currentTimeMillis(), endTime;

        Graph graph = initializeGraph();

        // Partition the graph nodes among processes
        List<GraphNode> allNodes = graph.getNodes();
        int totalNodes = allNodes.size();
        int nodesPerProcess = (totalNodes + size - 1) / size; // Ensure all nodes are distributed
        int start = rank * nodesPerProcess;
        int end = Math.min(start + nodesPerProcess, totalNodes);

        List<GraphNode> localNodes = allNodes.subList(start, end);
        Map<Integer, Integer> globalColors = new HashMap<>();

        // Initialize node colors to -1 (uncolored)
        if(rank == 0) {
            for (GraphNode node : localNodes) {
                globalColors.put(node.getLabel(), -1);
            }
        }

        // Perform parallel coloring
        boolean hasConflicts;
        do {
            hasConflicts = colorNodes(localNodes, globalColors);

            // Exchange boundary node colors with neighboring processes
            System.out.println("Rank " + rank + ": " + globalColors);
            synchronizeBoundaryColors(localNodes, globalColors, rank, size);

        } while (hasConflicts);

        // Process 0 displays the results
        if (rank == 0) {
            if(CheckConflicts(allNodes, globalColors)) {
                colorNodes(allNodes, globalColors);
            }
            endTime = System.currentTimeMillis();
            long time = endTime - startTime;
            displayNodeColors(globalColors, Arrays.asList("Red", "Green", "Blue", "Yellow"));
            if (isValidColoring(graph, globalColors)) {
                System.out.println("\n\nThe coloring solution is valid.");
            } else {
                System.out.println("\n\nThe coloring solution is invalid.");
            }
            System.out.println("Time -> " + time + " milliseconds");
        }

        // Finalize MPI
        MPI.Finalize();
    }

    // Initialize the graph and add edges
    private static Graph initializeGraph() {
        Graph graph = new Graph();
        graph.addEdge(1, 2);
        graph.addEdge(1, 3);
        graph.addEdge(1, 4);
        graph.addEdge(2, 3);
        graph.addEdge(2, 5);
        graph.addEdge(3, 6);
        graph.addEdge(4, 5);
        graph.addEdge(4, 7);
        graph.addEdge(5, 8);
        graph.addEdge(6, 7);
        graph.addEdge(6, 8);
        graph.addEdge(7, 9);
        graph.addEdge(8, 10);
        graph.addEdge(9, 10);
        graph.addEdge(10, 11);
        graph.addEdge(11, 12);
        graph.addEdge(12, 13);
        graph.addEdge(13, 14);
        graph.addEdge(14, 15);
        graph.addEdge(15, 16);
        graph.addEdge(16, 17);
        graph.addEdge(17, 18);
        graph.addEdge(18, 19);
        graph.addEdge(19, 20);
        graph.addEdge(4, 8);
        graph.addEdge(3, 10);
        graph.addEdge(7, 14);
        graph.addEdge(2, 11);
        graph.addEdge(6, 16);
        graph.addEdge(5, 13);
        graph.addEdge(9, 15);
        graph.addEdge(12, 19);
        graph.addEdge(13, 17);
        return graph;
    }

    private static boolean colorNodes(List<GraphNode> localNodes, Map<Integer, Integer> localColors) {
        boolean hasConflicts = false;

        // look at which colors are not available / have been used by neighbors
        for (GraphNode node : localNodes) {
            Set<Integer> usedColors = new HashSet<>();
            for (GraphNode neighbor : node.getAdjacentNodes()) {
                Integer color = localColors.get(neighbor.getLabel());
                if (color != null) {
                    usedColors.add(color);
                }
            }

            // Assign the first available color
            for (int color = 1; color <= NUM_COLORS; color++) {
                if (!usedColors.contains(color)) {
                    localColors.put(node.getLabel(), color);
                    break;
                }
            }

            // Check for conflicts
            for (GraphNode neighbor : node.getAdjacentNodes()) {
                if (localColors.get(neighbor.getLabel()) != null &&
                        localColors.get(neighbor.getLabel()).equals(localColors.get(node.getLabel()))) {
                    hasConflicts = true;
                    break;
                }
            }
        }

        return hasConflicts;
    }

    private static boolean CheckConflicts(List<GraphNode> localNodes, Map<Integer, Integer> localColors) {
        boolean hasConflicts = false;

        // look at which colors are not available / have been used by neighbors
        for (GraphNode node : localNodes) {
            Set<Integer> usedColors = new HashSet<>();
            for (GraphNode neighbor : node.getAdjacentNodes()) {
                Integer color = localColors.get(neighbor.getLabel());
                if (color != null) {
                    usedColors.add(color);
                }
            }

            // Check for conflicts
            for (GraphNode neighbor : node.getAdjacentNodes()) {
                if (localColors.get(neighbor.getLabel()) != null &&
                        localColors.get(neighbor.getLabel()).equals(localColors.get(node.getLabel()))) {
                    hasConflicts = true;
                    break;
                }
            }
        }

        return hasConflicts;
    }

    private static void synchronizeBoundaryColors(List<GraphNode> localNodes, Map<Integer, Integer> localColors, int rank, int size) {
        // Serialize boundary node colors and exchange with neighboring processes
        Map<Integer, Integer> boundaryColors = new HashMap<>();
        for (GraphNode node : localNodes) {
            boundaryColors.put(node.getLabel(), localColors.get(node.getLabel()));
        }

        String serializedColors = serializeColors(boundaryColors);
        String[] colorBuffer = new String[size];
        MPI.COMM_WORLD.Allgather(new String[]{serializedColors}, 0, 1, MPI.OBJECT, colorBuffer, 0, 1, MPI.OBJECT);

        // Update local colors with received data
        for (String receivedColors : colorBuffer) {
            Map<Integer, Integer> receivedMap = deserializeColors(receivedColors);
            localColors.putAll(receivedMap);
        }
    }

    private static Map<Integer, Integer> gatherColors(Map<Integer, Integer> localColors, int rank, int size) {
        String serializedColors = serializeColors(localColors);
        String[] gatheredColors = new String[size];
        MPI.COMM_WORLD.Gather(new String[]{serializedColors}, 0, 1, MPI.OBJECT, gatheredColors, 0, 1, MPI.OBJECT, 0);

        Map<Integer, Integer> globalColors = new HashMap<>();
        if (rank == 0) {
            for (String colors : gatheredColors) {
                globalColors.putAll(deserializeColors(colors));
            }
        }

        return globalColors;
    }


    // Validate graph coloring
    private static boolean isValidColoring(Graph graph, Map<Integer, Integer> nodeColors) {
        for (GraphNode node : graph.getNodes()) {
            int nodeColor = nodeColors.getOrDefault(node.getLabel(), -1);
            for (GraphNode neighbor : node.getAdjacentNodes()) {
                int neighborColor = nodeColors.getOrDefault(neighbor.getLabel(), -1);
                if (nodeColor == neighborColor) {
                    System.out.println("Invalid coloring: Node " + node.getLabel() + " and Node " + neighbor.getLabel() + " have the same color.");
                    return false;
                }
            }
        }
        return true;
    }



    // Display node colors
    private static void displayNodeColors(Map<Integer, Integer> nodeColors, List<String> colorList) {
        Map<String, List<Integer>> colorGroups = new HashMap<>();

        for (String color : colorList) {
            colorGroups.put(color, new ArrayList<>());
        }

        for (Map.Entry<Integer, Integer> entry : nodeColors.entrySet()) {
            int colorIndex = entry.getValue() - 1;
            if (colorIndex >= 0 && colorIndex < colorList.size()) {
                String colorName = colorList.get(colorIndex);
                colorGroups.get(colorName).add(entry.getKey());
            }
        }

        for (Map.Entry<String, List<Integer>> entry : colorGroups.entrySet()) {
            System.out.print(entry.getKey() + ": ");
            for (Integer nodeLabel : entry.getValue()) {
                System.out.print("Node " + nodeLabel + " ");
            }
            System.out.println();
        }
    }

    /**
     * Serializes a color map into a string.
     */
    private static String serializeColors(Map<Integer, Integer> colors) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : colors.entrySet()) {
            sb.append(entry.getKey()).append(":").append(entry.getValue()).append(";");
        }
        return sb.toString();
    }

    /**
     * Deserializes a color map from a string.
     */
    private static Map<Integer, Integer> deserializeColors(String data) {
        Map<Integer, Integer> colors = new HashMap<>();
        String[] entries = data.split(";");
        for (String entry : entries) {
            if (!entry.isEmpty()) {
                String[] parts = entry.split(":");
                colors.put(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
            }
        }
        return colors;
    }
}
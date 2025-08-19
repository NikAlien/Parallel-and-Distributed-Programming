package org.example;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static DirectedGraph readGraph(String filename) throws IOException {
        BufferedReader file = new BufferedReader(new FileReader(filename));
        int n = Integer.parseInt(file.readLine());
        List<Pair<Integer, Integer>> edgeList = new ArrayList<>();
        String line;
        while ((line = file.readLine()) != null) {
            String[] tokens = line.split(" ");
            int a = Integer.parseInt(tokens[0]);
            int b = Integer.parseInt(tokens[1]);
            edgeList.add(new Pair<>(a, b));
        }
        return new DirectedGraph(n, edgeList);
    }

    public static void main(String[] args) throws InterruptedException, IOException {
        DirectedGraph graph = DirectedGraph.getRandomGraph(30, 350); // Or use readGraph("src/main/resources/graph.in")
        CycleFinder finder = new CycleFinder(graph, 0);

        System.out.println(finder.getList());
        System.out.println(finder.getListConcurrently(12));
    }
}

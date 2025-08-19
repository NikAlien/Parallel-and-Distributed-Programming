import java.util.*;

public class Graph {

    private List<GraphNode> nodes;

    public Graph() {
        this.nodes = new ArrayList<>();
    }

    public List<GraphNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<GraphNode> nodes) {
        this.nodes = nodes;
    }

    public void addNode(GraphNode node) {
        this.nodes.add(node);
    }

    public GraphNode addNode(int label)
    {
        GraphNode newNode = new GraphNode(label);
        this.nodes.add(newNode);
        return newNode;
    }

    public void addEdge(int label1, int label2) {
        GraphNode node1 = findNode(label1); // Find the first existing node
        GraphNode node2 = findNode(label2); // Find the second existing node

        if (node1 == null) {
            node1 = addNode(label1); // If the node does not exist, add it
        }

        if (node2 == null) {
            node2 = addNode(label2); // If the node does not exist, add it
        }

        // Add the edge by adding each node to the other's adjacency list
        node1.addAdjacentNode(node2);
        node2.addAdjacentNode(node1);
    }


    public void displayGraph()
    {
        for (GraphNode node : nodes) {
            System.out.print("Node " + node.getLabel() + " is connected to: ");
            for (GraphNode adjacent : node.getAdjacentNodes()) {
                System.out.print(adjacent.getLabel() + " ");
            }
            System.out.println();
        }
    }

    public GraphNode findNode(int label)
    {
        for(GraphNode node : nodes)
        {
            if(node.getLabel() == label)
                return node;
        }
        return null;
    }

    public int getSize(){
        return nodes.size();
    }

    public boolean isEdge(int label1, int label2)
    {
        GraphNode n1 = findNode(label1);
        GraphNode n2 = findNode(label2);

        if (n1 == null || n2 == null)
            return false;

        if(n1.getAdjacentNodes().contains(n2))
            return true;
        return false;
    }

}

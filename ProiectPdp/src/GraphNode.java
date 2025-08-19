import java.util.HashSet;
import java.util.Set;

public class GraphNode {

    private int label; //acts like an id for the node
    private Set<GraphNode> adjacentNodes;

    public GraphNode(int label)
    {
        this.label = label;
        this.adjacentNodes = new HashSet<>();
    }

    public int getLabel() {
        return label;
    }

    public void setLabel(int label) {
        this.label = label;
    }

    public Set<GraphNode> getAdjacentNodes() {
        return adjacentNodes;
    }

    public void setAdjacentNodes(Set<GraphNode> adjacentNodes) {
        this.adjacentNodes = adjacentNodes;
    }

    public void addAdjacentNode(GraphNode node) {
        this.adjacentNodes.add(node);
    }

    @Override
    public String toString() {
        return "Graph:" + label;
    }
}

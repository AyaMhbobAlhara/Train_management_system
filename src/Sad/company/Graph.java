package Sad.company;

import java.util.ArrayList;
import java.util.HashMap;

public class Graph {

    HashMap<String, Node> stationMap;
    // Constructor
    public Graph() {
        this.stationMap = new HashMap();
    }
    // add Node
    public void addStation(String name, int code) {
        if (!stationMap.containsKey(name)) {
            Node newNode = new Node(name, code);
            stationMap.put(name, newNode);
        }
    }
   // add edge (neighbor)
    public void addNeighbors(String sourceName, String destName, long distance) {
        Node sourceNode = stationMap.get(sourceName);
        Node destNode = stationMap.get(destName);

        if (sourceNode != null && destNode != null) {
            Edge newEdge = new Edge(destNode, distance);
            sourceNode.neighbors.add(newEdge);
            sourceNode.numOfPath++;
        }
    }
    public ArrayList<Node> getAllNodes() {
            return new ArrayList(stationMap.values());
    }

    public String exportToString() {
        StringBuilder sb = new StringBuilder();

        // المرور على كل المحطات في الشبكة
        for (Node sourceNode : stationMap.values()) {
            // إذا كانت المحطة تملك مسارات تخرج منها
            if (!sourceNode.neighbors.isEmpty()) {
                sb.append(sourceNode.name).append(" -> ");

                // تجميع الجيران في سطر واحد
                for (int i = 0; i < sourceNode.neighbors.size(); i++) {
                    Edge edge = sourceNode.neighbors.get(i);
                    sb.append(edge.node.name).append("(").append(edge.distance).append(")");

                    // إضافة فاصلة إذا لم يكن هذا الجار هو الأخير في القائمة
                    if (i < sourceNode.neighbors.size() - 1) {
                        sb.append(", ");
                    }
                }
                sb.append("\n");
            }
        }
        return sb.toString().trim();
    }



}
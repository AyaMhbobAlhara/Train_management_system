package Sad.company;
import java.util.ArrayList;
public class Node {
    String name ;
    int code ;
    int numOfPath;
    ArrayList<Edge> neighbors;

    public Node(String name, int code) {
        this.name = name;
        this.code = code;
        this.numOfPath = 0;
        this.neighbors = new ArrayList();
    }

}
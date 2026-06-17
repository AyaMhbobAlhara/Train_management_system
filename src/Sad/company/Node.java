package Sad.company;
import java.util.ArrayList;
public class Node {
    String name ;
    static int n =1;//عداد لحتى يعطي id بعيدا عن عدد العقد
    int code;
    int numOfPath;
    ArrayList<Edge> neighbors;

    public Node(String name) {
        this.name = name;
        this.code =n;
        n++;
        this.numOfPath = 0;
        this.neighbors = new ArrayList();
    }

}
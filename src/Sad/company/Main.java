package Sad.company;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;

public class Main {

    public static void main(String[] args) {
        Graph trainGraph = new Graph();

        // تغذية البيانات برمجياً عبر التوابع أولاً
        trainGraph.addStation("Damascus");
        trainGraph.addStation("Homs");
        trainGraph.addStation("Daraa");
        trainGraph.addStation("Tartous");
        trainGraph.addStation("Aleppo");
        trainGraph.addStation("latakia");

        trainGraph.addNeighbors("Damascus", "Homs", 120);
        trainGraph.addNeighbors("Damascus", "Daraa", 90);
        trainGraph.addNeighbors("Homs", "Tartous", 95);
        trainGraph.addNeighbors("Homs", "Aleppo", 180);

        // --- الخطوة الأولى: تصدير الداتا النصية إلى ملف ---
        String networkText = trainGraph.exportToString();
        FileWriter writer = null;
        try {
            writer = new FileWriter("exported_network.txt");
            writer.write(networkText);
            System.out.println("saved in 'exported_network.txt'.");
        } catch (IOException e) {
            System.out.println("خطأ بالخطوة الأولى: " + e.getMessage());
        } finally {
            if (writer != null) { try { writer.close(); } catch (IOException e) {} }
        }

        // --- الخطوة الثانية: قراءة ملف التصدير وتوليد ملف الرسم ---
        trainGraph.readGraphAndSaveDrawing("exported_network.txt", "network_tree_drawing.txt");
        String shortest = trainGraph.findShortestPath("Damascus", "latakia");
        System.out.println(shortest);
        Graph myGraph = new Graph();
        TrainManagerGUI gui = new TrainManagerGUI(myGraph);
        gui.setVisible(true);
    }

}

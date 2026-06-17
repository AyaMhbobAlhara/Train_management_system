package Sad.company;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;


public class Graph {

    HashMap<String, Node> stationMap;
    // Constructor
    public Graph() {
        this.stationMap = new HashMap();
    }
    // add Node
    public void addStation(String name) {
        if (!stationMap.containsKey(name)) {
            Node newNode = new Node(name);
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
    // الخطوة الأولى فايل نصيّ
    void  initeFile() {
        String networkText = exportToString(); // الستيرينغ الناتجة
        FileWriter writer = null;
        try {
            writer = new FileWriter("exported_network.txt");
            writer.write(networkText);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        } finally {
            // إغلاق الملف يدوياً بشكل آمن لحماية الذاكرة
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.out.println("❌ خطأ أثناء إغلاق الملف: " + e.getMessage());
                }
            }
        }
    }

    // الخطوة التانية الرسم بفايل
        public void readGraphAndSaveDrawing(String textFile, String drawingFile) {
            BufferedReader reader = null;
            BufferedWriter writer = null;
            StringBuilder sb = new StringBuilder();

            try {
                //  قراءة النص سطر بسطر من ملف التصدير
                reader = new BufferedReader(new FileReader(textFile));
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }

                //  استدعاء تابع الـ Import لتحديث الذاكرة وبناء الكائنات
                importFromString(sb.toString());

                //  فتح ملف المخرجات الجديد لطباعة الرسم الشجري الهيكلي
                writer = new BufferedWriter(new FileWriter(drawingFile));
                writer.write("== Train NetWork Graph Map ==\n\n");

                // المرور على العقد  لطباعتها ورسم مساراتها
                for (Node currentStation : getAllNodes()) {
                    writer.write("[" + currentStation.code + "] " + currentStation.name + "\n");

                   ArrayList<Edge> edgeList = currentStation.neighbors;
                   for (int i = 0; i < edgeList.size(); i++) {
                        Edge edge = edgeList.get(i);

                        // شكل غصن الشجرة (تغيير شكل السهم الأخير لجمالية المخطط)
                        String branchType = (i == edgeList.size() - 1) ? "   └───> " : "   ├───> ";

                        writer.write(branchType + edge.node.name + " (" + edge.distance + " كم)\n");
                    }
                }
                System.out.println("✔ الخطوة الثانية تمت بنجاح: تم قراءة الملف وتوليد الرسم بنجاح.");

            } catch (IOException e) {
                System.out.println("❌ حدث خطأ أثناء التعامل مع الملفات: " + e.getMessage());
            } finally {
                // إغلاق دفق القراءة يدويًا (متوافق مع جافا 6)
                if (reader != null) {
                    try { reader.close(); } catch (IOException ex) { /* تجاهل */ }
                }
                // إغلاق دفق الكتابة يدويًا (متوافق مع جافا 6)
                if (writer != null) {
                    try { writer.close(); } catch (IOException ex) { /* تجاهل */ }
                }
            }
        }


// تابع ايمبورتتتت
    public void importFromString(String textData) {
        if (textData == null || textData.trim().isEmpty()) return;

        //  تقطيع النص إلى أسطر
        String[] lines = textData.split("\n");

        for (String line : lines) {
            if (!line.contains(" -> ")) continue;

            //  فصل السورس عن بقية الوجهات
            String[] parts = line.split(" -> ");
            String srcName = parts[0].trim();

            addStation(srcName);

            //  فصل الوجهات عن بعضها عبر الفاصلة
            String[] destinations = parts[1].split(",");
            for (String dest : destinations) {
                dest = dest.trim();
                int open = dest.indexOf('(');
                int close = dest.indexOf(')');

                if (open != -1 && close != -1) {
                    //  استخراج اسم الوجهة والمسافة
                    String destName = dest.substring(0, open).trim();
                    long distance = Long.parseLong(dest.substring(open + 1, close).trim());

                    // إنشاء محطة الوصول برمز تلقائي إن لم تكن موجودة
                    addStation(destName);
                    addNeighbors(srcName, destName, distance);
                }
            }
        }
    }





}
package Sad.company;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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
                    System.out.println(  e.getMessage());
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
                System.out.println("generate the drawing is done! ");

            } catch (IOException e) {
                System.out.println( e.getMessage());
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
          // الطلب الرابع
          // تابع حساب أقصر طريق باستخدام خوارزمية دايجسترا (Dijkstra) - المتطلب 4
          public String findShortestPath(String startName, String endName) {
              // 1. التحقق من وجود محطتي البداية والنهاية في الغراف
              if (!stationMap.containsKey(startName) || !stationMap.containsKey(endName)) {
                  return "عذراً، محطة البداية أو النهاية غير موجودة في النظام!";
              }

              // 2. جداول تخزين البيانات للخوارزمية
              HashMap<String, Long> distances = new HashMap<String, Long>();
              HashMap<String, String> parentMap = new HashMap<String, String>();
              ArrayList<String> unvisited = new ArrayList<String>();

              // تهيئة الجداول: المسافات كلها ما لا نهاية، والبداية صفر
              for (Node node : stationMap.values()) {
                  distances.put(node.name, Long.MAX_VALUE);
                  unvisited.add(node.name);
              }
              distances.put(startName, 0L);

              // 3. حلقة المعالجة الأساسية للخوارزمية
              while (!unvisited.isEmpty()) {
                  // البحث عن العقدة التي تملك أقل مسافة حالياً في القائمة غير المزارة
                  String currentName = null;
                  long minDistance = Long.MAX_VALUE;

                  for (int i = 0; i < unvisited.size(); i++) {
                      String nodeName = unvisited.get(i);
                      long nodeDist = distances.get(nodeName);
                      if (nodeDist < minDistance) {
                          minDistance = nodeDist;
                          currentName = nodeName;
                      }
                  }

                  // إذا كانت أقل مسافة هي ما لا نهاية، فهذا يعني أن بقية المحطات غير متصلة
                  if (currentName == null || minDistance == Long.MAX_VALUE) {
                      break;
                  }

                  // إذا وصلنا إلى محطة الهدف، يمكننا إيقاف البحث فوراً لكفاءة أعلى
                  if (currentName.equals(endName)) {
                      break;
                  }

                  // إخراج المحطة الحالية من قائمة غير المزارة (تعتبر مزارة الآن)
                  unvisited.remove(currentName);
                  Node currentNode = stationMap.get(currentName);

                  // التحديث والاسترخاء (Relaxation) لجميع جيران المحطة الحالية
                  for (int i = 0; i < currentNode.neighbors.size(); i++) {
                      Edge edge = currentNode.neighbors.get(i);
                      String neighborName = edge.node.name;

                      // حساب المسافة الجديدة للوصول لهذا الجار
                      long newDist = distances.get(currentName) + edge.distance;

                      // إذا كان المسار الجديد أقصر، نقوم بتحديث الجداول
                      if (newDist < distances.get(neighborName)) {
                          distances.put(neighborName, newDist);
                          parentMap.put(neighborName, currentName); // تسجيل الأب لتتبع الطريق
                      }
                  }
              }

              // 4. التحقق من النتيجة النهائية وإعادة بناء المسار النصي
              if (distances.get(endName) == Long.MAX_VALUE) {
                  return "dont found any path between: " + startName + " , " + endName;
              }

              // إعادة تتبع الطريق من النهاية إلى البداية باستخدام جدول الآباء
              ArrayList<String> path = new ArrayList<String>();
              String current = endName;
              while (current != null) {
                  path.add(0, current); // الإضافة في البداية ليعود المسار مرتباً من البداية للنهاية
                  current = parentMap.get(current);
              }

              // بناء النص النهائي المخرج للمستخدم والواجهات لاحقاً
              StringBuilder result = new StringBuilder();
              result.append("the shortest path is: \n");
              for (int i = 0; i < path.size(); i++) {
                  result.append(path.get(i));
                  if (i < path.size() - 1) {
                      result.append(" -> ");
                  }
              }
              result.append("the total distance is: \n ").append(distances.get(endName)).append(" km");

              return result.toString();
          }
 // الطلب الخامس
 public boolean hasCycle() {

     HashMap<Node, Boolean> visited = new HashMap<Node, Boolean>();
     HashMap<Node, Boolean> currentPath = new HashMap<Node, Boolean>();

     for (Node node : getAllNodes()) {

         if (!visited.containsKey(node)) {

             if (dfsCycle(node, visited, currentPath)) {
                 return true;
             }

         }
     }

     return false;
 }
    private boolean dfsCycle(Node current, HashMap<Node, Boolean> visited,HashMap<Node, Boolean> currentPath) {

        visited.put(current, true);
        currentPath.put(current, true);

        for (Edge edge : current.neighbors) {

            Node neighbor = edge.node;

            if (currentPath.containsKey(neighbor)) {
                return true;
            }

            if (!visited.containsKey(neighbor)) {

                if (dfsCycle(neighbor, visited, currentPath)) {
                    return true;
                }
            }
        }

        currentPath.remove(current);

        return false;
    }
// الطلببب السادس
    public ArrayList<Node> getStationsSortedByConnections() {
        // . أخذ نسخة من كل المحطات الحالية في الشبكة كقائمة
        ArrayList<Node> sortedList = getAllNodes();

        // 2. استخدام Collections.sort لترتيب القائمة يدوياً بما يتوافق مع جافا 6
        Collections.sort(sortedList, new Comparator<Node>() {
            @Override
            public int compare(Node n1, Node n2) {
                // الترتيب التنازلي: نطرح عدد مسارات العقدة الثانية من الأولى
                // لكي تظهر المحطة ذات الاتصالات الأكثر في بداية القائمة
                return Integer.compare(n2.numOfPath, n1.numOfPath);

            }
        });

        return sortedList;
    }



}
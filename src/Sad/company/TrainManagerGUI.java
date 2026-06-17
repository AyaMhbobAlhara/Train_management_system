package Sad.company;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TrainManagerGUI extends JFrame {
    private Graph graph;

    // عناصر الواجهة الرسومية
    private JTextField txtStationName, txtSrcStation, txtDestStation, txtDistance;
    private JTextArea txtLogArea;
    private JButton btnAddStation, btnAddRoute, btnShowData;

    public TrainManagerGUI(Graph graph) {
        this.graph = graph;

        // إعدادات النافذة الأساسية
        setTitle("نظام إدارة شبكة القطارات 2026 ──> المتطلب 7");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // وضع النافذة في منتصف الشاشة
        setLayout(new BorderLayout(10, 10));

        // 1. لوحة إدارة المحطات (إدخال)
        JPanel stationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        stationPanel.setBorder(BorderFactory.createTitledBorder("إدارة المحطات"));

        txtStationName = new JTextField(12);
        btnAddStation = new JButton("إضافة محطة");

        stationPanel.add(btnAddStation);
        stationPanel.add(txtStationName);
        stationPanel.add(new JLabel("اسم المحطة:"));

        // 2. لوحة إدارة والتحكم بالمسارات (إدخال وتعديل)
        JPanel routePanel = new JPanel(new GridLayout(2, 4, 5, 5));
        routePanel.setBorder(BorderFactory.createTitledBorder("إدارة المسارات والاتصالات"));

        txtSrcStation = new JTextField();
        txtDestStation = new JTextField();
        txtDistance = new JTextField();
        btnAddRoute = new JButton("إضافة/تعديل المسار");

        routePanel.add(btnAddRoute);
        routePanel.add(txtDistance);
        routePanel.add(txtDestStation);
        routePanel.add(txtSrcStation);

        routePanel.add(new JLabel("")); // فراغ للتنسيق
        routePanel.add(new JLabel("المسافة (كم):", SwingConstants.CENTER));
        routePanel.add(new JLabel("إلى محطة:", SwingConstants.CENTER));
        routePanel.add(new JLabel("من محطة:", SwingConstants.CENTER));

        // تجميع لوحات الإدخال في الأعلى
        JPanel topContainer = new JPanel(new GridLayout(2, 1, 5, 5));
        topContainer.add(stationPanel);
        topContainer.add(routePanel);
        add(topContainer, BorderLayout.NORTH);

        // 3. منطقة عرض المخرجات النصية وحالة الشبكة (JTextArea)
        txtLogArea = new JTextArea();
        txtLogArea.setEditable(false);
        txtLogArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(txtLogArea), BorderLayout.CENTER);

        // لوحة التحكم السفلية للعرض والتحديث
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnShowData = new JButton("تحديث وعرض حالة الشبكة الحالية (Export)");
        bottomPanel.add(btnShowData);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- ربط الأحداث والأزرار برمجياً بالخلفية الخوارزمية للـ Graph ---

        // حدث زر إضافة محطة
        btnAddStation.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtStationName.getText().trim();
                if (!name.isEmpty()) {
                    graph.addStation(name);
                    updateLog("✔ تم إضافة المحطة بنجاح: " + name);
                    txtStationName.setText(""); // تفريغ الحقل
                } else {
                    JOptionPane.showMessageDialog(null, "يرجى كتابة اسم المحطة أولاً!", "تنبيه", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // حدث زر إضافة/تعديل مسار
        btnAddRoute.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String src = txtSrcStation.getText().trim();
                String dest = txtDestStation.getText().trim();
                String distStr = txtDistance.getText().trim();

                if (src.isEmpty() || dest.isEmpty() || distStr.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "يرجى ملء كافة حقول المسار!", "خطأ مدخلات", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    long distance = Long.parseLong(distStr);
                    // فحص وجود المحطات أولاً للتوجيه الصحيح
                    if (!graph.stationMap.containsKey(src) || !graph.stationMap.containsKey(dest)) {
                        JOptionPane.showMessageDialog(null, "تأكد من وجود المحطتين في النظام أولاً قبل ربطهما!", "المحطة غير موجودة", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    graph.addNeighbors(src, dest, distance);
                    updateLog("✔ تم ربط المسار بنجاح من " + src + " إلى " + dest + " بمساحة " + distance + " كم.");
                    txtSrcStation.setText("");
                    txtDestStation.setText("");
                    txtDistance.setText("");

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "يرجى إدخال رقم صالح للمسافة!", "خطأ في النوع", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // حدث عرض الداتا وتحديث شاشة العرض عبر دالة الـ export النصية التي كتبتها
        btnShowData.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String currentGraphState = graph.exportToString();
                if (currentGraphState.isEmpty()) {
                    txtLogArea.setText("الشبكة فارغة حالياً. قم بإضافة محطات ومسارات لتظهر هنا.");
                } else {
                    txtLogArea.setText("=== حالة شبكة القطارات الحالية (صيغة التصدير النصي) ===\n\n" + currentGraphState);
                }
            }
        });
    }

    private void updateLog(String message) {
        txtLogArea.append(message + "\n");
    }
}

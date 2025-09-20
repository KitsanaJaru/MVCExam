package view;

import controller.EnrollmentController;
import model.Student;
import model.Subject;
import model.Enrollment;
import model.auth.AuthManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

public class StudentProfileView extends JFrame {
    private final EnrollmentController controller = new EnrollmentController();
    private final String returnSid;
    private JLabel lblId, lblName, lblBirth, lblSchool, lblEmail;
    private JTable table;
    private JComboBox<String> cbStatus;
    private JButton btnUpdate, btnBack;

    public StudentProfileView(String returnSid){
        super("ประวัตินักเรียน");
        this.returnSid = returnSid;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(780, 520);
        setLocationRelativeTo(null);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnBack = new JButton("← กลับไปหน้าลงทะเบียน");
        btnBack.addActionListener(e -> {
            new EnrollmentView(returnSid).setVisible(true);
            dispose();
        });
        toolbar.add(btnBack);

        JPanel info = new JPanel(new GridLayout(0,2,8,6));
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "ข้อมูลนักเรียน",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Tahoma", Font.PLAIN, 14)
        );
        info.setBorder(tb);

        lblId = new JLabel();    lblName = new JLabel();
        lblBirth = new JLabel(); lblSchool = new JLabel(); lblEmail = new JLabel();
        info.add(new JLabel("รหัสนักเรียน:")); info.add(lblId);
        info.add(new JLabel("ชื่อ:"));          info.add(lblName);
        info.add(new JLabel("วันเกิด:"));       info.add(lblBirth);
        info.add(new JLabel("โรงเรียน:"));      info.add(lblSchool);
        info.add(new JLabel("อีเมล:"));         info.add(lblEmail);

        // ----- Table: รายวิชาที่ลง -----
        String[] cols = {"รหัสวิชา","ชื่อวิชา","สถานะ","เวลาที่ลงทะเบียน"};
        DefaultTableModel m = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        table = new JTable(m);
        JScrollPane sp = new JScrollPane(table);

        // ----- Admin panel: เปลี่ยนสถานะผ่าน/ดรอป -----
        JPanel admin = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        admin.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        cbStatus = new JComboBox<>(new String[]{"passed","dropped"});
        btnUpdate = new JButton("บันทึกสถานะ (Admin)");
        admin.add(new JLabel("เปลี่ยนเป็น:"));
        admin.add(cbStatus);
        admin.add(btnUpdate);

        if (!AuthManager.isAdmin()) admin.setVisible(false);

        btnUpdate.addActionListener(e -> doUpdate());

        // ----- Layout: toolbar + info (เฉพาะด้านบน) -----
        JPanel north = new JPanel(new BorderLayout());
        north.add(toolbar, BorderLayout.NORTH);
        north.add(info, BorderLayout.CENTER);

        setLayout(new BorderLayout(8,8));
        add(north, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(admin, BorderLayout.SOUTH);
    }

    public void showFor(String studentId){
        var st = controller.findStudent(studentId);
        if (st.isEmpty()){
            JOptionPane.showMessageDialog(this, "ไม่พบนักเรียน: " + studentId);
            return;
        }
        Student s = st.get();
        lblId.setText(s.studentId);
        lblName.setText(s.fullName());
        lblBirth.setText(s.birthdate);
        lblSchool.setText(s.currentSchool);
        lblEmail.setText(s.email);

        DefaultTableModel m = (DefaultTableModel) table.getModel();
        m.setRowCount(0);

        List<Enrollment> es = controller.enrollmentsOf(studentId);
        Map<String, Subject> byId = new HashMap<>();
        for (Subject sub : controller.allSubjects()) byId.put(sub.subjectId, sub);

        for (Enrollment e : es){
            Subject sub = byId.get(e.subjectId);
            String name = (sub==null) ? "-" : sub.name;
            m.addRow(new Object[]{ e.subjectId, name, e.status, e.enrolledAt });
        }

        setVisible(true);
    }

    private void doUpdate(){
        int row = table.getSelectedRow();
        if (row == -1){ JOptionPane.showMessageDialog(this,"เลือกแถวในตารางก่อน"); return; }
        String sid = lblId.getText();
        String subjectId = table.getValueAt(row, 0).toString();
        String newStatus = cbStatus.getSelectedItem().toString();

        EnrollmentController.Result r = controller.updateStatus(sid, subjectId, newStatus);
        JOptionPane.showMessageDialog(this, r.message);
        if (r.ok) table.setValueAt(newStatus, row, 2);
    }
}

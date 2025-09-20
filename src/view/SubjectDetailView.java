package view;

import controller.EnrollmentController;
import model.Subject;

import javax.swing.*; import java.awt.*; import java.util.Optional;

public class SubjectDetailView extends JFrame {
    public SubjectDetailView(Subject s){
        super("รายละเอียดวิชา"); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520,360); setLocationRelativeTo(null);
        var p = new JPanel(new GridLayout(0,2,8,8));
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        p.add(new JLabel("รหัสวิชา:")); p.add(new JLabel(s.subjectId));
        p.add(new JLabel("ชื่อวิชา:")); p.add(new JLabel(s.name));
        p.add(new JLabel("หน่วยกิต:")); p.add(new JLabel(String.valueOf(s.credits)));
        p.add(new JLabel("อาจารย์ผู้สอน:")); p.add(new JLabel(s.teacher));
        p.add(new JLabel("วิชาบังคับก่อน:")); p.add(new JLabel(s.prereqId==null||s.prereqId.isBlank()? "-" : s.prereqId));
        p.add(new JLabel("จำนวนรับสูงสุด:")); p.add(new JLabel(s.maxCapacity == -1 ? "ไม่จำกัด" : String.valueOf(s.maxCapacity)));
        p.add(new JLabel("ลงทะเบียนแล้ว:")); p.add(new JLabel(String.valueOf(s.currentEnrolled)));
        p.add(new JLabel("สถานะ:")); p.add(new JLabel(s.isFull()? "เต็มแล้ว" : "ยังว่าง"));
        add(p);
    }
    public static void showFor(String subjectId){
        var controller = new EnrollmentController();
        Optional<Subject> s = controller.findSubject(subjectId);
        if (s.isEmpty()){ JOptionPane.showMessageDialog(null,"ไม่พบรายวิชา: "+subjectId); return; }
        new SubjectDetailView(s.get()).setVisible(true);
    }
}

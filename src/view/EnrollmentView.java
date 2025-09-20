package view;

import controller.EnrollmentController;
import model.Subject;
import model.Enrollment;
import model.auth.AuthManager;
import model.auth.AuthUser;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

class DigitsMaxLenFilter extends DocumentFilter {
    private final int maxLen;
    public DigitsMaxLenFilter(int maxLen) { this.maxLen = maxLen; }

    @Override public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
            throws BadLocationException {
        if (text == null) return;
        if (!text.chars().allMatch(Character::isDigit)) return;
        if (fb.getDocument().getLength() + text.length() <= maxLen)
            super.insertString(fb, offset, text, attr);
    }
    @Override public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        if (text != null && !text.chars().allMatch(Character::isDigit)) return;
        int cur = fb.getDocument().getLength();
        int newLen = cur - length + (text == null ? 0 : text.length());
        if (newLen <= maxLen) super.replace(fb, offset, length, text, attrs);
    }
}

public class EnrollmentView extends JFrame {
    private final EnrollmentController controller = new EnrollmentController();
    private JTextField txtStudentId;
    private JTable table;
    private JButton btnLoad, btnEnroll, btnDetail, btnProfile;
    private JLabel lblRole;

    public EnrollmentView(String presetSid){
        super("หน้าลงทะเบียนเรียน");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900,520);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Student ID:"));
        txtStudentId = new JTextField(12);
        btnLoad = new JButton("โหลดรายวิชาที่ยังไม่ได้ลงทะเบียน");
        lblRole = new JLabel();
        top.add(txtStudentId);
        top.add(btnLoad);
        top.add(lblRole);

        String[] cols = {"รหัสวิชา","ชื่อวิชา","หน่วยกิต","อาจารย์","วิชาบังคับก่อน","รับสูงสุด","ลงทะเบียนแล้ว","สถานะ"};
        DefaultTableModel model = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);

        btnDetail = new JButton("ดูรายละเอียดวิชา");
        btnEnroll = new JButton("ยืนยันลงทะเบียน");
        btnProfile = new JButton("ดูประวัตินักเรียน");
        JPanel bottom = new JPanel(new BorderLayout());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(btnProfile);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(btnDetail);
        right.add(btnEnroll);

        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> load());
        btnDetail.addActionListener(e -> openDetail());
        btnEnroll.addActionListener(e -> doEnroll());
        btnProfile.addActionListener(e -> openProfile());
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override public void valueChanged(ListSelectionEvent e) { updateEnrollButtonState(); }
        });

        AuthUser cu = AuthManager.current();
        if (cu != null) {
            if (AuthManager.isStudent()) {
                txtStudentId.setText(cu.studentId);
                txtStudentId.setEditable(false);
                lblRole.setText(" (Student: " + cu.studentId + ")");
                btnLoad.setVisible(false);
                SwingUtilities.invokeLater(this::load);
            } else if (AuthManager.isAdmin()) {
                lblRole.setText(" (Admin)");
                ((AbstractDocument) txtStudentId.getDocument())
                    .setDocumentFilter(new DigitsMaxLenFilter(8));
                if (presetSid != null && !presetSid.isBlank()) {
                    txtStudentId.setText(presetSid);
                    SwingUtilities.invokeLater(this::load);
                } else {
                    txtStudentId.requestFocusInWindow();
                }
            }
        }
    }

    private boolean isValidIdFormat(String sid){ return sid != null && sid.matches("^\\d{8}$"); }

    private void load(){
        String sid = txtStudentId.getText().trim();
        if (!isValidIdFormat(sid)) {
            JOptionPane.showMessageDialog(this, "Student ID ต้องเป็นตัวเลข 8 หลัก");
            ((DefaultTableModel) table.getModel()).setRowCount(0);
            updateEnrollButtonState();
            return;
        }
        if (controller.findStudent(sid).isEmpty()) {
            JOptionPane.showMessageDialog(this, "ไม่พบนักเรียนรหัส: " + sid);
            ((DefaultTableModel) table.getModel()).setRowCount(0);
            updateEnrollButtonState();
            return;
        }

        Set<String> taken = controller.allEnrollments().stream()
                .filter(e -> sid.equals(e.studentId))
                .map(e -> e.subjectId)
                .collect(Collectors.toSet());

        List<Enrollment> allEnrs = controller.allEnrollments();
        DefaultTableModel m = (DefaultTableModel) table.getModel();
        m.setRowCount(0);

        for (Subject s : controller.allSubjects()) {
            if (taken.contains(s.subjectId)) continue;

            String prereqText = (s.prereqId == null || s.prereqId.isBlank()) ? "-" : s.prereqId;
            String maxText = (s.maxCapacity == -1) ? "ไม่จำกัด" : String.valueOf(s.maxCapacity);

            boolean isFull = (s.maxCapacity != -1) && (s.currentEnrolled >= s.maxCapacity);
            boolean prereqPassed = true;
            if (s.prereqId != null && !s.prereqId.isBlank()) {
                prereqPassed = allEnrs.stream().anyMatch(e ->
                        sid.equals(e.studentId) &&
                        s.prereqId.equals(e.subjectId) &&
                        "passed".equalsIgnoreCase(e.status));
            }
            String status;
            if (isFull) status = "เต็มแล้ว";
            else if (!prereqPassed) status = "ยังไม่ผ่านวิชาบังคับก่อน";
            else status = "ลงได้";

            m.addRow(new Object[]{
                    s.subjectId, s.name, s.credits, s.teacher, prereqText,
                    maxText, s.currentEnrolled, status
            });
        }

        if (m.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "ไม่มีวิชาที่แสดงได้");
        }
        updateEnrollButtonState();
    }

    private void updateEnrollButtonState() {
        int r = table.getSelectedRow();
        if (r == -1) { 
            btnEnroll.setEnabled(false); 
            return; 
        }
        String status = table.getValueAt(r, 7).toString();
        btnEnroll.setEnabled("ลงได้".equals(status));
    }

    private void openDetail(){
        int row = table.getSelectedRow();
        if (row == -1){ 
            JOptionPane.showMessageDialog(this,"กรุณาเลือกวิชา"); 
            return; 
        }
        String subjectId = table.getValueAt(row, 0).toString();
        SubjectDetailView.showFor(subjectId);
    }

    private void openProfile(){
        String sid = AuthManager.isStudent() && AuthManager.current()!=null
                 ? AuthManager.current().studentId
                 : txtStudentId.getText().trim();

            if (!isValidIdFormat(sid)) {
                JOptionPane.showMessageDialog(this, "Student ID ต้องเป็นตัวเลข 8 หลัก");
                return;
            }
            if (controller.findStudent(sid).isEmpty()) {
                JOptionPane.showMessageDialog(this, "ไม่พบนักเรียนรหัส: " + sid);
                return;
            }


        StudentProfileView v = new StudentProfileView(sid);
        v.showFor(sid);
        dispose();
    }

    private void doEnroll(){
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "กรุณาเลือกวิชา");
            return;
        }

        String status = table.getValueAt(row, 7).toString();
        if (!"ลงได้".equals(status)) {
            JOptionPane.showMessageDialog(this, "วิชานี้ไม่สามารถลงทะเบียนได้ (" + status + ")");
            return;
        }

        String sid;
        if (AuthManager.isStudent() && AuthManager.current() != null) {
            sid = AuthManager.current().studentId;
        } else {
            sid = txtStudentId.getText().trim();
            if (!isValidIdFormat(sid)) {
                JOptionPane.showMessageDialog(this, "Student ID ต้องเป็นตัวเลข 8 หลัก");
                return;
            }
            if (controller.findStudent(sid).isEmpty()) {
                JOptionPane.showMessageDialog(this, "ไม่พบนักเรียนรหัส: " + sid);
                return;
            }
        }

        String subjectId = table.getValueAt(row, 0).toString();
        EnrollmentController.Result r = controller.enroll(sid, subjectId);
        if (r.ok) {
            JOptionPane.showMessageDialog(this, r.message);
            StudentProfileView profile = new StudentProfileView(sid);
            profile.showFor(sid);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, r.message);
        }
    }
}

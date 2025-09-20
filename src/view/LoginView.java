package view;

import model.auth.AuthManager;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {
    public LoginView(){
        super("Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(360,160); setLocationRelativeTo(null);

        var u = new JTextField(12);
        var p = new JPasswordField(12);
        var btn = new JButton("เข้าสู่ระบบ");

        var panel = new JPanel(new GridLayout(0,2,8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        panel.add(new JLabel("Username:")); panel.add(u);
        panel.add(new JLabel("Password:")); panel.add(p);
        panel.add(new JLabel()); panel.add(btn);

        btn.addActionListener(e -> {
            if (AuthManager.login(u.getText().trim(), new String(p.getPassword()))) {
                dispose();
                new EnrollmentView(null).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,"เข้าสู่ระบบไม่สำเร็จ");
            }
        });

        add(panel);
    }
}

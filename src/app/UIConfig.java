package app;

import javax.swing.*;
import java.awt.*;

public class UIConfig {
    public static void init() {
        Font f = new Font("Tahoma", Font.PLAIN, 14);
        UIManager.put("Label.font", f);
        UIManager.put("Button.font", f);
        UIManager.put("Table.font", f);
        UIManager.put("TableHeader.font", f);
        UIManager.put("TextField.font", f);
        UIManager.put("ComboBox.font", f);
        UIManager.put("OptionPane.messageFont", f);
        UIManager.put("OptionPane.buttonFont", f);
    }
}
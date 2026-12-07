package view;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

/** Panel Dashboard (kosong, siap diisi). */
public class DashboardPanel extends JPanel {

    public DashboardPanel() {
        setLayout(new MigLayout("insets 24, fill"));
        setBackground(new Color(0xF1F5F9));
    }
}
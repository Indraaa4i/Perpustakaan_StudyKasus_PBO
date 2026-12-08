package view.menu;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.MenuItem;
import net.miginfocom.swing.MigLayout;

public class PanelMenuItem extends JPanel {
    private static final Color SIDEBAR_BG = new Color(27, 36, 48);
    private static final Color HOVER_BG = new Color(39, 51, 68);
    private static final Color ACTIVE_BG = new Color(46, 64, 87);
    private static final Color TEXT_MAIN = new Color(236, 240, 245);
    private static final Color TEXT_SUB = new Color(185, 198, 214);

    private final MenuItem menuItem;
    private boolean active = false;

    public PanelMenuItem(MenuItem menuItem, boolean isSubMenu, Runnable onClickCallback) {
        this.menuItem = menuItem;

        int leftInset = isSubMenu ? 34 : 18;
        setLayout(new MigLayout("insets 10 " + leftInset + " 10 16, fillx", "[grow][]"));
        setBackground(SIDEBAR_BG);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblTitle = new JLabel(isSubMenu ? "•  " + menuItem.getTitle() : menuItem.getTitle());
        lblTitle.setForeground(isSubMenu ? TEXT_SUB : TEXT_MAIN);
        lblTitle.setFont(new Font("SansSerif", isSubMenu ? Font.PLAIN : Font.BOLD, isSubMenu ? 13 : 14));
        add(lblTitle, "growx");

        if (menuItem.hasSubMenus()) {
            JLabel lblArrow = new JLabel(menuItem.isExpanded() ? "▾" : "▸");
            lblArrow.setForeground(TEXT_SUB);
            add(lblArrow);
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!active) setBackground(HOVER_BG);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!active) setBackground(SIDEBAR_BG);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (onClickCallback != null) onClickCallback.run();
                if (menuItem.getAction() != null) menuItem.getAction().actionPerformed(null);
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setBackground(active ? ACTIVE_BG : SIDEBAR_BG);
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }
}
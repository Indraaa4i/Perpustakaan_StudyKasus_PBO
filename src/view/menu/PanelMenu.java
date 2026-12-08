package view.menu;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.MenuItem;
import net.miginfocom.swing.MigLayout;

public class PanelMenu extends JPanel {
    private static final Color SIDEBAR_BG = new Color(27, 36, 48);
    private final List<MenuItem> rootMenus = new ArrayList<>();
    private final List<PanelMenuItem> renderedItems = new ArrayList<>();
    private final JPanel menuContainer = new JPanel(new MigLayout("wrap 1, insets 8 0 8 0, fillx, gapy 2", "[grow]"));
    private String activeCardName = "";

    public PanelMenu() {
        setLayout(new MigLayout("wrap 1, insets 0, fillx", "[grow]", "[][grow]"));
        setBackground(SIDEBAR_BG);

        JPanel brandPanel = new JPanel(new MigLayout("insets 18 18 18 18, fillx", "[grow]"));
        brandPanel.setBackground(SIDEBAR_BG);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(42, 54, 70)));

        JLabel lblApp = new JLabel("PERPUSTAKAAN KWITANG");
        lblApp.setForeground(Color.WHITE);
        lblApp.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel lblSub = new JLabel("Kawasan Kwitang");
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        brandPanel.add(lblApp, "wrap");
        brandPanel.add(lblSub);

        menuContainer.setBackground(SIDEBAR_BG);

        add(brandPanel, "growx");
        add(menuContainer, "growx, top");
    }

    public void addMenu(MenuItem item) {
        rootMenus.add(item);
        renderMenus();
    }

    public void setActiveMenu(String cardName) {
        this.activeCardName = cardName;
        for (PanelMenuItem pItem : renderedItems) {
            boolean isMatch = cardName != null && cardName.equals(pItem.getMenuItem().getCardName());
            pItem.setActive(isMatch);
        }
    }

    private void renderMenus() {
        menuContainer.removeAll();
        renderedItems.clear();

        for (MenuItem parent : rootMenus) {
            PanelMenuItem parentPanel = new PanelMenuItem(parent, false, () -> {
                if (parent.hasSubMenus()) {
                    parent.setExpanded(!parent.isExpanded());
                    renderMenus();
                } else if (parent.getCardName() != null) {
                    setActiveMenu(parent.getCardName());
                }
            });
            if (activeCardName.equals(parent.getCardName())) {
                parentPanel.setActive(true);
            }
            renderedItems.add(parentPanel);
            menuContainer.add(parentPanel, "growx");

            if (parent.hasSubMenus() && parent.isExpanded()) {
                for (MenuItem sub : parent.getSubMenus()) {
                    PanelMenuItem subPanel = new PanelMenuItem(sub, true, () -> {
                        if (sub.getCardName() != null) {
                            setActiveMenu(sub.getCardName());
                        }
                    });
                    if (activeCardName.equals(sub.getCardName())) {
                        subPanel.setActive(true);
                    }
                    renderedItems.add(subPanel);
                    menuContainer.add(subPanel, "growx");
                }
            }
        }

        menuContainer.revalidate();
        menuContainer.repaint();
    }
}
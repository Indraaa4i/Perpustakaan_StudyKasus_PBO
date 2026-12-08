package model;

import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class MenuItem {
    private final String title;
    private final String cardName;
    private final ActionListener action;
    private final List<MenuItem> subMenus = new ArrayList<>();
    private boolean expanded = true;

    public MenuItem(String title, String cardName, ActionListener action, MenuItem... subMenus) {
        this.title = title;
        this.cardName = cardName;
        this.action = action;
        for (MenuItem item : subMenus) {
            this.subMenus.add(item);
        }
    }

    public String getTitle() { return title; }
    public String getCardName() { return cardName; }
    public ActionListener getAction() { return action; }
    public List<MenuItem> getSubMenus() { return subMenus; }
    public boolean hasSubMenus() { return !subMenus.isEmpty(); }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
}
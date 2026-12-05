package ui;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.Component;
import java.awt.Container;
import java.awt.KeyboardFocusManager;
import java.awt.KeyEventDispatcher;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public final class UIShortcutManager {
    private UIShortcutManager() {}

    public static KeyEventDispatcher install(JFrame owner, Supplier<JComponent> activePage,
            Supplier<String> activeNavigation, Runnable openHelp, Runnable refreshFallback) {
        KeyEventDispatcher dispatcher = event -> {
            if (event.getID() != KeyEvent.KEY_PRESSED) return false;
            Window activeWindow = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
            if (activeWindow == null || !ownedBy(activeWindow, owner)) return false;

            int key = event.getKeyCode();
            boolean control = event.isControlDown();
            if (activeWindow instanceof JDialog dialog) {
                if (key == KeyEvent.VK_ESCAPE) return clickDialogButton(dialog, false);
                if (key == KeyEvent.VK_ENTER && control) return clickDialogButton(dialog, true);
                return false;
            }
            if (activeWindow != owner) return false;

            if (key == KeyEvent.VK_F1) {
                openHelp.run();
                return true;
            }

            JComponent page = activePage.get();
            if (page == null) return false;
            if (key == KeyEvent.VK_ENTER && !control) {
                Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (focusOwner instanceof JTable table && isDescendantOf(table, page))
                    return openSelectedDetails(page, table);
                if (focusOwner instanceof JTextField field
                        && Boolean.TRUE.equals(field.getClientProperty("CarZone.enterSearch"))) return false;
                if (focusOwner instanceof JTextField field && isSearchField(field) && isDescendantOf(field, page))
                    return searchAndFocusList(page);
            }
            if (key == KeyEvent.VK_F5) {
                if (hasWindowBinding(page, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0))) return false;
                if (!clickButton(page, UIShortcutManager::isRefreshButton)) refreshFallback.run();
                return true;
            }
            if (control && key == KeyEvent.VK_F) return focusSearch(page);
            if (key == KeyEvent.VK_F2 && isCreatePage(activeNavigation.get())
                    && !hasWindowBinding(page, KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0)))
                return clickButton(page, UIShortcutManager::isCreateButton, "F2");
            if (key == KeyEvent.VK_F3 && isEditPage(activeNavigation.get())
                    && !hasWindowBinding(page, KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0)))
                return clickButton(page, UIShortcutManager::isEditButton, "F3");
            return false;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(dispatcher);
        return dispatcher;
    }

    public static void uninstall(KeyEventDispatcher dispatcher) {
        if (dispatcher != null)
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(dispatcher);
    }

    public static void bindEnterToSelectedRow(JTable table, Runnable openDetails) {
        table.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "carZoneOpenSelectedRow");
        table.getActionMap().put("carZoneOpenSelectedRow", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                if (table.getSelectedRow() < 0 && table.getRowCount() > 0)
                    table.setRowSelectionInterval(0, 0);
                if (table.getSelectedRow() >= 0) openDetails.run();
            }
        });
    }

    private static boolean ownedBy(Window window, Window owner) {
        for (Window current = window; current != null; current = current.getOwner()) {
            if (current == owner) return true;
        }
        return false;
    }

    private static boolean focusSearch(JComponent root) {
        List<JTextField> fields = new ArrayList<>();
        collect(root, JTextField.class, fields);
        JTextField fallback = null;
        for (JTextField field : fields) {
            if (!field.isShowing() || !field.isEnabled() || !field.isEditable()) continue;
            if (fallback == null) fallback = field;
            Object placeholder = field.getClientProperty("JTextField.placeholderText");
            if (placeholder != null && placeholder.toString().toLowerCase(Locale.ROOT).contains("tìm")) {
                field.requestFocusInWindow();
                return true;
            }
        }
        if (fallback == null) return false;
        fallback.requestFocusInWindow();
        return true;
    }

    private static boolean searchAndFocusList(JComponent page) {
        if (!clickButton(page, UIShortcutManager::isSearchButton)) return false;
        List<JTable> tables = new ArrayList<>();
        collect(page, JTable.class, tables);
        for (JTable table : tables) {
            if (!table.isShowing()) continue;
            table.requestFocusInWindow();
            return true;
        }
        return true;
    }

    private static boolean openSelectedDetails(JComponent page, JTable table) {
        if (table.getRowCount() == 0) return true;
        if (table.getSelectedRow() < 0) table.setRowSelectionInterval(0, 0);
        return clickButton(page, UIShortcutManager::isDetailButton);
    }

    private static boolean isSearchField(JTextField field) {
        Object placeholder = field.getClientProperty("JTextField.placeholderText");
        if (placeholder == null) return false;
        String hint = placeholder.toString().toLowerCase(Locale.ROOT);
        return hint.contains("tìm") || hint.contains("mã") || hint.contains("biển số");
    }

    private static boolean isSearchButton(String text) {
        return text.equals("tìm kiếm") || text.equals("tìm");
    }

    private static boolean isDetailButton(String text) {
        return text.startsWith("xem chi tiết");
    }

    private static boolean isDescendantOf(Component component, Container ancestor) {
        for (Component current = component; current != null; current = current.getParent()) {
            if (current == ancestor) return true;
        }
        return false;
    }

    private static boolean clickDialogButton(JDialog dialog, boolean save) {
        List<AbstractButton> buttons = new ArrayList<>();
        collect(dialog.getContentPane(), AbstractButton.class, buttons);
        for (AbstractButton button : buttons) {
            if (!button.isShowing() || !button.isEnabled()) continue;
            String text = normalize(button.getText());
            if (save ? isSafeSave(text) : isCancel(text)) {
                button.doClick();
                return true;
            }
        }
        return false;
    }

    private static boolean clickButton(JComponent root, java.util.function.Predicate<String> predicate) {
        return clickButton(root, predicate, null);
    }

    private static boolean clickButton(JComponent root, java.util.function.Predicate<String> predicate, String shortcut) {
        List<AbstractButton> buttons = new ArrayList<>();
        collect(root, AbstractButton.class, buttons);
        for (AbstractButton button : buttons) {
            if (!button.isShowing() || !button.isEnabled() || !predicate.test(normalize(button.getText()))) continue;
            if (shortcut != null) appendShortcutTooltip(button, shortcut);
            button.doClick();
            return true;
        }
        return false;
    }

    private static void appendShortcutTooltip(AbstractButton button, String shortcut) {
        String tooltip = button.getToolTipText();
        if (tooltip == null || !tooltip.contains("Phím tắt:"))
            button.setToolTipText((tooltip == null || tooltip.isBlank() ? "" : tooltip + " · ")
                    + "Phím tắt: " + shortcut);
    }

    private static boolean isRefreshButton(String text) {
        return text.contains("làm mới") || text.contains("tải lại") || text.equals("refresh");
    }

    private static boolean isCreateButton(String text) {
        return text.contains("tạo ") || text.startsWith("thêm") || text.contains("lập phiếu")
                || text.contains("tiếp nhận xe");
    }

    private static boolean isEditButton(String text) {
        return text.equals("sửa") || text.startsWith("sửa ") || text.startsWith("chỉnh sửa")
                || text.equals("cập nhật");
    }

    private static boolean isCancel(String text) {
        return text.equals("đóng") || text.equals("hủy") || text.startsWith("hủy ")
                || text.equals("cancel") || text.equals("thoát");
    }

    private static boolean isSafeSave(String text) {
        if (text.contains("thanh toán") || text.contains("hoàn tiền") || text.contains("xóa")) return false;
        return text.equals("lưu") || text.startsWith("lưu ") || text.contains("xác nhận lập")
                || text.contains("xác nhận bàn giao") || text.equals("xác nhận cập nhật")
                || text.equals("cập nhật");
    }

    private static boolean isCreatePage(String navigation) {
        if (navigation == null || navigation.equals("NAV_DASHBOARD")) return false;
        return navigation.equals("NAV_PHIEU_TIEP_NHAN") || navigation.equals("NAV_DOI_TRA")
                || navigation.equals("NAV_QUAN_LY_DICH_VU") || navigation.equals("NAV_LINH_KIEN_KHO")
                || navigation.equals("NAV_NHAN_VIEN") || navigation.equals("NAV_TAI_KHOAN")
                || navigation.equals("NAV_KHUYEN_MAI");
    }

    private static boolean isEditPage(String navigation) {
        return navigation != null && (navigation.equals("NAV_PHIEU_TIEP_NHAN")
                || navigation.equals("NAV_QUAN_LY_DICH_VU") || navigation.equals("NAV_LINH_KIEN_KHO")
                || navigation.equals("NAV_NHAN_VIEN") || navigation.equals("NAV_TAI_KHOAN")
                || navigation.equals("NAV_KHUYEN_MAI"));
    }

    private static String normalize(String text) {
        return text == null ? "" : text.replaceAll("<[^>]*>", "").trim().toLowerCase(Locale.ROOT);
    }

    private static boolean hasWindowBinding(JComponent root, KeyStroke keyStroke) {
        if (root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(keyStroke) != null) return true;
        for (Component child : root.getComponents()) {
            if (child instanceof JComponent component && hasWindowBinding(component, keyStroke)) return true;
        }
        return false;
    }

    private static <T extends Component> void collect(Container root, Class<T> type, List<T> result) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) result.add(type.cast(child));
            if (child instanceof Container container) collect(container, type, result);
        }
    }
}

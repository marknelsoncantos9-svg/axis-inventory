import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class ModernPopup {
    private static final Color HEADER = new Color(33, 150, 243);
    private static final Color SUCCESS = new Color(56, 142, 60);
    private static final Color WARNING = new Color(255, 143, 0);
    private static final Color ERROR = new Color(211, 47, 47);
    private static final Color TEXT = new Color(33, 33, 33);

    public static void showInfo(Component parent, String title, String message) {
        showDialog(parent, title, message, HEADER, "ℹ️", new String[]{"OK"});
    }

    public static void showSuccess(Component parent, String title, String message) {
        showDialog(parent, title, message, SUCCESS, "✅", new String[]{"OK"});
    }

    public static void showWarning(Component parent, String title, String message) {
        showDialog(parent, title, message, WARNING, "⚠️", new String[]{"OK"});
    }

    public static void showError(Component parent, String title, String message) {
        showDialog(parent, title, message, ERROR, "❌", new String[]{"OK"});
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        int result = showDialog(parent, title, message, WARNING, "⚠️", new String[]{"Yes", "No"});
        return result == 0;
    }

    private static int showDialog(Component parent, String title, String message, Color accent, String iconText, String[] buttons) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        final JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));

        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 245));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            }
        };
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        wrapper.setOpaque(false);

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        content.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(accent);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0, 0, 0, 50)),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel titleLbl = new JLabel(iconText + " " + title);
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.add(titleLbl, BorderLayout.WEST);

        content.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        body.setOpaque(false);

        JLabel msgLabel = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msgLabel.setForeground(TEXT);

        body.add(msgLabel, BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actions.setOpaque(false);

        final int[] selected = {-1};

        for (int i = 0; i < buttons.length; i++) {
            String name = buttons[i];
            JButton btn = new JButton(name);
            btn.setFocusPainted(false);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent.darker(), 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
            ));
            btn.setBackground(Color.WHITE);
            btn.setForeground(accent.darker());

            if (i == 0) {
                btn.setBackground(accent);
                btn.setForeground(Color.WHITE);
            }

            int index = i;
            btn.addActionListener(e -> {
                selected[0] = index;
                dialog.dispose();
            });
            actions.add(btn);
        }

        content.add(actions, BorderLayout.SOUTH);

        wrapper.add(content, BorderLayout.CENTER);
        dialog.setContentPane(wrapper);
        dialog.pack();

        dialog.setSize(Math.max(360, dialog.getWidth()), dialog.getHeight());
        dialog.setLocationRelativeTo(owner);

        dialog.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dialog.dispose();
                }
            }
        });

        dialog.setVisible(true);

        return selected[0];
    }
}

package trainbooking.utils;

import java.awt.*;

public class UITheme {

    // ── Colour Palette ─────────────────────────────────────────────────────────
    public static final Color BG_DARK        = new Color(10,  14,  26);   // deep navy
    public static final Color BG_CARD        = new Color(18,  24,  43);   // card navy
    public static final Color BG_PANEL       = new Color(24,  32,  56);   // panel navy
    public static final Color ACCENT_ORANGE  = new Color(255, 140,  0);   // vivid saffron
    public static final Color ACCENT_TEAL    = new Color( 0,  210, 190);  // teal highlight
    public static final Color TEXT_PRIMARY   = new Color(240, 240, 255);  // near-white
    public static final Color TEXT_SECONDARY = new Color(160, 170, 200);  // muted lavender
    public static final Color TEXT_MUTED     = new Color( 90, 100, 130);
    public static final Color BORDER_COLOR   = new Color( 40,  55,  90);
    public static final Color SUCCESS_GREEN  = new Color( 50, 210, 120);
    public static final Color ERROR_RED      = new Color(240,  70,  70);
    public static final Color WARNING_YELLOW = new Color(255, 200,  50);

    // ── Fonts ──────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.BOLD,  13);

    // ── Button Factory ─────────────────────────────────────────────────────────
    public static StyledButton primaryButton(String text) {
        return new StyledButton(text, ACCENT_ORANGE, BG_DARK, true);
    }

    public static StyledButton secondaryButton(String text) {
        return new StyledButton(text, ACCENT_TEAL, BG_DARK, false);
    }

    public static StyledButton dangerButton(String text) {
        return new StyledButton(text, ERROR_RED, BG_DARK, true);
    }

    // ── Styled Text Field ─────────────────────────────────────────────────────
    public static javax.swing.JTextField styledField(int cols) {
        javax.swing.JTextField f = new javax.swing.JTextField(cols);
        f.setBackground(BG_PANEL);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_ORANGE);
        f.setFont(FONT_BODY);
        f.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER_COLOR, 1),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static javax.swing.JPasswordField styledPasswordField(int cols) {
        javax.swing.JPasswordField f = new javax.swing.JPasswordField(cols);
        f.setBackground(BG_PANEL);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_ORANGE);
        f.setFont(FONT_BODY);
        f.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER_COLOR, 1),
            javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static javax.swing.JLabel label(String text, Font font, Color color) {
        javax.swing.JLabel l = new javax.swing.JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // ── Styled Button (inner class) ────────────────────────────────────────────
    public static class StyledButton extends javax.swing.JButton {
        private final Color baseColor;
        private final boolean filled;

        public StyledButton(String text, Color baseColor, Color bgColor, boolean filled) {
            super(text);
            this.baseColor = baseColor;
            this.filled    = filled;
            setFont(FONT_SUBHEAD);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setOpaque(true);
            applyNormal();

            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e)  { applyHover();  }
                public void mouseExited (java.awt.event.MouseEvent e)  { applyNormal(); }
                public void mousePressed(java.awt.event.MouseEvent e)  { applyPress();  }
                public void mouseReleased(java.awt.event.MouseEvent e) { applyHover();  }
            });
        }

        private void applyNormal() {
            if (filled) {
                setBackground(baseColor);
                setForeground(Color.BLACK);
            } else {
                setBackground(BG_PANEL);
                setForeground(baseColor);
                setBorder(javax.swing.BorderFactory.createLineBorder(baseColor, 1));
                setBorderPainted(true);
            }
        }

        private void applyHover() {
            setBackground(baseColor.brighter());
            setForeground(Color.BLACK);
        }

        private void applyPress() {
            setBackground(baseColor.darker());
        }
    }
}

package util;

import java.awt.Color;
import java.awt.Font;

public final class UIStyle {
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_MEDIUM = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);

    public static final Color LIGHT_BG = new Color(242, 248, 245);
    public static final Color LIGHT_CARD = new Color(252, 254, 253);
    public static final Color LIGHT_TEXT = new Color(24, 35, 31);
    public static final Color LIGHT_MUTED = new Color(110, 130, 120);
    public static final Color LIGHT_PRIMARY = new Color(15, 122, 92);

    public static final Color DARK_BG = new Color(13, 24, 20);
    public static final Color DARK_CARD = new Color(20, 36, 30);
    public static final Color DARK_TEXT = new Color(226, 240, 236);
    public static final Color DARK_MUTED = new Color(150, 170, 162);
    public static final Color DARK_PRIMARY = new Color(26, 166, 126);

    private UIStyle() {}
}

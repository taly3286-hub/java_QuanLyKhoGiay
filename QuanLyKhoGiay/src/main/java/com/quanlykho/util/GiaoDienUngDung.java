package com.quanlykho.util;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.UIManager;

/** Cấu hình giao diện chung để mọi điểm khởi chạy dùng cùng một kiểu hiển thị. */
public final class GiaoDienUngDung {

    private GiaoDienUngDung() { }

    public static void caiDat() {
        try {
            if (!(UIManager.getLookAndFeel() instanceof FlatLightLaf)) {
                UIManager.setLookAndFeel(new FlatLightLaf());
            }

            UIManager.put("defaultFont", new Font("Dialog", Font.PLAIN, 14));
            UIManager.put("Component.accentColor", new Color(139, 190, 147));
            UIManager.put("Component.focusColor", new Color(184, 218, 188));
            UIManager.put("Button.background", new Color(207, 230, 211));
            UIManager.put("Button.foreground", new Color(55, 92, 68));
            UIManager.put("Button.arc", 12);
            UIManager.put("Button.margin", new Insets(7, 14, 7, 14));
            UIManager.put("Button.hoverBackground", new Color(190, 219, 195));
            UIManager.put("Button.pressedBackground", new Color(171, 205, 177));
            UIManager.put("Button.borderColor", new Color(190, 217, 195));
            UIManager.put("Button.focusedBorderColor", new Color(139, 190, 147));
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("Panel.background", new Color(245, 250, 245));
            UIManager.put("Table.rowHeight", 32);
            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.alternateRowColor", new Color(246, 250, 246));
            UIManager.put("Table.selectionBackground", new Color(220, 239, 223));
            UIManager.put("Table.selectionForeground", new Color(42, 76, 53));
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", true);
            UIManager.put("Table.intercellSpacing", new Dimension(1, 1));
            UIManager.put("Table.gridColor", new Color(216, 222, 218));
            UIManager.put("TableHeader.background", new Color(235, 245, 236));
            UIManager.put("TableHeader.foreground", new Color(55, 92, 68));
        } catch (Exception e) {
            System.err.println("Không thể bật giao diện FlatLaf: " + e.getMessage());
        }
    }

    /** Giữ trạng thái rê chuột và nhấn của nút xóa trong sắc đỏ nhạt. */
    public static void caiDatNutXoa(javax.swing.JButton button) {
        button.putClientProperty(FlatClientProperties.STYLE,
                "hoverBackground: #F5D8D4; pressedBackground: #EEC4BF;");
    }
}

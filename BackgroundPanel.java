package ems;

import javax.swing.*;
import java.awt.*;

public class BackgroundPanel extends JPanel {

    private Image bg;

    public BackgroundPanel() {
        try {
            // Updated path logic to be more flexible
            java.net.URL url = getClass().getResource("/ems/images/ev.jpg");
            if (url != null) {
                bg = new ImageIcon(url).getImage();
            }
        } catch (Exception e) {
            System.err.println("Background image could not be loaded.");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // 1. Professional Rendering Hints (Prevents pixelation)
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (bg != null) {
            // 2. High-quality scaling to fit full screen
            g2d.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            
            // 3. Modern Touch: Subtle Dark Overlay
            // This makes the UI components (Buttons/Labels) stand out more
            g2d.setColor(new Color(0, 0, 0, 80)); // Black with 80/255 transparency
            g2d.fillRect(0, 0, getWidth(), getHeight());
        } else {
            // Fallback: Professional Gradient if image is missing
            GradientPaint gp = new GradientPaint(0, 0, new Color(44, 62, 80), 
                                                0, getHeight(), new Color(76, 161, 175));
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
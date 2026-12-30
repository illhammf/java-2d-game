package game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// ClockBadge: tampilan waktu di atas kanvas, yaitu jam kecil di tengah atas dan
// angka raksasa yang muncul selama sepuluh detik terakhir
public class ClockBadge {

    private static final int WIDTH_PX = 132;
    private static final int HEIGHT_PX = 52;
    private static final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    private static final Font BIG_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 150);
    private static final int BIG_CENTER_Y = 190; // di atas tengah layar, supaya tidak menutupi pemain

    private final Clock clock;

    public ClockBadge(Clock clock) {
        this.clock = clock;
    }

    public Rectangle getArea() {
        return new Rectangle((GamePanel.WIDTH_PX - WIDTH_PX) / 2, 8, WIDTH_PX, HEIGHT_PX);
    }

    public void draw(Graphics2D g2) {
        Rectangle area = getArea();
        g2.setColor(Theme.BOX);
        g2.fillRoundRect(area.x, area.y, area.width, area.height, 24, 24);
        g2.setColor(clock.getColor());
        g2.drawRoundRect(area.x, area.y, area.width - 1, area.height - 1, 24, 24);

        Graphics2D icon = (Graphics2D) g2.create();
        icon.translate(area.x + 8, area.y + 3);
        clock.draw(icon);
        icon.dispose();

        g2.setFont(FONT);
        g2.setColor(Theme.TEXT);
        g2.drawString(Clock.format(clock.getSecondsLeft()), area.x + 64, area.y + 36);
    }

    // Setiap angka muncul besar, lalu mengecil sambil memudar sampai angka berikutnya datang: 10, 9, 8, ...
    public void drawCountdown(Graphics2D g2) {
        if (!clock.isPanicking() || clock.isTimeUp()) {
            return;
        }
        double progress = clock.getSecondProgress();
        int alpha = (int) (210 * (1 - progress));
        String text = String.valueOf(clock.getSecondsLeft());

        Graphics2D local = (Graphics2D) g2.create();
        local.translate(GamePanel.WIDTH_PX / 2, BIG_CENTER_Y);
        local.scale(1.3 - 0.6 * progress, 1.3 - 0.6 * progress);
        local.setFont(BIG_FONT);
        int x = -local.getFontMetrics().stringWidth(text) / 2; // titik (0, 0) sekarang berada di tengah angka
        int y = local.getFontMetrics().getAscent() / 3;
        local.setColor(new Color(0, 0, 0, alpha / 2));
        local.drawString(text, x + 5, y + 6);
        local.setColor(new Color(255, 95, 80, alpha));
        local.drawString(text, x, y);
        local.dispose();
    }
}

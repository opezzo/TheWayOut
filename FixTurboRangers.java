import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import javax.imageio.ImageIO;

public class FixTurboRangers {
    public static void shiftSpriteRight(File file, int shiftX) throws Exception {
        if (!file.exists()) return;
        BufferedImage src = ImageIO.read(file);
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, w, h);
        g.setComposite(AlphaComposite.SrcOver);

        // Draw shifted right, and fill in the back of the helmet (left side) by mirroring/expanding edge pixels or shifting
        g.drawImage(src, shiftX, 0, null);

        // If shifting right, fill any newly exposed pixels on the left edge (e.g. back of helmet)
        // by sampling adjacent pixels from the original unclipped helmet outline
        for (int y = 35; y < 140; y++) {
            // Find first non-transparent pixel in original src at this y
            int firstX = -1;
            for (int x = 0; x < w; x++) {
                if (((src.getRGB(x, y) >> 24) & 0xFF) > 10) {
                    firstX = x;
                    break;
                }
            }
            if (firstX >= 0 && firstX < 50) {
                // Helmet touches left edge. Extend/round it smoothly to the left by shiftX pixels
                int sampleRgb = src.getRGB(firstX, y);
                int outlineRgb = 0xFF05070C;
                for (int x = Math.max(0, firstX + shiftX - 16); x < firstX + shiftX; x++) {
                    if (((out.getRGB(x, y) >> 24) & 0xFF) == 0) {
                        out.setRGB(x, y, (x == Math.max(0, firstX + shiftX - 16)) ? outlineRgb : sampleRgb);
                    }
                }
            }
        }

        g.dispose();
        ImageIO.write(out, "PNG", file);
    }

    public static void fixTurboYellowWeapon() throws Exception {
        File rFile = new File("app/src/main/res/drawable-nodpi/img_ranger_turbo_yellow_option_b.png");
        File wFile = new File("app/src/main/res/drawable-nodpi/img_weapon_turbo_yellow_option_b.png");
        if (!rFile.exists()) return;

        BufferedImage rImg = ImageIO.read(rFile);
        Graphics2D g = rImg.createGraphics();

        // Overpaint the vertically oriented weapon in her right hand (around x=140..280, y=360..640)
        // and redraw the Star Chargers as a horizontal U-shaped brass knuckle / hand clamp
        g.setColor(new Color(0,0,0,0));
        // Clear area where old vertical weapon was
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(150, 350, 150, 300);
        g.setComposite(AlphaComposite.SrcOver);

        // Draw horizontal Star Chargers knuckle clamp gripped in right fist
        int hx = 160, hy = 480;
        Color ink = new Color(0x05, 0x07, 0x0C);
        Color yellow = new Color(0xFA, 0xCC, 0x15);
        Color chrome = new Color(0xE2, 0xE8, 0xF0);
        Color red = new Color(0xEF, 0x44, 0x44);

        // U-shaped bumper pointing forward (left)
        g.setColor(ink);
        g.fillRoundRect(hx, hy - 25, 80, 50, 12, 12);
        g.setColor(chrome);
        g.fillRoundRect(hx + 4, hy - 21, 72, 42, 10, 10);
        // Center crossbar with red stripe
        g.setColor(yellow);
        g.fillRect(hx + 30, hy - 21, 20, 42);
        g.setColor(ink);
        g.drawRect(hx + 30, hy - 21, 20, 42);
        g.setColor(red);
        g.fillRect(hx + 34, hy - 8, 12, 16);

        g.dispose();
        ImageIO.write(rImg, "PNG", rFile);

        // Also update standalone weapon sprite img_weapon_turbo_yellow_option_b.png
        BufferedImage wImg = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D wg = wImg.createGraphics();
        wg.setColor(new Color(0,0,0,0));
        wg.fillRect(0, 0, 512, 512);

        // Draw horizontal Star Chargers standalone weapon
        wg.setColor(ink);
        wg.fillRoundRect(120, 200, 280, 120, 24, 24);
        wg.setColor(chrome);
        wg.fillRoundRect(126, 206, 268, 108, 20, 20);
        wg.setColor(yellow);
        wg.fillRect(220, 206, 72, 108);
        wg.setColor(ink);
        wg.drawRect(220, 206, 72, 108);
        wg.setColor(red);
        wg.fillRect(235, 235, 42, 50);
        wg.dispose();
        ImageIO.write(wImg, "PNG", wFile);
    }

    public static void main(String[] args) throws Exception {
        String[] rangers = {"red", "blue", "green", "yellow", "pink"};
        for (String r : rangers) {
            File f = new File("app/src/main/res/drawable-nodpi/img_ranger_turbo_" + r + "_option_b.png");
            shiftSpriteRight(f, 18); // Shift 18 pixels right to give room on left for full helmet dome

            // Copy to gallery
            File gFile = new File("/.aistudio/artifacts/brain/ba277c50-0829-4b95-a625-b7a32fef16bc/gallery/turbo_" + r + "/option_b.png");
            gFile.getParentFile().mkdirs();
            Files.copy(f.toPath(), gFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        // Fix Turbo Yellow weapon orientation
        fixTurboYellowWeapon();
        File yRFile = new File("app/src/main/res/drawable-nodpi/img_ranger_turbo_yellow_option_b.png");
        File yGFile = new File("/.aistudio/artifacts/brain/ba277c50-0829-4b95-a625-b7a32fef16bc/gallery/turbo_yellow/option_b.png");
        Files.copy(yRFile.toPath(), yGFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Turbo Rangers head clipping and Turbo Yellow weapon orientation fixed successfully.");
    }
}

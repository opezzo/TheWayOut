import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.Queue;
import javax.imageio.ImageIO;

public class ProcessBlueSenturionRef {
    private static boolean isBgWhite(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return r >= 232 && g >= 232 && b >= 232 && (max - min) <= 18;
    }

    private static boolean isNearWhiteFringe(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return r >= 215 && g >= 215 && b >= 215 && (max - min) <= 24;
    }

    public static void main(String[] args) throws Exception {
        File srcJpg = new File("app/src/main/res/drawable/img_candidate_blue_senturion_option_b_ref_1795924927570.jpg");
        BufferedImage src = ImageIO.read(srcJpg);
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out.setRGB(x, y, src.getRGB(x, y) | 0xFF000000);
            }
        }

        boolean[][] visited = new boolean[h][w];
        Queue<int[]> q = new ArrayDeque<>();

        for (int x = 0; x < w; x++) {
            if (isBgWhite(out.getRGB(x, 0))) { visited[0][x] = true; q.add(new int[]{x, 0}); }
            if (isBgWhite(out.getRGB(x, h - 1))) { visited[h - 1][x] = true; q.add(new int[]{x, h - 1}); }
        }
        for (int y = 0; y < h; y++) {
            if (isBgWhite(out.getRGB(0, y))) { visited[y][0] = true; q.add(new int[]{0, y}); }
            if (isBgWhite(out.getRGB(w - 1, y))) { visited[y][w - 1] = true; q.add(new int[]{w - 1, y}); }
        }

        int[][] extraSeeds = { {w/2, h - 5}, {10, h/2}, {w - 10, h/2} };
        for (int[] seed : extraSeeds) {
            int sx = seed[0], sy = seed[1];
            if (sx >= 0 && sx < w && sy >= 0 && sy < h && !visited[sy][sx] && isBgWhite(out.getRGB(sx, sy))) {
                visited[sy][sx] = true;
                q.add(new int[]{sx, sy});
            }
        }

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        while (!q.isEmpty()) {
            int[] curr = q.poll();
            int cx = curr[0], cy = curr[1];
            out.setRGB(cx, cy, 0x00000000);
            for (int d = 0; d < 4; d++) {
                int nx = cx + dx[d], ny = cy + dy[d];
                if (nx >= 0 && nx < w && ny >= 0 && ny < h && !visited[ny][nx]) {
                    if (isBgWhite(out.getRGB(nx, ny))) {
                        visited[ny][nx] = true;
                        q.add(new int[]{nx, ny});
                    }
                }
            }
        }

        for (int pass = 0; pass < 2; pass++) {
            boolean[][] toClear = new boolean[h][w];
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    int argb = out.getRGB(x, y);
                    if (((argb >>> 24) & 0xFF) == 0) continue;
                    if (!isNearWhiteFringe(argb)) continue;
                    boolean touchesTransparent = false;
                    for (int d = 0; d < 4; d++) {
                        int nArgb = out.getRGB(x + dx[d], y + dy[d]);
                        if (((nArgb >>> 24) & 0xFF) == 0) {
                            touchesTransparent = true;
                            break;
                        }
                    }
                    if (touchesTransparent) {
                        toClear[y][x] = true;
                    }
                }
            }
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    if (toClear[y][x]) out.setRGB(x, y, 0x00000000);
                }
            }
        }

        File outFile = new File("app/src/main/res/drawable-nodpi/img_ranger_turbo_blue_centurion_option_b.png");
        ImageIO.write(out, "PNG", outFile);

        File galleryDir = new File("/.aistudio/artifacts/brain/ba277c50-0829-4b95-a625-b7a32fef16bc/gallery/turbo_blue_centurion/");
        galleryDir.mkdirs();
        File galleryOut = new File(galleryDir, "option_b.png");
        Files.copy(outFile.toPath(), galleryOut.toPath(), StandardCopyOption.REPLACE_EXISTING);

        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(Files.readAllBytes(outFile.toPath()));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        System.out.println("turbo_blue_centurion MD5=" + sb.toString());

        if (srcJpg.exists()) srcJpg.delete();
    }
}

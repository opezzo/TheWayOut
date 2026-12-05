import javax.imageio.ImageIO;
import java.io.File;
import java.awt.image.BufferedImage;

public class InspectDims {
    public static void main(String[] args) throws Exception {
        File dir = new File("app/src/main/res/drawable-nodpi");
        for (File f : dir.listFiles()) {
            if (f.getName().startsWith("hd_anim_mmpr_green") || f.getName().startsWith("hd_anim_zord_dragonzord")) {
                BufferedImage img = ImageIO.read(f);
                System.out.println(f.getName() + " -> " + img.getWidth() + "x" + img.getHeight());
            }
        }
    }
}

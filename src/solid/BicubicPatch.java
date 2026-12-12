package solid;

import transforms.Bicubic;
import transforms.Cubic;
import transforms.Point3D;

public class BicubicPatch extends Solid {
    public BicubicPatch() {
        Point3D[] control = new Point3D[16];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                double z = (i == 1 || i == 2) && (j == 1 || j == 2) ? 0.6 : 0;
                control[i * 4 + j] = new Point3D(i / 3.0, j / 3.0, z);
            }
        }
        Bicubic patch = new Bicubic(Cubic.BEZIER, control);

        int n = 12;
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                vb.add(patch.compute(i / (double) n, j / (double) n));
            }
        }

        int cols = n + 1;
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                int current = i * cols + j;
                if (j < n) {
                    addIndices(current, current + 1);
                }
                if (i < n) {
                    addIndices(current, current + cols);
                }
            }
        }
    }
}

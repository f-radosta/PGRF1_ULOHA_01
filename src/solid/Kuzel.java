package solid;

import transforms.Point3D;

public class Kuzel extends Solid {
    public Kuzel() {
        int sides = 16;
        double radius = 0.5;
        double height = 1;

        for (int i = 0; i < sides; i++) {
            double t = 2 * Math.PI * i / sides;
            vb.add(new Point3D(
                    radius * Math.cos(t),
                    radius * Math.sin(t),
                    0));
        }

        int apex = vb.size();
        vb.add(new Point3D(0, 0, height));

        for (int i = 0; i < sides; i++) {
            addIndices(i, (i + 1) % sides);
            addIndices(i, apex);
        }
    }
}

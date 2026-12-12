package solid;

import transforms.Point3D;

public class Helicoid extends Solid {
    public Helicoid() {
        int radialSteps = 6;
        int angleSteps = 32;
        double turns = 2;

        for (int i = 0; i <= radialSteps; i++) {
            double u = i / (double) radialSteps;
            for (int j = 0; j <= angleSteps; j++) {
                double v = 2 * Math.PI * turns * j / angleSteps;
                vb.add(new Point3D(
                        u * Math.cos(v),
                        u * Math.sin(v),
                        v / (2 * Math.PI * turns)));
            }
        }

        int cols = angleSteps + 1;
        for (int i = 0; i <= radialSteps; i++) {
            for (int j = 0; j <= angleSteps; j++) {
                int current = i * cols + j;
                if (j < angleSteps) {
                    addIndices(current, current + 1);
                }
                if (i < radialSteps) {
                    addIndices(current, current + cols);
                }
            }
        }
    }
}

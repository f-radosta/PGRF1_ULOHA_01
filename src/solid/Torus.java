package solid;

import transforms.Point3D;

public class Torus extends Solid {
    public Torus() {
        int majorSteps = 16;
        int minorSteps = 8;
        double majorRadius = 0.5;
        double minorRadius = 0.2;

        for (int i = 0; i < majorSteps; i++) {
            double v = 2 * Math.PI * i / majorSteps;
            for (int j = 0; j < minorSteps; j++) {
                double u = 2 * Math.PI * j / minorSteps;
                double radius = majorRadius + minorRadius * Math.cos(u);
                vb.add(new Point3D(
                        radius * Math.cos(v),
                        radius * Math.sin(v),
                        minorRadius * Math.sin(u)));
            }
        }

        for (int i = 0; i < majorSteps; i++) {
            for (int j = 0; j < minorSteps; j++) {
                int current = i * minorSteps + j;
                int nextOnTube = i * minorSteps + (j + 1) % minorSteps;
                int nextAround = ((i + 1) % majorSteps) * minorSteps + j;
                addIndices(current, nextOnTube);
                addIndices(current, nextAround);
            }
        }
    }
}

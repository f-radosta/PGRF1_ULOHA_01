package solid;

import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid {
    private final Cubic cubic;

    public Curve(Mat4 base, Point3D p1, Point3D p2, Point3D p3, Point3D p4) {
        cubic = new Cubic(base, p1, p2, p3, p4);
        setSegments(100);
    }

    public void setSegments(int segments) {
        vb.clear();
        ib.clear();
        int n = Math.max(segments, 1);
        for (int i = 0; i <= n; i++) {
            vb.add(cubic.compute(i / (double) n));
        }
        for (int i = 0; i < n; i++) {
            addIndices(i, i + 1);
        }
    }
}

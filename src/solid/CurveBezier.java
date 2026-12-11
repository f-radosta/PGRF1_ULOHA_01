package solid;

import transforms.Cubic;
import transforms.Point3D;

public class CurveBezier extends Solid {
    public CurveBezier() {

        Point3D p1 = new Point3D(0.0, 0.0, 0.0);
        Point3D p2 = new Point3D(0.25, 0.0, 0.75);
        Point3D p3 = new Point3D(0.75, 0.0, 0.25);
        Point3D p4 = new Point3D(1, 0.0, 0.0);

        Cubic cubic = new Cubic(Cubic.BEZIER, p1, p2, p3, p4);

        int n = 100;
        int periods = 4;
        double amplitude = 0.5;


        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
//            double x = t;
//            double y = 0;
//            double z = amplitude * Math.sin(2 * Math.PI * periods * t);

            vb.add(cubic.compute(t));
        }

        for (int i = 0; i < vb.size() - 1; i++) {
            addIndices(i, i + 1);
        }
    }
}

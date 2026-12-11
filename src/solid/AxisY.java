package solid;

import transforms.Point3D;

public class AxisY extends Solid {
    public AxisY() {
        vb.add(new Point3D(0,0,0));
        vb.add(new Point3D(0,1,0));

        ib.add(0);
        ib.add(1);

        setColor(0x00ff00);
    }

}

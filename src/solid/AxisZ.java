package solid;

import transforms.Point3D;

public class AxisZ extends Solid {
    public AxisZ() {
        vb.add(new Point3D(0,0,0));
        vb.add(new Point3D(0,0,1));

        ib.add(0);
        ib.add(1);

        setColor(0x0000ff);
    }

}

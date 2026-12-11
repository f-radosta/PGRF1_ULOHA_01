package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.util.List;

public class WireRenderer {
    private int width, height;
    private LineRasterizer lr;
    private Mat4 view;
    private Mat4 proj;

    public WireRenderer(LineRasterizer lr, int width, int height) {
        this.lr = lr;
        this.width = width;
        this.height = height;
    }

    public void render(Solid solid) {
        Mat4 mvp = solid.getModel().mul(view).mul(proj);

        for (int i = 0; i < solid.getIb().size() - 1; i += 2) {
            // index A
            int indexA = solid.getIb().get(i);
            // index B
            int indexB = solid.getIb().get(i + 1);

            // Point A
            Point3D pA = solid.getVb().get(indexA).mul(mvp);
            // Point B
            Point3D pB = solid.getVb().get(indexB).mul(mvp);

            // Orezani
            if (!inClip(pA) || !inClip(pB)) {
                continue;
            }

            // Dehomogenizace
            Vec3D vA = ndcToWindow(pA.mul(1 / pA.getW()).ignoreW());
            Vec3D vB = ndcToWindow(pB.mul(1 / pB.getW()).ignoreW());

            lr.rasterize(
                    (int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY()),
                    solid.getColor()
            );
        }
    }

    private Vec3D ndcToWindow(Vec3D ndc) {
        double x = (ndc.getX() + 1) * (width - 1) / 2.0;
        double y = (1 - ndc.getY()) * (height - 1) / 2.0;
        return new Vec3D(x, y, 1);
    }

    public void render(List<Solid> solids) {
        for (Solid solid : solids) {
            render(solid);
        }
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }

    private boolean inClip(Point3D p) {
        double w = p.getW();
        return w > 0
                && p.getX() >= -w && p.getX() <= w
                && p.getY() >= -w && p.getY() <= w
                && p.getZ() >= 0 && p.getZ() <= w;
    }
}

package rasterize;

import model.Point2D;
import raster.Raster;

public abstract class LineRasterizer {
    protected Raster raster;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public abstract void rasterize(int x1, int y1, int x2, int y2);
    public abstract void rasterize(int x1, int y1, int x2, int y2, int color);
    public abstract void rasterize(Point2D startPoint, Point2D endPoint);
    public abstract void rasterize(Point2D startPoint, Point2D endPoint, int color);
}

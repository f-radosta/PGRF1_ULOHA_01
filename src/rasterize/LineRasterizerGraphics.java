package rasterize;

import model.Point2D;
import raster.Raster;
import raster.RasterBufferedImage;

import java.awt.*;

public class LineRasterizerGraphics extends LineRasterizer {

    public LineRasterizerGraphics(Raster raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2, int color) {
        Graphics g = ((RasterBufferedImage)(raster)).getImage().getGraphics();
        g.setColor(new Color(color));
        g.drawLine(x1, y1, x2, y2);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        rasterize(x1, y1, x2, y2, 0xffffff);
    }

    @Override
    public void rasterize(Point2D startPoint, Point2D endPoint) {
        rasterize(startPoint, endPoint, 0xffffff);
    }

    @Override
    public void rasterize(Point2D startPoint, Point2D endPoint, int color) {
        rasterize(startPoint.getX(), startPoint.getY(), endPoint.getX(), endPoint.getY(), color);
    }
}

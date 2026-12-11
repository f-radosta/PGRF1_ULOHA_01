package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.WireRenderer;
import solid.*;
import transforms.*;
import view.Panel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    private LineRasterizer lr;
    private WireRenderer renderer;
    private Camera camera;
    private Mat4 proj;
    private Solid axisX, axisY, axisZ, arrow, curve, cube;
    private List<Solid> solids;

    public Controller3D(Panel panel) {
        this.panel = panel;

        lr = new LineRasterizerGraphics(panel.getRaster());

        renderer = new WireRenderer(lr, panel.getRaster().getWidth(), panel.getRaster().getHeight());

        // vytvorim kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-25))
                .withFirstPerson(true);

        // predam view matici rendereru
        renderer.setView(camera.getViewMatrix());

        proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
        );

        //predam matici rendereru
        renderer.setProj(proj);

        // Solids
        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        arrow = new Arrow();
        curve = new CurveBezier();
        cube = new Cube();
        solids = List.of(axisX, axisY, axisZ, arrow, curve, cube);

        initListeners();
        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {

                drawScene();
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                drawScene();
            }
        });

//        panel.addMouseMotionListener(new MouseAdapter() {
//            @Override
//            public void mouseDragged(MouseEvent e) {
//
//            }
//        });
//
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_W) {
                    camera = camera.forward(0.5);
                    renderer.setView(camera.getViewMatrix());
                }
                if (e.getKeyCode() == KeyEvent.VK_A) {
                    camera = camera.left(0.5);
                    renderer.setView(camera.getViewMatrix());
                }
                if (e.getKeyCode() == KeyEvent.VK_S) {
                    camera = camera.backward(0.5);
                    renderer.setView(camera.getViewMatrix());
                }
                if (e.getKeyCode() == KeyEvent.VK_D) {
                    camera = camera.right(0.5);
                    renderer.setView(camera.getViewMatrix());
                }

                drawScene();
            }

//            @Override
//            public void keyReleased(KeyEvent e) {
//
//            }
        });
    }

    private void reset() {

    }

    private void drawScene() {
        panel.getRaster().clear();

        arrow.setModel(new Mat4RotX(Math.toRadians(25)));
        arrow.setModel(new Mat4RotY(Math.toRadians(25)));
        arrow.setModel(new Mat4RotZ(Math.toRadians(25)));

        cube.setColor(0x0000ff);
        cube.setModel(new Mat4Transl(0.5, 0.5, 0.5));

        for (Solid solid : solids) {
            renderer.render(solid);
        }

        panel.repaint();
    }

}

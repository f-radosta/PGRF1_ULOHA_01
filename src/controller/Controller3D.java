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
    private boolean perspective = true;
    private int lastX = 0, lastY = 0;
    private double mouseSensitivity = 0.005;
    private Solid axisX, axisY, axisZ, arrow, curve, cube, kuzel;
    private List<Solid> solids;
    private List<Solid> axisLines;
    private int activeSolidIndex = 0;
    private Solid gizmoX, gizmoY, gizmoZ;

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

        setProjection();

        // Solids
        axisX = new AxisX();
        axisY = new AxisY();
        axisZ = new AxisZ();
        arrow = new Arrow();
        curve = new CurveBezier();
        cube = new Cube();
        kuzel = new Kuzel();
        axisLines = List.of(axisX, axisY, axisZ);
        solids = List.of(arrow, curve, cube, kuzel);
        gizmoX = new AxisX();
        gizmoY = new AxisY();
        gizmoZ = new AxisZ();

        initListeners();
        drawScene();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();

                drawScene();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W:
                        camera = camera.forward(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_A:
                        camera = camera.left(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_S:
                        camera = camera.backward(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_D:
                        camera = camera.right(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_SHIFT:
                        camera = camera.up(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_CONTROL:
                        camera = camera.down(0.25);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_Q:
                        camera = camera.addAzimuth(0.1);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_E:
                        camera = camera.addAzimuth(-0.1);
                        renderer.setView(camera.getViewMatrix());
                        break;
                    case KeyEvent.VK_P:
                        perspective = !perspective;
                        setProjection();
                        break;
                    case KeyEvent.VK_SPACE:
                        activeSolidIndex = (activeSolidIndex + 1) % solids.size();
                        setActiveSolid();
                        break;
                }
                drawScene();
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastX;
                int dy = e.getY() - lastY;
                lastX = e.getX();
                lastY = e.getY();

                camera = camera.addAzimuth(-dx * mouseSensitivity)
                            .addZenith(-dy * mouseSensitivity);
                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }

    private void reset() {

    }

    private void drawScene() {
        panel.getRaster().clear();

        arrow.setModel(new Mat4RotX(Math.toRadians(25)));
        arrow.setModel(new Mat4RotY(Math.toRadians(25)));
        arrow.setModel(new Mat4RotZ(Math.toRadians(25)));
        cube.setModel(new Mat4Transl(0.5, 0.5, 0.5));
        kuzel.setModel(new Mat4Transl(0, 0, 0.5));

        setActiveSolid();
        Solid active = solids.get(activeSolidIndex);
        renderGizmo(active);

        for (Solid solid : solids) {
            renderer.render(solid);
        }
        for (Solid solid : axisLines) {
            renderer.render(solid);
        }
        panel.repaint();
    }

    private void setProjection() {
        double k = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        if (perspective) {
            proj = new Mat4PerspRH(Math.toRadians(90), k, 0.1, 100);
        } else {
            double w = 4;
            proj = new Mat4OrthoRH(w, w * k, 0.1, 100);
        }
        renderer.setProj(proj);
    }

    private void setActiveSolid() {
        solids.get(activeSolidIndex).setColor(0xffff00);
        for (int i = 0; i < solids.size(); i++) {
            if (i != activeSolidIndex) {
                solids.get(i).setColor(0xffffff);
            }
        }
    }

    private void renderGizmo(Solid active) {
        Vec3D c = active.centerOf();
        Mat4 gizmo = new Mat4Scale(0.3)
                .mul(new Mat4Transl(c.getX(), c.getY(), c.getZ()))
                .mul(active.getModel());

        for (Solid axis : List.of(gizmoX, gizmoY, gizmoZ)) {
            axis.setModel(gizmo);
            renderer.render(axis);
        }
    }
}

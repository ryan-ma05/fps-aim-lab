import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;

/**
 * Builds the 3D scene, including geometry, lighting, and camera setup.
 */
public class GameScene {

    // Room dimensions
    static final double ROOM_W = 700;
    static final double ROOM_H = 400;
    static final double ROOM_D = 900;
    static final double WALL_T = 10;

    private final Group world = new Group();
    private final Rotate yawRotate = new Rotate(0, Rotate.Y_AXIS);
    private final Rotate pitchRotate = new Rotate(0, Rotate.X_AXIS);
    private final SubScene subScene;

    /**
     * Creates the 3D scene graph used during gameplay.
     */
    public GameScene() {
        buildRoom();
        buildLighting();
        subScene = new SubScene(world, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT,
                true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.BLACK);
        buildCameraHierarchy();
    }

    /**
     * Returns the JavaFX subscene used to render the 3D room.
     *
     * @return the gameplay subscene
     */
    public SubScene getSubScene() { return subScene; }

    /**
     * Returns the root 3D world group.
     *
     * @return the world node
     */
    public Group getWorld() { return world; }

    /**
     * Returns the yaw rotation applied to the camera hierarchy.
     *
     * @return the yaw rotation transform
     */
    public Rotate getYawRotate() { return yawRotate; }

    /**
     * Returns the pitch rotation applied to the camera hierarchy.
     *
     * @return the pitch rotation transform
     */
    public Rotate getPitchRotate() { return pitchRotate; }

    /**
     * Builds the nested camera nodes used for yaw and pitch control.
     */
    private void buildCameraHierarchy() {
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setNearClip(1);
        camera.setFarClip(3000);
        camera.setFieldOfView(70);

        Group pitchNode = new Group(camera);
        pitchNode.getTransforms().add(pitchRotate);

        Group yawNode = new Group(pitchNode);
        yawNode.getTransforms().add(yawRotate);

        world.getChildren().add(yawNode);
        subScene.setCamera(camera);
    }

    /**
     * Creates the floor, ceiling, and walls for the practice room.
     */
    private void buildRoom() {
        PhongMaterial floorMat = new PhongMaterial(Color.color(0.22, 0.22, 0.25));
        PhongMaterial ceilMat = new PhongMaterial(Color.color(0.42, 0.42, 0.48));
        PhongMaterial wallMat = new PhongMaterial(Color.color(0.32, 0.32, 0.38));
        PhongMaterial backMat = new PhongMaterial(Color.color(0.28, 0.28, 0.33));

        // Floor, ceiling, left wall, right wall, back wall
        world.getChildren().addAll(
            makeBox(ROOM_W, WALL_T, ROOM_D, 0, ROOM_H / 2, ROOM_D / 2, floorMat), 
            makeBox(ROOM_W, WALL_T, ROOM_D, 0, -ROOM_H / 2, ROOM_D / 2, ceilMat), 
            makeBox(WALL_T, ROOM_H, ROOM_D, -ROOM_W / 2, 0, ROOM_D / 2, wallMat), 
            makeBox(WALL_T, ROOM_H, ROOM_D, ROOM_W / 2, 0, ROOM_D / 2, wallMat),
            makeBox(ROOM_W, ROOM_H, WALL_T, 0, 0, ROOM_D, backMat) 
        );
    }

    /**
     * Creates a room segment with the supplied dimensions and material.
     *
     * @param w the box width
     * @param h the box height
     * @param d the box depth
     * @param tx the translate-x position
     * @param ty the translate-y position
     * @param tz the translate-z position
     * @param mat the material applied to the box
     * @return the configured box node
     */
    private Box makeBox(double w, double h, double d,
                        double tx, double ty, double tz, PhongMaterial mat) {
        Box b = new Box(w, h, d);
        b.setMaterial(mat);
        b.setTranslateX(tx);
        b.setTranslateY(ty);
        b.setTranslateZ(tz);
        return b;
    }

    /**
     * Adds the ambient and point lights used to illuminate the room.
     */
    private void buildLighting() {
        AmbientLight ambient = new AmbientLight(Color.color(0.4, 0.4, 0.4));
        PointLight overhead = new PointLight(Color.color(0.85, 0.85, 0.85));
        overhead.setTranslateY(-ROOM_H / 2 + 40);
        overhead.setTranslateZ(ROOM_D / 2);
        world.getChildren().addAll(ambient, overhead);
    }
}

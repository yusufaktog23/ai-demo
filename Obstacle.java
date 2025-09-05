import java.awt.*;

public class Obstacle extends GameObject {


    public Obstacle(int x, int y, int width, int height, Color color) {
        super(x, y, width, height, color);
    }

    public Obstacle(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public Obstacle(int bound) {
        super(bound);
    }
}

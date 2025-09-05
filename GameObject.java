import java.awt.*;
import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

public class GameObject implements Serializable {
    int x,y,width,height;
    Color color;

    public GameObject(int x, int y, int width, int height, Color color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }
    public GameObject(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color  = Color.white;
    }
    public GameObject(int x, int y,int radius, Color color) {
        this.x = x;
        this.y = y;
        width = height = radius;
        this.color = color;
    }

    public GameObject(int bound) {

        x = ThreadLocalRandom.current().nextInt(Main.WIDTH);
        y = ThreadLocalRandom.current().nextInt(Main.HEIGHT);
        width = ThreadLocalRandom.current().nextInt(bound);
        height = ThreadLocalRandom.current().nextInt(bound);

        color = Color.white;
    }

    @Override
    public String toString() {
        return "GameObject{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}

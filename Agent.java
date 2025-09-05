import java.awt.*;
import java.util.*;
import java.util.List;

public class Agent extends GameObject {

    String name;
    List<Movement> movements;
    boolean died = false;
    boolean succeed = false;
    double successRate;

    public Agent(int id, int x, int y, int width, int height, Color color) {
        super(x, y, width, height, color);
        movements = new ArrayList<>();
        name = "Agent " + id;
    }
    public Agent(int id, int x, int y, int width, int height, Color color, List<Movement> movements) {
        super(x, y, width, height, color);
        this.movements = movements;
        name = "Agent " + id;
    }

    @Override
    public String toString() {
        return "Agent{" +
                "name='" + name + '\'' +
                ", died=" + died +
                ", succeed=" + succeed +
                ", successRate=" + successRate +
                '}';
    }
}
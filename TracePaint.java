import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public class TracePaint extends JPanel implements ActionListener {

    static JFrame frame;
    static final int WIDTH = 1440;
    static final int HEIGHT = 1256;
    static final int DELAY = 10;
    double p = 0.0;
    double a = 0.0;
    double b = 0.0;
    static double aSpeed, bSpeed;
    LinkedList<Point> centerPoints = new LinkedList<>();
    LinkedList<Point> points = new LinkedList<>();
    LinkedList<Point> pivotPoints = new LinkedList<>();
    Point center = new Point(WIDTH / 2 - 50, HEIGHT / 2 - 50);
    Timer timer;
    JButton startStop;
    JButton reset;
    JButton restart;
    String text = "stop";
    public TracePaint() {
        frame = new JFrame("AI");
        startStop = new JButton(text);
        reset = new JButton("reset");
        restart = new JButton("restart");
        this.setBackground(Color.black);
        timer = new Timer(DELAY, this);
        timer.start();

        frame.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        this.add(startStop);
        this.add(reset);
        this.add(restart);
        frame.add(this);
        frame.pack();


        startStop.addActionListener(e -> {

            if (timer.isRunning()) {
                timer.stop();
                startStop.setText("start");
            } else {
                timer.start();
                startStop.setText("stop");

            }
        });
        reset.addActionListener(e -> reset());
        restart.addActionListener(e -> restart());

        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setFocusable(true);
        frame.setVisible(true);

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.RED);
        g.fillOval(center.x, center.y, 2, 2);

/*        drawCircle(centerPoints, g, Color.gray);
        drawCircle(points, g, Color.blue);*/
        drawCircle(pivotPoints, g, Color.red);
    }

    public static void main(String[] args) {
        reset();
        /*restart();*/
    }

    public static void restart() {

        if (Objects.nonNull(frame)) {
            frame.dispose();
            frame.removeAll();
            frame.getRootPane().getContentPane().invalidate();
        }
        SwingUtilities.invokeLater(TracePaint::new);
    }

    public static void reset() {
        restart();
        aSpeed = ThreadLocalRandom.current().nextDouble(0.0001, 1);
        bSpeed = ThreadLocalRandom.current().nextDouble(1);
        System.out.println(String.format("%s - %s", aSpeed, bSpeed));

    }

    int centerDiameter = 320;
    int diameter = 120;
    int pivotDiameter = 80;

    @Override
    public void actionPerformed(ActionEvent e) {

        int pX;
        int pY;

        pX = (int) (center.x - centerDiameter * Math.cos(p));
        pY = (int) (center.y - centerDiameter * Math.sin(p));

        /*center.x = pX;
        center.y = pY;*/

        centerPoints.add(new Point(pX, pY));

        int aX;
        int aY;

        aX = (int) (pX + diameter * Math.cos(a));
        aY = (int) (pY - diameter * Math.sin(a));

        points.add(new Point(aX, aY));

        int bX;
        int bY;

        bX = (int) (aX + pivotDiameter * Math.cos(b));
        bY = (int) (aY + pivotDiameter * Math.sin(b));

        pivotPoints.add(new Point(bX, bY));

        repaint();

        p += 1;
        a += 1;
        b += 0.08;
    }

    public void drawCircle(List<Point> points, Graphics g, Color color) {
        g.setColor(color);
        for (int i = 0; i < points.size() - 1; i++) {
            Point currentPoint = points.get(i);
            Point nextPoint = points.get(i + 1);
            g.drawLine(currentPoint.x, currentPoint.y, nextPoint.x, nextPoint.y);
        }
    }
}

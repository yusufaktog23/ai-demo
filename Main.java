import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.util.*;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;


// TODO try mutation function
public class Main extends JPanel implements ActionListener {
    static final int WIDTH = 600;
    static final int HEIGHT = 600;
    static final int DELAY = 15;
    static final int POPULATIONS = 30;
    static final int OBSTACLE_WIDTH = 120;
    static final int OBSTACLE_HEIGHT = 5;
    static final int UNIT_SIZE = 15;
    static final int POPULATION_LIFE_SPAN = 8;
    static final String POPULATION_TIMER_COMMAND = "population-trigger";
    static final String GAME_LOOP_TIMER_COMMAND = "game-loop-trigger";
    JFrame frame;
    Timer timer;
    Timer populationTrigger;
    ArrayList<Agent> agents;
    ArrayList<GameObject> obstacles;
    ArrayList<Agent> ancestors;
    ArrayList<Agent> ancestorPool;
    GameObject destination;
    JButton startStopButton;
    int generation = 1;
    boolean hasEvolved = false;
    int i = 0;

    public Main() {
        this.frame = new JFrame("AI");
        timer = new Timer(DELAY, this);
        timer.start();

        populationTrigger = new Timer(POPULATION_LIFE_SPAN * 1000, this);

        populationTrigger.setActionCommand(POPULATION_TIMER_COMMAND);
        timer.setActionCommand(GAME_LOOP_TIMER_COMMAND);

        populationTrigger.start();
        startStopButton = new JButton("TIMER");

        frame.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        frame.add(this);

        frame.pack();

        this.setBackground(Color.black);
        this.add(startStopButton);

        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setFocusable(true);
        frame.setVisible(true);

        agents = new ArrayList<>();
        obstacles = new ArrayList<>();
        ancestors = new ArrayList<>();

        initAgents();

        /*obstacles.add(new Obstacle(50, 150, OBSTACLE_WIDTH, OBSTACLE_HEIGHT, Color.white));*/
        obstacles.add(new Obstacle(150, 250, OBSTACLE_WIDTH * 2, OBSTACLE_HEIGHT, Color.white));
        /*obstacles.add(new Obstacle(WIDTH / 2 - OBSTACLE_HEIGHT / 2, 80, OBSTACLE_HEIGHT, OBSTACLE_WIDTH, Color.white));*/


        destination = new GameObject(75, 75, 25, Color.red);

        startStopButton.setBounds(15, 50, 100, 50);
        startStopButton.addActionListener(e -> {

            if (timer.isRunning()) {
                timer.stop();
                populationTrigger.stop();
            } else {
                populationTrigger.start();
                timer.start();
            }
        });

        ancestorPool = new ArrayList<>();

    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        agents.forEach(agent1 -> {
            g.setColor(agent1.color);
            g.fillRect(agent1.x, agent1.y, agent1.width, agent1.height);
        });

        obstacles.forEach(obstacle -> {
            g.setColor(obstacle.color);
            g.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
        });

        g.setColor(destination.color);
        g.fillOval(destination.x, destination.y, destination.width, destination.height);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getActionCommand().equals(POPULATION_TIMER_COMMAND)) {

            System.out.println("---------------------");
            System.out.println("Setting up GENERATION: " + ++generation);
            System.out.println("---------------------");

            List<Agent> pickedAncestors = pickAncestors();
            fillAncestorPool(pickedAncestors);
            printStatistics();
            populateNewGeneration();
            hasEvolved = true;
        }

        intersects(obstacles, agents);

        List<Agent> filtered = agents.stream().filter(agent -> !(agent.succeed || agent.died)).collect(toList());

        filtered.forEach(agent1 -> {

            Movement movement = hasEvolved ? agent1.movements.get(i) : randomMovement();

            if (i < agent1.movements.size() - 1) {
                i++;
            } else {
                i = 0;
            }

            switch (movement) {
                case UP -> {
                    if (agent1.y > 0)
                        agent1.y -= UNIT_SIZE;
                }

                case DOWN -> {
                    if (agent1.y < HEIGHT - agent1.height)
                        agent1.y += UNIT_SIZE;
                }

                case LEFT -> {
                    if (agent1.x > 0)
                        agent1.x -= UNIT_SIZE;
                }

                case RIGHT -> {
                    if (agent1.x < WIDTH - agent1.width)
                        agent1.x += UNIT_SIZE;
                }

            }

            if (hasReached(agent1)) {
                agent1.succeed = true;
            }

            if (!hasEvolved) {
                agent1.movements.add(movement);
            }
        });
        repaint();
    }

    private void fillAncestorPool(List<Agent> ancestors) {
        ancestors.forEach(this::addAncestorToPool);
    }

    public void printStatistics() {
        System.out.println("MAX rate : " + agents.stream().map(agent -> agent.successRate).mapToDouble(Double::doubleValue).max().getAsDouble());
        System.out.println("AVG rate : " + agents.stream().map(agent -> agent.successRate).mapToDouble(Double::doubleValue).average().getAsDouble());
    }

    public List<Agent> pickAncestors() {
        for (Agent agent : agents) {

            double distance = calculateDistance(agent);
            /*System.out.println("distance -> " + distance + " movements done -> " + agent.movements.size());*/
            agent.successRate = 100.0 / (calculateDistance(agent) * agent.movements.size() / 20.0 );

            agent.successRate = normalizePercentage(agent.successRate);

            if (agent.succeed) {
                agent.successRate *= 0.2;
            }

            if (agent.died) {
                agent.successRate /= 0.2;
            }
            /*System.out.println(agent.name + " -> " + agent.successRate);*/
        }

        var result = agents.stream().sorted(Comparator.comparing(agent -> -agent.successRate)).limit(5).collect(Collectors.toList());
        System.out.println("candidates are -> " + result);
        return result;
    }

    private int normalizePercentage(double successRate) {
        return (int) Math.ceil(successRate * 1000.0);
    }

    public boolean hasReached(Agent agent) {
        return new Rectangle(agent.x, agent.y, agent.width, agent.height).intersects(
                new Rectangle(destination.x, destination.y, destination.width, destination.height));
    }

    public boolean intersects(GameObject o1, GameObject o2) {
        Rectangle r1 = new Rectangle(o1.x, o1.y, o1.width, o1.height);
        Rectangle r2 = new Rectangle(o2.x, o2.y, o2.width, o2.height);

        return r1.intersects(r2);

    }

    public void intersects(List<GameObject> obstacles, List<Agent> agents) {

        List<Agent> agentsALive = agents.stream().filter(agent -> !agent.died).collect(toList());

        for (Agent agent : agentsALive) {
            for (GameObject obstacle : obstacles) {
                if (intersects(agent, obstacle)) {

                    agent.died = true;
                    agent.x -= 10;
                    agent.y -= 10;
                    agent.width += 20;
                    agent.height += 20;
                    agent.color = Color.red;
                }
            }
        }
    }

    private void initAgents() {

        for (int i = 0; i < POPULATIONS; i++) {
            Agent agent = new Agent(i, WIDTH - 50, HEIGHT - 50, 10, 10, Color.white);
            agents.add(agent);
        }

    }

    private void initAgents(List<List<Movement>> movements) {

        for (int i = 0; i < POPULATIONS; i++) {
            Agent agent = new Agent(i, WIDTH - 50, HEIGHT - 50, 10, 10, new Color(random(255), random(255), random(255)), movements.get(i));
            agents.add(agent);
        }

    }

    public int random(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }

    public Movement randomMovement() {
        return Arrays.stream(Movement.values()).toList().get(ThreadLocalRandom.current().nextInt(Movement.values().length));
    }

    public void addAncestorToPool(Agent agent) {

        for (int j = 0; j < agent.successRate; j++) {
            ancestorPool.add(agent);
        }
    }

    public double calculateDistance(Agent agent) {
        return Math.sqrt(Math.pow((double) agent.x - destination.x, 2) + Math.pow((double) agent.y - destination.y, 2));
    }

    public boolean generationEnded() {
        return this.agents.stream().allMatch(agent -> agent.succeed || agent.died);
    }

    public void populateNewGeneration() {
        List<List<Movement>> movements = populateAncestorMovements();
        agents.clear();
        ancestorPool.clear();
        initAgents(movements);
        this.getGraphics().clearRect(0, 0, WIDTH, HEIGHT);
    }

    public List<List<Movement>> populateAncestorMovements() {
        List<List<Movement>> movements = new ArrayList<>();

        System.out.println("found " + ancestorPool.size() + " ancestors...");
        Collections.shuffle(ancestorPool);

        for (Agent ignored : agents) {
            Agent father = ancestorPool.get(ThreadLocalRandom.current().nextInt(ancestorPool.size()));
            Agent mother = ancestorPool.get(ThreadLocalRandom.current().nextInt(ancestorPool.size()));
            movements.add(crossover(father, mother));
        }

        return movements;
    }

    public List<Movement> crossover(Agent father, Agent mother) {

        ArrayList<Movement> childMovements = new ArrayList<>();

        int pivot = ThreadLocalRandom.current().nextInt(mother.movements.size());

        for (int k = 0; k < mother.movements.size() - 1; k++) {

            if (k < pivot) {
                childMovements.add(mutate(mother.movements.get(k)));
            } else {
                childMovements.add(mutate(father.movements.get(k)));
            }

        }

        return childMovements;
    }

    public Movement mutate(Movement movement) {
        if (ThreadLocalRandom.current().nextDouble(1) < 0.05) {
            return randomMovement();
        }
        return movement;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
    

}
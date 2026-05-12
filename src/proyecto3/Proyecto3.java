package proyecto3;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Proyecto3 {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new VentanaCarrera();
            }
        });
    }
}

// Ahora recibe un arreglo de 3 obstáculos en lugar de uno solo
class Hilo implements Runnable {
    Thread t;
    String nombre;
    JLabel personaje;
    JLabel labeFinal;
    JLabel[] obstaculos;

    public static int lugar = 1;

    public Hilo(String nombre, JLabel personaje, JLabel labeFinal, JLabel[] obstaculos) {
        this.nombre = nombre;
        this.labeFinal = labeFinal;
        this.personaje = personaje;
        this.obstaculos = obstaculos;
        t = new Thread(this, nombre);
        t.start();
    }

    @Override
    public void run() {
        int retardo;

        try {
            retardo = (int) (Math.random() * 15) + 1;

            // Posiciones X aleatorias para cada uno de los 3 obstáculos
            // Se distribuyen en zonas distintas del carril para que no se amontonen
            int pos1 = (int) (Math.random() * 100) + 100;  // zona 100-200
            int pos2 = (int) (Math.random() * 100) + 230;  // zona 230-330
            int pos3 = (int) (Math.random() * 100) + 360;  // zona 360-460

            SwingUtilities.invokeLater(() -> {
                labeFinal.setVisible(false);
                personaje.setVisible(true);
                // Colocar cada obstáculo en su posición dentro del carril del personaje
                obstaculos[0].setLocation(pos1, personaje.getY());
                obstaculos[0].setVisible(true);
                obstaculos[1].setLocation(pos2, personaje.getY());
                obstaculos[1].setVisible(true);
                obstaculos[2].setLocation(pos3, personaje.getY());
                obstaculos[2].setVisible(true);
            });

            for (int i = 50; i <= 500; i++) {
                final int pos = i;

                SwingUtilities.invokeLater(() -> {
                    personaje.setLocation(pos, personaje.getY());
                });

                // Detección de colisión con cada uno de los 3 obstáculos
                for (JLabel obs : obstaculos) {
                    if (personaje.getBounds().intersects(obs.getBounds()) && obs.isVisible()) {
                        SwingUtilities.invokeLater(() -> obs.setVisible(false));
                        // Retraso de 1 segundo al chocar
                        Thread.sleep(1000);
                    }
                }

                Thread.sleep(retardo);
            }

            int miLugar;
            synchronized (Hilo.class) {
                miLugar = lugar;
                lugar++;
            }

            final int lugarFinal = miLugar;
            SwingUtilities.invokeLater(() -> {
                personaje.setVisible(false);
                labeFinal.setVisible(true);
                labeFinal.setText(nombre + " llegó en posición: " + lugarFinal);
            });

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}

class VentanaCarrera extends JFrame {

    public VentanaCarrera() {
        super("Carreras de Leyendas");
        JLabel mario, megaman, crash, mario_pos, megaman_pos, crash_pos;
        // 3 obstáculos por personaje
        JLabel[] obs_mario   = new JLabel[3];
        JLabel[] obs_megaman = new JLabel[3];
        JLabel[] obs_crash   = new JLabel[3];
        JButton botonIniciarCarrera;

        setSize(800, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        Image imagen_mario = new ImageIcon(getClass().getResource("/mario.gif")).getImage();
        ImageIcon Icon_mario = new ImageIcon(imagen_mario.getScaledInstance(50, 50, Image.SCALE_DEFAULT));
        mario = new JLabel();
        mario.setIcon(Icon_mario);
        mario.setBounds(50, 50, 50, 50);

        Image imagen_megaman = new ImageIcon(getClass().getResource("/megamen.gif")).getImage();
        ImageIcon Icon_megaman = new ImageIcon(imagen_megaman.getScaledInstance(50, 50, Image.SCALE_DEFAULT));
        megaman = new JLabel();
        megaman.setIcon(Icon_megaman);
        megaman.setBounds(50, 100, 50, 50);

        Image imagen_crash = new ImageIcon(getClass().getResource("/crash.gif")).getImage();
        ImageIcon Icon_crash = new ImageIcon(imagen_crash.getScaledInstance(50, 50, Image.SCALE_DEFAULT));
        crash = new JLabel();
        crash.setIcon(Icon_crash);
        crash.setBounds(50, 150, 50, 50);

        // Imagen del obstáculo
        ImageIcon iconObs = new ImageIcon(getClass().getResource("/crash.gif"));

        // Crear los 3 obstáculos para cada personaje
        int[] carrilY = {50, 100, 150};
        JLabel[][] todosObs = {obs_mario, obs_megaman, obs_crash};

        for (int j = 0; j < 3; j++) {           // por cada personaje
            for (int k = 0; k < 3; k++) {       // por cada obstáculo
                todosObs[j][k] = new JLabel();
                todosObs[j][k].setIcon(iconObs);
                todosObs[j][k].setBounds(150, carrilY[j], 40, 40);
                todosObs[j][k].setVisible(false);
                panel.add(todosObs[j][k]);
            }
        }

        mario_pos = new JLabel();
        mario_pos.setBounds(510, 50, 250, 50);

        megaman_pos = new JLabel();
        megaman_pos.setBounds(510, 100, 250, 50);

        crash_pos = new JLabel();
        crash_pos.setBounds(510, 150, 250, 50);

        botonIniciarCarrera = new JButton("Iniciar Carrera");
        botonIniciarCarrera.setBounds(200, 230, 150, 40);

        botonIniciarCarrera.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Hilo.lugar = 1;
                Hilo tmario   = new Hilo("Mario",   mario,   mario_pos,   obs_mario);
                Hilo tmegaman = new Hilo("Megaman", megaman, megaman_pos, obs_megaman);
                Hilo tcrash   = new Hilo("Crash",   crash,   crash_pos,   obs_crash);
            }
        });

        panel.add(mario);
        panel.add(mario_pos);
        panel.add(megaman);
        panel.add(megaman_pos);
        panel.add(crash);
        panel.add(crash_pos);
        panel.add(botonIniciarCarrera);

        add(panel);
        setVisible(true);
    }
}
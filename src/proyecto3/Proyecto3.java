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

// CORRECCIÓN 1: "Implements" → "implements" (minúscula)
class Hilo implements Runnable {
    Thread t;
    String nombre;
    JLabel personaje;
    JLabel labeFinal;

    // CORRECCIÓN 2: lugar debe ser estático y sincronizado para evitar condición de carrera
    public static int lugar = 1;

    public Hilo(String nombre, JLabel personaje, JLabel labeFinal) {
        this.nombre = nombre;
        this.labeFinal = labeFinal;
        this.personaje = personaje;
        t = new Thread(this, nombre);
        t.start();
    }

    @Override
    public void run() {
        int retardo;

        try {
            retardo = (int) (Math.random() * 15) + 1;

            SwingUtilities.invokeLater(() -> {
                labeFinal.setVisible(false);
                personaje.setVisible(true);
            });

            for (int i = 50; i <= 500; i++) {
                final int pos = i;
                SwingUtilities.invokeLater(() -> personaje.setLocation(pos, personaje.getY()));
                Thread.sleep(retardo);
            }

            // CORRECCIÓN 3: sincronizar el acceso a "lugar" para que cada hilo tome un valor único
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
        JButton botonIniciarCarrera;

        setSize(700, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);

        // CORRECCIÓN 4: rutas corregidas según ubicación real (default package, doble extensión)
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

        mario_pos = new JLabel();
        mario_pos.setBounds(460, 50, 200, 50);

        megaman_pos = new JLabel();
        megaman_pos.setBounds(460, 100, 200, 50);

        crash_pos = new JLabel();
        crash_pos.setBounds(460, 150, 200, 50);

        botonIniciarCarrera = new JButton("Iniciar Carrera");
        botonIniciarCarrera.setBounds(200, 220, 150, 40);

        botonIniciarCarrera.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // CORRECCIÓN 5: reiniciar "lugar" antes de cada carrera
                Hilo.lugar = 1;
                Hilo tmario   = new Hilo("Mario",   mario,   mario_pos);
                Hilo tmegaman = new Hilo("Megaman", megaman, megaman_pos);
                Hilo tcrash   = new Hilo("Crash",   crash,   crash_pos);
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
package tetris;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class MenuEntrada extends JFrame {
    private final ControlAudioTetris audioMenu = new ControlAudioTetris();

    public MenuEntrada() {
        setTitle("Tetris - Inicio");
        setSize(430, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("TETRIS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setBorder(BorderFactory.createEmptyBorder(16, 10, 4, 10));
        add(titulo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(1, 3, 10, 10));
        botones.setBorder(BorderFactory.createEmptyBorder(18, 20, 24, 20));

        JButton btnJugar = new JButton("Jugar");
        btnJugar.setFont(new Font("Arial", Font.BOLD, 13));
        btnJugar.addActionListener(e -> iniciarJuego(new ConfiguracionNivel()));

        JButton btnCrearNivel = new JButton("Generar / Crear nivel");
        btnCrearNivel.setFont(new Font("Arial", Font.BOLD, 13));
        btnCrearNivel.addActionListener(e -> abrirCreadorNivel());

        JButton btnEstadisticas = new JButton("Estadísticas");
        btnEstadisticas.setFont(new Font("Arial", Font.BOLD, 13));
        btnEstadisticas.addActionListener(e -> abrirVentanaEstadisticas());

        botones.add(btnJugar);
        botones.add(btnCrearNivel);
        botones.add(btnEstadisticas);

        add(botones, BorderLayout.CENTER);

        audioMenu.iniciarMusicaMenu();
    }

    private void abrirVentanaEstadisticas() {
        String[] columnas = {"#", "NOMBRE", "PUNTOS", "NIVEL", "LINEAS"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        EstadisticasTetris stats = new EstadisticasTetris();
        List<EstadisticasTetris.Registro> top = stats.getTopRegistros();
        for (int i = 0; i < top.size(); i++) {
            EstadisticasTetris.Registro r = top.get(i);
            modelo.addRow(new Object[]{
                    i + 1,
                    r.nombre,
                    r.puntos,
                    r.nivel,
                    r.lineas
            });
        }

        JTable tablaStats = new JTable(modelo);
        tablaStats.setRowHeight(24);
        tablaStats.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tablaStats);
        scroll.setPreferredSize(new Dimension(420, 210));

        JDialog dialogo = new JDialog(this, "Estadísticas", true);
        dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.add(scroll, BorderLayout.CENTER);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void abrirCreadorNivel() {
        JDialog dialogo = new JDialog(this, "Generar / Crear Nivel", true);
        dialogo.setSize(420, 320);
        dialogo.setLocationRelativeTo(this);
        dialogo.setLayout(new BorderLayout(10, 10));

        JPanel panelFiguras = new JPanel(new GridLayout(2, 4, 6, 6));
        panelFiguras.setBorder(BorderFactory.createTitledBorder("Figuras del nivel"));

        List<JCheckBox> checks = new ArrayList<>();
        for (String fig : ConfiguracionNivel.TODAS_LAS_FIGURAS) {
            JCheckBox cb = new JCheckBox(fig, true);
            checks.add(cb);
            panelFiguras.add(cb);
        }

        JPanel panelColor = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelColor.setBorder(BorderFactory.createTitledBorder("Color del nivel"));
        JComboBox<String> comboColor = new JComboBox<>(
                ConfiguracionNivel.COLORES_DISPONIBLES.toArray(new String[0])
        );
        JPanel muestra = new JPanel();
        muestra.setPreferredSize(new Dimension(28, 22));
        muestra.setBackground(Color.GRAY);
        muestra.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        comboColor.addActionListener(e -> muestra.setBackground(traducirColor((String) comboColor.getSelectedItem())));

        panelColor.add(new JLabel("Color:"));
        panelColor.add(comboColor);
        panelColor.add(muestra);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnAleatorio = new JButton("Generar nivel");
        btnAleatorio.addActionListener(e -> {
            Random rnd = new Random();
            List<String> copia = new ArrayList<>(ConfiguracionNivel.TODAS_LAS_FIGURAS);
            Collections.shuffle(copia, rnd);
            int cant = 2 + rnd.nextInt(copia.size() - 1);
            List<String> elegidas = copia.subList(0, cant);
            for (JCheckBox cb : checks) {
                cb.setSelected(elegidas.contains(cb.getText()));
            }
            List<String> colores = ConfiguracionNivel.COLORES_DISPONIBLES.subList(1, ConfiguracionNivel.COLORES_DISPONIBLES.size());
            String colorRand = colores.get(rnd.nextInt(colores.size()));
            comboColor.setSelectedItem(colorRand);
            muestra.setBackground(traducirColor(colorRand));
        });

        JButton btnIniciar = new JButton("Iniciar partida");
        btnIniciar.addActionListener(e -> {
            List<String> elegidas = new ArrayList<>();
            for (JCheckBox cb : checks) {
                if (cb.isSelected()) {
                    elegidas.add(cb.getText());
                }
            }
            if (elegidas.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo, "Elige al menos una figura.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String colorSel = (String) comboColor.getSelectedItem();
            ConfiguracionNivel cfg = new ConfiguracionNivel(elegidas, colorSel, true);
            dialogo.dispose();
            iniciarJuego(cfg);
        });

        acciones.add(btnAleatorio);
        acciones.add(btnIniciar);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        centro.add(panelFiguras, BorderLayout.CENTER);
        centro.add(panelColor, BorderLayout.SOUTH);

        dialogo.add(centro, BorderLayout.CENTER);
        dialogo.add(acciones, BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private Color traducirColor(String nombre) {
        if (nombre == null) return Color.GRAY;
        switch (nombre) {
            case "CELESTE": return Color.CYAN;
            case "AMARILLO": return Color.YELLOW;
            case "MORADO": return new Color(150, 0, 200);
            case "VERDE": return Color.GREEN;
            case "ROJO": return Color.RED;
            case "AZUL": return Color.BLUE;
            case "NARANJA": return Color.ORANGE;
            default: return Color.GRAY;
        }
    }

    private void iniciarJuego(ConfiguracionNivel config) {
        audioMenu.detenerMusica();
        dispose();
        JFrame marco = new JFrame("Tetris");
        VentanaTetris panel = new VentanaTetris(config);
        marco.add(panel);
        marco.pack();
        marco.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        marco.setLocationRelativeTo(null);
        marco.setVisible(true);
        panel.requestFocusInWindow();
    }
}

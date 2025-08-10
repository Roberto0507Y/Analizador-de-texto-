package app;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class AnalizadorTexto extends JFrame {

    private JTextArea textArea;
    private File archivoActual = null;

    public AnalizadorTexto() {
        setTitle("Analizador de Texto - Clave Murciélago");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        textArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(textArea);

        JMenuBar menuBar = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem abrir = new JMenuItem("Abrir");
        JMenuItem guardar = new JMenuItem("Guardar");
        JMenuItem guardarComo = new JMenuItem("Guardar como");

        abrir.addActionListener(e -> abrirArchivo());
        guardar.addActionListener(e -> guardarArchivo());
        guardarComo.addActionListener(e -> guardarArchivoComo());

        menuArchivo.add(abrir);
        menuArchivo.add(guardar);
        menuArchivo.add(guardarComo);

        JMenu menuEditar = new JMenu("Editar");
        JMenuItem copiar = new JMenuItem("Copiar");
        JMenuItem cortar = new JMenuItem("Cortar");
        JMenuItem pegar = new JMenuItem("Pegar");
        JMenuItem buscar = new JMenuItem("Buscar");
        JMenuItem reemplazar = new JMenuItem("Reemplazar");

        copiar.addActionListener(e -> textArea.copy());
        cortar.addActionListener(e -> textArea.cut());
        pegar.addActionListener(e -> textArea.paste());
        buscar.addActionListener(e -> buscarTexto());
        reemplazar.addActionListener(e -> reemplazarTexto());

        menuEditar.add(copiar);
        menuEditar.add(cortar);
        menuEditar.add(pegar);
        menuEditar.add(buscar);
        menuEditar.add(reemplazar);

        menuBar.add(menuArchivo);
        menuBar.add(menuEditar);
        setJMenuBar(menuBar);

        JButton procesarBtn = new JButton("Procesar");
        procesarBtn.addActionListener(e -> procesarTexto());

        JPanel panelInferior = new JPanel();
        panelInferior.add(procesarBtn);

        add(scrollPane, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void abrirArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoActual = chooser.getSelectedFile();
            try {
                textArea.setText(Files.readString(Path.of(archivoActual.getAbsolutePath())));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al abrir el archivo", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarArchivo() {
        if (archivoActual != null) {
            try (FileWriter writer = new FileWriter(archivoActual)) {
                writer.write(textArea.getText());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar el archivo", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            guardarArchivoComo();
        }
    }

    private void guardarArchivoComo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto", "txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoActual = chooser.getSelectedFile();
            if (!archivoActual.getName().endsWith(".txt")) {
                archivoActual = new File(archivoActual.getAbsolutePath() + ".txt");
            }
            guardarArchivo();
        }
    }

    private void buscarTexto() {
        String palabra = JOptionPane.showInputDialog(this, "Ingrese palabra a buscar:");
        if (palabra != null && !palabra.isEmpty()) {
            String contenido = textArea.getText();
            if (contenido.contains(palabra)) {
                JOptionPane.showMessageDialog(this, "Palabra encontrada");
            } else {
                JOptionPane.showMessageDialog(this, "Palabra no encontrada");
            }
        }
    }

    private void reemplazarTexto() {
        String buscar = JOptionPane.showInputDialog(this, "Palabra a buscar:");
        String reemplazo = JOptionPane.showInputDialog(this, "Palabra de reemplazo:");
        if (buscar != null && reemplazo != null) {
            textArea.setText(textArea.getText().replace(buscar, reemplazo));
        }
    }

    private void procesarTexto() {
        String texto = textArea.getText().toLowerCase();

        int totalCaracteres = texto.length();
        int totalPalabras = texto.trim().isEmpty() ? 0 : texto.trim().split("\s+").length;
        int vocales = 0, consonantes = 0;

        for (char c : texto.toCharArray()) {
            if ("aeiouáéíóú".indexOf(c) != -1) {
                vocales++;
            } else if (Character.isLetter(c)) {
                consonantes++;
            }
        }

        String clave = texto.replace('m', '0').replace('u', '1').replace('r', '2')
                .replace('c', '3').replace('i', '4').replace('e', '5')
                .replace('l', '6').replace('a', '7').replace('g', '8')
                .replace('o', '9');

        JFrame ventanaResultados = new JFrame("Resultados del análisis");
        ventanaResultados.setSize(500, 400);
        ventanaResultados.setLocationRelativeTo(this);

        JTextArea resultadosArea = new JTextArea();
        resultadosArea.setEditable(false);
        resultadosArea.append("📊 Análisis del texto:\n");
        resultadosArea.append("Caracteres: " + totalCaracteres + "\n");
        resultadosArea.append("Palabras: " + totalPalabras + "\n");
        resultadosArea.append("Vocales: " + vocales + "\n");
        resultadosArea.append("Consonantes: " + consonantes + "\n\n");
        resultadosArea.append("🔐 Clave Murciélago:\n");

        JTextArea traduccionArea = new JTextArea(clave);
        traduccionArea.setLineWrap(true);
        traduccionArea.setWrapStyleWord(true);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(resultadosArea),
                new JScrollPane(traduccionArea)
        );
        splitPane.setDividerLocation(150);

        ventanaResultados.add(splitPane);
        ventanaResultados.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnalizadorTexto().setVisible(true));
    }
}

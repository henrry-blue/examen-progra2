package windows;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;

import ui.components.MyButton;
import ui.components.MyPanel;
import ui.components.MyTable;
import ui.components.MyTextField;
import ui.themes.BaseTheme;

public class GradesWindow extends JFrame {
    public GradesWindow() {
        setTitle("Grades Window");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(520, 620));

        BaseTheme baseTheme = new BaseTheme();
        getContentPane().setBackground(baseTheme.primaryBase());

        MyPanel panel = new MyPanel(baseTheme, 10, new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(panel);

        // mock data
        String[] columns = { "Subject", "Grade" };
        Object[][] data = {
            { "Math", 85 },
            { "Science", 72 },
            { "History", 64 },
            { "Programming", 95 },
            { "English", 48 }
        };
        MyTable table = new MyTable(columns, data, baseTheme);
        JScrollPane scrollPane = table.inScrollPane();
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel de abajo dividido en 2 filas para ordenar los campos y botones
        MyPanel bottomPanel = new MyPanel(baseTheme, 10, new GridLayout(2, 1, 0, 5));

        // Fila 1: Campos de texto para ingresar la materia y la nota
        MyPanel addRowPanel = new MyPanel(baseTheme, 10, new FlowLayout(FlowLayout.LEFT, 10, 5));

        MyTextField subjectField = new MyTextField("Materia", baseTheme);
        subjectField.setPreferredSize(new Dimension(180, 35));

        MyTextField gradeField = new MyTextField("Nota", baseTheme);
        gradeField.setPreferredSize(new Dimension(100, 35));

        // Boton para agregar la nota a la tabla
        MyButton addButton = new MyButton("Agregar", baseTheme, 10);
        addButton.setPreferredSize(new Dimension(110, 35));

        addRowPanel.add(subjectField);
        addRowPanel.add(gradeField);
        addRowPanel.add(addButton);

        // Fila 2: Botones de Borrar, Promedio y la etiqueta del resultado
        MyPanel actionsPanel = new MyPanel(baseTheme, 10, new FlowLayout(FlowLayout.LEFT, 10, 5));

        MyButton deleteButton = new MyButton("Borrar", baseTheme, 10);
        deleteButton.setPreferredSize(new Dimension(110, 35));

        // Boton para calcular el promedio
        MyButton averageButton = new MyButton("Promedio", baseTheme, 10);
        averageButton.setPreferredSize(new Dimension(110, 35));

        // Etiqueta JLabel usando el color y fuente de BaseTheme para mostrar el promedio
        JLabel averageLabel = new JLabel("Promedio: --");
        averageLabel.setForeground(baseTheme.textOverColor());
        averageLabel.setFont(baseTheme.font(Font.BOLD, 15));

        actionsPanel.add(deleteButton);
        actionsPanel.add(averageButton);
        actionsPanel.add(averageLabel);

        // Agregamos las dos filas al panel de abajo y lo ponemos en SOUTH
        bottomPanel.add(addRowPanel);
        bottomPanel.add(actionsPanel);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Metodo auxiliar para actualizar la etiqueta del promedio cada vez que cambian los datos
        Runnable updateAverage = () -> {
            double avg = table.getAverage();
            if (avg < 0) {
                averageLabel.setText("No hay notas");
            } else {
                averageLabel.setText(String.format("Promedio: %.2f", avg));
            }
        };

        // Accion al hacer clic en el boton Agregar
        addButton.addActionListener((event) -> {
            // Sacamos el texto de los campos y quitamos espacios extra
            String subject = subjectField.getText().trim();
            String gradeText = gradeField.getText().trim();

            // Verificamos que la materia no este vacia
            if (subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, "La materia no puede estar vacia.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Convertimos el texto de la nota a numero entero
                int grade = Integer.parseInt(gradeText);

                // Revisamos que la nota este entre 0 y 100
                if (grade < 0 || grade > 100) {
                    JOptionPane.showMessageDialog(this, "La nota debe estar entre 0 y 100.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Agregamos la fila nueva a la tabla
                table.addRow(new Object[]{ subject, grade });

                // Limpiamos los campos de texto despues de guardar
                subjectField.setText("");
                gradeField.setText("");

                // Actualizamos el promedio automaticamente al agregar una nota
                updateAverage.run();

            } catch (NumberFormatException ex) {
                // Si no escribio un numero entero valido, mostramos este mensaje
                JOptionPane.showMessageDialog(this, "La nota debe ser un numero entero.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Accion al hacer clic en el boton Borrar
        deleteButton.addActionListener((event) -> {
            // Intentamos borrar la fila seleccionada usando el metodo de MyTable
            boolean deleted = table.removeSelectedRow();

            // Si devuelve false es porque no habia ninguna fila seleccionada
            if (!deleted) {
                JOptionPane.showMessageDialog(this, "Selecciona una fila de la tabla para borrar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            } else {
                // Actualizamos el promedio automaticamente al borrar una nota
                updateAverage.run();
            }
        });

        // Accion al hacer clic en el boton Promedio
        averageButton.addActionListener((event) -> {
            updateAverage.run();
        });

        setVisible(true);
    }
}

package windows;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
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

        // Creamos el panel de abajo para poner los campos de texto y el boton
        MyPanel bottomPanel = new MyPanel(baseTheme, 10, new FlowLayout(FlowLayout.LEFT, 10, 10));

        // Campos de texto para ingresar la materia y la nota
        MyTextField subjectField = new MyTextField("Materia", baseTheme);
        subjectField.setPreferredSize(new Dimension(180, 35));

        MyTextField gradeField = new MyTextField("Nota", baseTheme);
        gradeField.setPreferredSize(new Dimension(100, 35));

        // Boton para agregar la nota a la tabla
        MyButton addButton = new MyButton("Agregar", baseTheme, 10);
        addButton.setPreferredSize(new Dimension(110, 35));

        // Agregamos los componentes al panel de abajo y lo ponemos en SOUTH
        bottomPanel.add(subjectField);
        bottomPanel.add(gradeField);
        bottomPanel.add(addButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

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

            } catch (NumberFormatException ex) {
                // Si no escribio un numero entero valido, mostramos este mensaje
                JOptionPane.showMessageDialog(this, "La nota debe ser un numero entero.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        setVisible(true);
    }
}

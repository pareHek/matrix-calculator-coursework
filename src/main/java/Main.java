import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Окно для выполнения операций над матрицами из двух файлов. */
public final class Main extends JFrame {
    private final JTextField pathA = new JTextField();
    private final JTextField pathB = new JTextField();
    private final JTextArea viewA = createArea();
    private final JTextArea viewB = createArea();
    private final JTextArea result = createArea();
    private final JLabel status = new JLabel("Выберите два файла и загрузите матрицы.");
    private Matrix matrixA;
    private Matrix matrixB;

    public Main() {
        super("Матричный калькулятор");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 600));
        setSize(1000, 720);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(root);
        DocumentListener changed = new DocumentListener() {
            public void insertUpdate(DocumentEvent event) { invalidateMatrices(); }
            public void removeUpdate(DocumentEvent event) { invalidateMatrices(); }
            public void changedUpdate(DocumentEvent event) { invalidateMatrices(); }
        };
        pathA.getDocument().addDocumentListener(changed);
        pathB.getDocument().addDocumentListener(changed);
        JPanel paths = new JPanel(new GridLayout(2, 1, 4, 6));
        paths.add(pathRow("Файл A:", pathA));
        paths.add(pathRow("Файл B:", pathB));
        root.add(paths, BorderLayout.NORTH);
        JPanel center = new JPanel(new GridLayout(1, 3, 8, 0));
        center.add(box("Матрица A", viewA));
        center.add(box("Матрица B", viewB));
        center.add(box("Результат", result));
        root.add(center, BorderLayout.CENTER);
        JPanel controls = new JPanel(new BorderLayout(0, 8));
        JPanel actions = new JPanel(new GridLayout(2, 3, 6, 6));
        addAction(actions, "Загрузить матрицы", this::loadMatrices);
        addAction(actions, "A + B", () -> calculate("A + B", (a, b) -> a.add(b).toString()));
        addAction(actions, "A - B", () -> calculate("A - B", (a, b) -> a.subtract(b).toString()));
        addAction(actions, "A × B", () -> calculate("A × B", (a, b) -> a.multiply(b).toString()));
        addAction(actions, "Определитель A", () -> calculate("det(A)", (a, b) -> Matrix.format(a.determinant())));
        addAction(actions, "Определитель B", () -> calculate("det(B)", (a, b) -> Matrix.format(b.determinant())));
        controls.add(actions, BorderLayout.CENTER);
        controls.add(status, BorderLayout.SOUTH);
        root.add(controls, BorderLayout.SOUTH);
    }

    private static JTextArea createArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        area.setMargin(new java.awt.Insets(8, 8, 8, 8));
        return area;
    }

    private static JPanel box(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private JPanel pathRow(String label, JTextField field) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.add(new JLabel(label), BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        JButton browse = new JButton("Обзор...");
        browse.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
                field.setText(chooser.getSelectedFile().getAbsolutePath());
        });
        row.add(browse, BorderLayout.EAST);
        return row;
    }

    private static void addAction(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        panel.add(button);
    }

    private void invalidateMatrices() {
        matrixA = null; matrixB = null;
        viewA.setText(""); viewB.setText(""); result.setText("");
        status.setForeground(Color.DARK_GRAY);
        status.setText("Пути изменены. Загрузите матрицы заново.");
    }

    private void loadMatrices() {
        try {
            if (pathA.getText().trim().isEmpty() || pathB.getText().trim().isEmpty())
                throw new IOException("Укажите оба файла.");
            Matrix a = Matrix.read(Path.of(pathA.getText().trim()));
            Matrix b = Matrix.read(Path.of(pathB.getText().trim()));
            matrixA = a; matrixB = b;
            viewA.setText(a.toString()); viewB.setText(b.toString());
            result.setText("");
            status.setForeground(new Color(20, 85, 40));
            status.setText("Загружены матрицы A: " + a.rows() + " × " + a.columns()
                    + "; B: " + b.rows() + " × " + b.columns() + ".");
        } catch (IOException | InvalidPathException ex) {
            matrixA = null; matrixB = null;
            viewA.setText(""); viewB.setText(""); result.setText("");
            showError("Не удалось загрузить матрицы: " + ex.getMessage());
        }
    }

    private interface Operation { String run(Matrix a, Matrix b); }
    private void calculate(String label, Operation operation) {
        if (matrixA == null || matrixB == null) {
            showError("Сначала загрузите обе матрицы.");
            return;
        }
        try {
            String value = operation.run(matrixA, matrixB);
            result.setText(label + ":\n\n" + value);
            status.setForeground(new Color(20, 85, 40));
            status.setText("Выполнена операция " + label + ".");
        } catch (IllegalArgumentException ex) {
            result.setText("");
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        status.setForeground(new Color(160, 30, 30));
        status.setText(message);
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}

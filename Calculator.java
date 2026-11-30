import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Calculator extends JFrame implements ActionListener {

    private final JTextField display = new JTextField();

    // Button labels in the order they appear (5 rows x 4 columns)
    private final String[] labels = {
        "B",  "C",  "1/x", "sqrt",
        "7",  "8",  "9",   "/",
        "4",  "5",  "6",   "*",
        "1",  "2",  "3",   "-",
        "0",  ".",  "+",   "="
    };

    public Calculator() {
        super("Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);   // replaces the WindowListener
        setLayout(new BorderLayout(5, 5));
        getContentPane().setBackground(Color.CYAN); // frame colour must be set on the content pane

        display.setFont(new Font("SansSerif", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setPreferredSize(new Dimension(400, 50));
        add(display, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(5, 4, 3, 3));
        buttons.setOpaque(false);
        for (String label : labels) {
            JButton btn = new JButton(label);
            btn.setFont(new Font("SansSerif", Font.BOLD, 18));
            btn.addActionListener(this);
            buttons.add(btn);
        }
        add(buttons, BorderLayout.CENTER);

        setSize(400, 420);
        setLocation(100, 100);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();
        String text = display.getText();

        if (text.equals("Error")) {       // clear the old error before new input
            text = "";
            display.setText("");
        }

        try {
            switch (cmd) {
                case "B":
                    if (!text.isEmpty()) {
                        display.setText(text.substring(0, text.length() - 1));
                    }
                    break;
                case "C":
                    display.setText("");
                    break;
                case "1/x":
                    if (!text.isEmpty()) {
                        double d = Double.parseDouble(text);
                        if (d == 0) throw new ArithmeticException("Cannot divide by zero");
                        display.setText(format(1 / d));
                    }
                    break;
                case "sqrt":
                    if (!text.isEmpty()) {
                        double d = Double.parseDouble(text);
                        if (d < 0) throw new ArithmeticException("Negative number");
                        display.setText(format(Math.sqrt(d)));
                    }
                    break;
                case "=":
                    if (!text.isEmpty()) {
                        display.setText(format(evaluate(text)));
                    }
                    break;
                default:                  // digits, ".", + - * /
                    display.setText(text + cmd);
            }
        } catch (Exception ex) {
            display.setText("Error");
        }
    }

    // Shows 8 instead of 8.0 for whole numbers
    private static String format(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw new ArithmeticException("Invalid result");
        }
        if (d == Math.floor(d) && Math.abs(d) < 1e15) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    // Our own expression evaluator (follows BODMAS: * and / before + and -)
    static double evaluate(String expression) {
        return new Parser(expression).parse();
    }

    private static class Parser {
        private final String s;
        private int pos = 0;

        Parser(String s) { this.s = s; }

        double parse() {
            double value = expression();
            if (pos < s.length()) {
                throw new IllegalArgumentException("Unexpected character");
            }
            return value;
        }

        // expression = term { (+|-) term }
        private double expression() {
            double value = term();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '+')      { pos++; value += term(); }
                else if (c == '-') { pos++; value -= term(); }
                else break;
            }
            return value;
        }

        // term = factor { (*|/) factor }
        private double term() {
            double value = factor();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '*') {
                    pos++;
                    value *= factor();
                } else if (c == '/') {
                    pos++;
                    double divisor = factor();
                    if (divisor == 0) throw new ArithmeticException("Divide by zero");
                    value /= divisor;
                } else break;
            }
            return value;
        }

        // factor = [-] number
        private double factor() {
            if (pos < s.length() && s.charAt(pos) == '-') {
                pos++;
                return -factor();
            }
            int start = pos;
            while (pos < s.length()
                    && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) throw new IllegalArgumentException("Number expected");
            return Double.parseDouble(s.substring(start, pos));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator().setVisible(true));
    }
}

package dev.lzzgabriel.javagraph;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.IntStream;

public class GraphFrame extends JFrame {

    // width and height-related properties
    final int width = 800; final int halfWidth = width / 2;
    final BigDecimal bWidth = BigDecimal.valueOf(width);
    final int height = 800; final int halfHeight = height / 2;
    final BigDecimal bHeight = BigDecimal.valueOf(height);
    final int scale = 10;
    final BigDecimal bScale = BigDecimal.valueOf(scale);

    /**
     * Instead of calculating a y for each x pixel, we instead calculate carthesian coordinates of {@code x} and {@code f(x)} (or y).
     * That way, we use each coordinate with its immediate neighbor to draw a Line2D, thus creating a smoother line.
     */
    int[][] calculatedCoordinates;

    public void start() {
        setSize(width + 10, height + 100); // small offsets for UI

        setLayout(new BorderLayout());

        var carthesianPanel = new JPanel(){
            @Override
            public void paint(Graphics g) {
                super.paint(g);

                var g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                drawCarthesianLines(g2d);

                if (calculatedCoordinates == null) {
                    return;
                }

                g2d.setColor(Color.RED);

                // nullability can also come from functions that return Infinite/NaN for certain values, such as the
                // logarithmic function for negative or zero input values
                int[] lastCoordinates = null;
                for (int[] coordinates : calculatedCoordinates) {
                    if (lastCoordinates != null) {
                        int x0 = lastCoordinates[0], y0 = lastCoordinates[1];
                        int x1 = coordinates[0], y1 = coordinates[1];
                        g2d.draw(new Line2D.Double(x0, y0, x1, y1));
                    }
                    lastCoordinates = coordinates;
                }
            }
        };

        var formulaField = new JTextField();
        formulaField.setEnabled(false);

        add(carthesianPanel, BorderLayout.CENTER);
        add(new JPanel(){{
            setLayout(new BorderLayout());
            var functionCombo = new JComboBox<MathFunctions>(){{
                for (var value : MathFunctions.values()) {
                    addItem(value);
                }
            }};
            functionCombo.addActionListener(e -> {
                if (functionCombo.getSelectedItem() == MathFunctions.Custom) {
                    formulaField.setEnabled(true);
                } else {
                    formulaField.setEnabled(false);
                }
            });
            add(functionCombo, BorderLayout.NORTH);
            add(new JButton("Calc"){{
                addActionListener(_ -> {
                    calculatedCoordinates = IntStream.range(0, width + 1)
                            .parallel()
                            .mapToObj(x -> {
                                var theFunction = (MathFunctions) functionCombo.getSelectedItem();
                                if (theFunction == MathFunctions.Custom) {
                                    CustomMathFunction.parseFunction(formulaField.getText());
                                }
                                if (theFunction == null) {
                                    throw new RuntimeException("COULD NOT DERIVE FUNCTION");
                                }
                                var y = theFunction.f(normalizeX(x));
                                if (y.isNaN() || y.isInfinite()) {
                                    return null;
                                }
                                return new int[]{x, specifyY(y)};
                            })
                            .toList().toArray(new int[][]{});
                    SwingUtilities.invokeLater(carthesianPanel::repaint);
                });
            }}, BorderLayout.CENTER);
            add(formulaField, BorderLayout.SOUTH);
        }}, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    double normalizeX(int x) {
        double normalized = new BigDecimal((double) x)
                .divide(bWidth, 20, RoundingMode.HALF_EVEN)
                .multiply(bScale).multiply(new BigDecimal(2))
                .subtract(bScale)
                .doubleValue();
        //IO.println("x: " + x + " normalized to: " + normalized);
        return normalized;
    }

    int specifyY(double y) {
        print("y: " + y + "\n");
        try {
            int specified = height - new BigDecimal(y).add(bScale)
                    .divide(bScale.multiply(new BigDecimal(2)), 20, RoundingMode.HALF_EVEN)
                    .multiply(bHeight)
                    .intValue();
            print(" specified to: " + specified + "\n");
            return specified;
        } catch (Exception e) {
            print("\n" + e + "\n");
            e.printStackTrace();
            throw e;
        }
    }

    void drawCarthesianLines(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.draw(new Line2D.Double(0.0, halfHeight, width, halfHeight));
        g2d.draw(new Line2D.Double(halfWidth, 0, halfWidth, height));
        for (int i = -scale; i <= scale; i++) {
            int x = (width / 2 + width / 2 / scale * i);
            int y = height - (height / 2 + height / 2 / scale * i);
            g2d.drawString(String.valueOf(i), x, height / 2);
            g2d.drawString(String.valueOf(i), width / 2, y);
        }
    }

    void print(Object o) {
        IO.print("[" + Thread.currentThread().getName() + "] " + o.toString());
    }

}

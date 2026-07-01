package dev.lzzgabriel.javagraph;

import java.util.Random;

public class UnidimensionalNoise {
    private static final int PERMUTATION_SIZE = 256;
    private final int[] permutation = new int[PERMUTATION_SIZE * 2];

    // Initialize with a default seed
    public UnidimensionalNoise() {
        this(System.nanoTime());
    }

    // Initialize with a specific seed for reproducible noise maps
    public UnidimensionalNoise(long seed) {
        int[] source = new int[PERMUTATION_SIZE];
        for (int i = 0; i < PERMUTATION_SIZE; i++) {
            source[i] = i;
        }

        // Shuffle using the provided seed
        Random rand = new Random(seed);
        for (int i = PERMUTATION_SIZE - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int temp = source[i];
            source[i] = source[j];
            source[j] = temp;
        }

        // Duplicate the permutation array to eliminate overflow handling boundary checks
        for (int i = 0; i < PERMUTATION_SIZE * 2; i++) {
            permutation[i] = source[i % PERMUTATION_SIZE];
        }
    }

    /**
     * Computes 1D Perlin Noise at coordinate x.
     * @param x The input coordinate (typically incremented smoothly over time or space)
     * @return A value between -1.0 and 1.0
     */
    public double eval(double x) {
        // Find the bounding integer coordinates
        int x0 = (int) Math.floor(x);
        int x1 = x0 + 1;

        // Calculate distance inside the grid cell [0.0, 1.0]
        double tx = x - x0;

        // Apply Perlin's fade function to achieve smooth transitions
        double fadeX = fade(tx);

        // Map integer boundaries to permutation indices (wrap at 255)
        int h0 = permutation[x0 & 255];
        int h1 = permutation[x1 & 255];

        // Compute pseudo-random gradients for boundaries (-1 or 1)
        double g0 = grad(h0);
        double g1 = grad(h1);

        // Extrapolate the distance vectors from the boundary nodes
        double v0 = g0 * tx;       // Distance vector from left boundary is tx
        double v1 = g1 * (tx - 1); // Distance vector from right boundary is tx - 1

        // Linearly interpolate the values using the faded weight
        return lerp(fadeX, v0, v1);
    }

    // Smoothstep/Fade curve: 6t^5 - 15t^4 + 10t^3
    private double fade(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    // Pure 1D linear interpolation
    private double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    // Determines gradient direction: returns -1 or 1 based on hash bit
    private double grad(int hash) {
        return (hash & 1) == 0 ? 1.0 : -1.0;
    }
}

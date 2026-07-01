package dev.lzzgabriel.javagraph;

import java.util.function.Function;

public enum MathFunctions {

    Linear(x -> x),
    Square(x -> Math.pow(x, 2)),
    Cubic(x -> Math.pow(x, 3)),
    SquareRoot(Math::sqrt),
    Sin(Math::sin),
    Cos(Math::cos),
    Tan(Math::tan),
    Logarithmic(Math::log),
    NoiseAI(x -> new UnidimensionalNoise().eval(x)),
    Custom(CustomMathFunction.functionPointer);

    private final Function<Double, Double> function;

    MathFunctions(Function<Double, Double> function) {
        this.function = function;
    }

    public Double f(double x) {
        return function.apply(x);
    }

}

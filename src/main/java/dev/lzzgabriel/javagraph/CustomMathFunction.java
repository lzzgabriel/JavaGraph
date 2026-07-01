package dev.lzzgabriel.javagraph;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

public class CustomMathFunction {

    public static Function<Double, Double> trueFunction;
    public static Function<Double, Double> functionPointer = x -> trueFunction != null ? trueFunction.apply(x) : null;

//    static void main() {
//        parseFunction("2x^10+2x^8-x^5");
//        IO.println(function.apply(2d));
//    }

    public static void parseFunction(String formula) {

        List<Token> tokenList = new ArrayList<>();

        var tokenPattern = Pattern.compile("(-?(?:0\\.)?\\d*[*]?)?x(\\^(?:0\\.)?\\d*)?");
        var matcher = tokenPattern.matcher(formula);
        while (matcher.find()) {
            var token = new Token();
            if (matcher.group(1) != null && !matcher.group(1).isEmpty()) {
                if (matcher.group(1).contains("-")) {
                    String str = matcher.group(1).replace("-", "").replace("*", "");
                    if (str.isEmpty()) {
                        token.factor = -1;
                    } else {
                        token.factor = - Double.parseDouble(str);
                    }
                } else {
                    token.factor = Double.parseDouble(matcher.group(1).replace("*", ""));
                }
            } else {
                token.factor = 1;
            }
            if (matcher.group(2) != null && !matcher.group(2).isEmpty()) {
                token.exponent = Double.parseDouble(matcher.group(2).replace("^", ""));
            } else {
                token.exponent = 1;
            }
            tokenList.add(token);
        }

        trueFunction = x -> {
            var result = BigDecimal.ZERO;
            for (var token : tokenList) {
                var tokenValue = new BigDecimal(x);
                tokenValue = tokenValue.pow((int) token.exponent);
                tokenValue = tokenValue.multiply(new BigDecimal(token.factor));
                result = result.add(tokenValue);
            }
            return result.doubleValue();
        };
    }

    static class Token {

        private double factor;
        private double exponent;

    }

}
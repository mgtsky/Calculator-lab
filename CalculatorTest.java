package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Your tests for the Calculator class.
 * <p>
 * Write at least one test for every rule in the specification (the JavaDoc in Calculator.java).
 * Above every test, write a short comment explaining WHY you test this case.
 */
class CalculatorTest {

    private static final double DELTA = 1e-9;

    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    // =====================================================================
    // add
    // =====================================================================

    // Example "happy path" test: adding two positive numbers.
    @Test
    void addReturnsSumOfTwoPositiveNumbers() {
        assertEquals(5.0, calculator.add(2.0, 3.0), DELTA);
    }

    // Sum must work for every sign combination and with zero (neutral element).
    // Mixed signs catch implementations that use subtraction or Math.abs by mistake.
    @ParameterizedTest
    @CsvSource({
            "-2, -3, -5",
            "-2, 5, 3",
            "2, -5, -3",
            "7, 0, 7",
            "0, 7, 7",
            "0, 0, 0"
    })
    void addHandlesSignsAndZero(double a, double b, double expected) {
        assertEquals(expected, calculator.add(a, b), DELTA);
    }

    // Arguments are doubles, so decimals must not be truncated (e.g. by an int cast).
    // 0.1 + 0.2 is not exactly 0.3 in binary, which is why the delta is needed.
    @Test
    void addKeepsDecimalPart() {
        assertAll(
                () -> assertEquals(0.3, calculator.add(0.1, 0.2), DELTA),
                () -> assertEquals(4.0, calculator.add(1.5, 2.5), DELTA),
                () -> assertEquals(-0.25, calculator.add(0.25, -0.5), DELTA)
        );
    }

    // =====================================================================
    // subtract
    // =====================================================================

    // Typical case from the specification.
    @Test
    void subtractReturnsDifference() {
        assertEquals(2.0, calculator.subtract(5, 3), DELTA);
    }

    // Subtraction is NOT commutative: a - b must differ from b - a.
    // Swapped arguments (b - a) would give +2 here instead of -2.
    @Test
    void subtractRespectsArgumentOrder() {
        assertEquals(-2.0, calculator.subtract(3, 5), DELTA);
    }

    // Negatives, zero on either side and decimals.
    // "0 - 4" catches swapped order, "7 - 0" checks the neutral element,
    // "2.5 - 0.5" catches integer truncation.
    @ParameterizedTest
    @CsvSource({
            "-3, -5, 2",
            "-3, 5, -8",
            "3, -5, 8",
            "0, 4, -4",
            "7, 0, 7",
            "4, 4, 0",
            "2.5, 0.5, 2",
            "0.3, 0.1, 0.2"
    })
    void subtractHandlesSignsZeroAndDecimals(double a, double b, double expected) {
        assertEquals(expected, calculator.subtract(a, b), DELTA);
    }

    // =====================================================================
    // multiply
    // =====================================================================

    // Typical case. 3 * 4 = 12 is chosen because 3 + 4 = 7, so an addition bug is visible
    // (2 * 2 would NOT detect it, because 2 + 2 = 4 as well).
    @Test
    void multiplyReturnsProduct() {
        assertEquals(12.0, calculator.multiply(3, 4), DELTA);
    }

    // Sign rules (minus * minus = plus), multiplication by zero and by one,
    // and decimals (0.5 * 0.5 = 0.25 is smaller than both factors).
    @ParameterizedTest
    @CsvSource({
            "-3, 4, -12",
            "3, -4, -12",
            "-3, -4, 12",
            "5, 0, 0",
            "0, -5, 0",
            "7, 1, 7",
            "2.5, 4, 10",
            "0.5, 0.5, 0.25"
    })
    void multiplyHandlesSignsZeroOneAndDecimals(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // =====================================================================
    // divide
    // =====================================================================

    // Typical case from the specification: the result is not an integer,
    // so integer division (7 / 2 = 3) would be detected.
    @Test
    void divideReturnsQuotientWithFraction() {
        assertEquals(3.5, calculator.divide(7, 2), DELTA);
    }

    // Order of arguments, signs, zero as dividend (allowed!), dividing by a fraction
    // (1 / 0.5 = 2 - would crash if the divisor was cast to int) and a repeating decimal.
    @ParameterizedTest
    @CsvSource({
            "10, 2, 5",
            "2, 10, 0.2",
            "-9, 3, -3",
            "9, -3, -3",
            "-9, -3, 3",
            "0, 5, 0",
            "1, 0.5, 2",
            "1, 3, 0.3333333333333333"
    })
    void divideHandlesOrderSignsAndDecimals(double a, double b, double expected) {
        assertEquals(expected, calculator.divide(a, b), DELTA);
    }

    // A very small, but non-zero divisor is legal. This catches an implementation that
    // treats "almost zero" (e.g. |b| < 1e-9) as zero and throws.
    @Test
    void divideBySmallNonZeroNumberIsAllowed() {
        assertEquals(1e10, calculator.divide(1, 1e-10), 1e-3);
    }

    // Division by zero is mathematically undefined -> IllegalArgumentException
    // (Java alone would silently return Infinity, so the method must check it).
    // Negative and positive dividends are both checked (+Infinity and -Infinity).
    @ParameterizedTest
    @ValueSource(doubles = {5, -5, 0.5})
    void divideByZeroThrowsIllegalArgument(double a) {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(a, 0));
    }

    // 0 / 0 is undefined too. Java would return NaN here (not Infinity),
    // so an implementation that only checks for an infinite result would miss it.
    @Test
    void divideZeroByZeroThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(0, 0));
    }

    // =====================================================================
    // power
    // =====================================================================

    // Typical case from the specification.
    @Test
    void powerReturnsBaseRaisedToExponent() {
        assertEquals(8.0, calculator.power(2, 3), DELTA);
    }

    // Positive exponents: larger values, decimal base, negative base with odd and even
    // exponent (sign of the result), zero base, exponent 1 (returns the base itself)
    // and base 1. "3^2 = 9" catches swapped base/exponent (2^3 = 8).
    @ParameterizedTest
    @CsvSource({
            "2, 10, 1024",
            "3, 2, 9",
            "1.5, 2, 2.25",
            "-2, 3, -8",
            "-2, 2, 4",
            "0, 5, 0",
            "7, 1, 7",
            "1, 100, 1"
    })
    void powerWithPositiveExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // Anything (also a negative number or a fraction) to the power of 0 is 1.
    // This is a boundary: a loop that starts at the wrong value would fail here.
    @ParameterizedTest
    @ValueSource(doubles = {5, -3, 0.5, 1})
    void powerWithZeroExponentReturnsOne(double base) {
        assertEquals(1.0, calculator.power(base, 0), DELTA);
    }

    // Negative exponents are allowed by the signature (int) and mean 1 / base^|exponent|.
    // A simple "for (i < exponent)" loop would wrongly return 1 here.
    @ParameterizedTest
    @CsvSource({
            "2, -2, 0.25",
            "10, -1, 0.1",
            "-2, -1, -0.5",
            "-2, -2, 0.25",
            "0.5, -2, 4"
    })
    void powerWithNegativeExponent(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // 0 to a negative power = 1 / 0, which is undefined -> IllegalArgumentException.
    // (Math.pow would return Infinity without any exception.)
    @ParameterizedTest
    @ValueSource(ints = {-1, -2, -5})
    void powerZeroToNegativeExponentThrowsIllegalArgument(int exponent) {
        assertThrows(IllegalArgumentException.class, () -> calculator.power(0, exponent));
    }

    // =====================================================================
    // sqrt
    // =====================================================================

    // Typical case from the specification.
    @Test
    void sqrtOfPerfectSquare() {
        assertEquals(4.0, calculator.sqrt(16), DELTA);
    }

    // Irrational result, zero (boundary: the smallest legal argument - it must NOT throw),
    // one, and fractions (the root of a number < 1 is bigger than the number).
    @ParameterizedTest
    @CsvSource({
            "2, 1.4142135623730951",
            "0, 0",
            "1, 1",
            "0.25, 0.5",
            "6.25, 2.5"
    })
    void sqrtOfNonNegativeNumbers(double x, double expected) {
        assertEquals(expected, calculator.sqrt(x), DELTA);
    }

    // The square root of a negative number is not a real number -> IllegalArgumentException.
    // A tiny negative value checks that the boundary is exactly 0 (no tolerance),
    // and -4 catches the "sqrt(|x|)" bug, which would return 2 instead of throwing.
    @ParameterizedTest
    @ValueSource(doubles = {-4, -1, -0.25, -1e-12})
    void sqrtOfNegativeNumberThrowsIllegalArgument(double x) {
        assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(x));
    }

    // =====================================================================
    // factorial
    // =====================================================================

    // Typical case from the specification.
    @Test
    void factorialOfFive() {
        assertEquals(120L, calculator.factorial(5));
    }

    // 0! = 1 by definition (empty product) - a classic edge case ("return n" for n <= 1 gives 0).
    // 1! = 1, small values, and 20! - the LARGEST factorial that still fits in a long.
    @ParameterizedTest
    @CsvSource({
            "0, 1",
            "1, 1",
            "2, 2",
            "3, 6",
            "10, 3628800",
            "19, 121645100408832000",
            "20, 2432902008176640000"
    })
    void factorialOfValidNumbers(int n, long expected) {
        assertEquals(expected, calculator.factorial(n));
    }

    // Factorial of a negative number is undefined -> IllegalArgumentException.
    // Also Integer.MIN_VALUE, the most extreme int value.
    @ParameterizedTest
    @ValueSource(ints = {-1, -5, Integer.MIN_VALUE})
    void factorialOfNegativeNumberThrowsIllegalArgument(int n) {
        assertThrows(IllegalArgumentException.class, () -> calculator.factorial(n));
    }

    // 21! exists mathematically but does not fit in a long (Long.MAX_VALUE ~ 9.22e18)
    // -> ArithmeticException. Without a check, the long would silently overflow and
    // return a wrong (even negative) value. 21 is the exact boundary right after 20.
    // Larger values check the overflow is not "wrapped around" into a valid-looking result.
    @ParameterizedTest
    @ValueSource(ints = {21, 22, 25, 66, 100})
    void factorialTooLargeForLongThrowsArithmetic(int n) {
        assertThrows(ArithmeticException.class, () -> calculator.factorial(n));
    }
}

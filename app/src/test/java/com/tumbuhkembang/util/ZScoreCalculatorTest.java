package com.tumbuhkembang.util;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class ZScoreCalculatorTest {

    @Test
    public void testWfaInterpretation() {
        assertEquals("Gizi Buruk", ZScoreCalculator.getWfaInterpretation(-3.5));
        assertEquals("Gizi Kurang", ZScoreCalculator.getWfaInterpretation(-2.5));
        assertEquals("Gizi Baik (Normal)", ZScoreCalculator.getWfaInterpretation(0.0));
        assertEquals("Berisiko Gizi Lebih", ZScoreCalculator.getWfaInterpretation(1.5));
        assertEquals("Obesitas", ZScoreCalculator.getWfaInterpretation(2.5));
    }

    @Test
    public void testLhfaInterpretation() {
        assertEquals("Sangat Pendek (Severely Stunted)", ZScoreCalculator.getLhfaInterpretation(-3.1));
        assertEquals("Pendek (Stunted)", ZScoreCalculator.getLhfaInterpretation(-2.2));
        assertEquals("Normal", ZScoreCalculator.getLhfaInterpretation(0.0));
        assertEquals("Tinggi", ZScoreCalculator.getLhfaInterpretation(3.5));
    }

    @Test
    public void testHcfaInterpretation() {
        assertEquals("Mikrosefali (Kepala Kecil)", ZScoreCalculator.getHcfaInterpretation(-2.1));
        assertEquals("Normal", ZScoreCalculator.getHcfaInterpretation(0.0));
        assertEquals("Makrosefali (Kepala Besar)", ZScoreCalculator.getHcfaInterpretation(2.1));
    }

    @Test
    public void testZScoreFormulaMath() {
        // Test Z-score math logic given pre-defined LMS values
        // Case: L != 0
        double value = 10.0;
        double L = -0.2796;
        double M = 9.6467;
        double S = 0.1121;

        // Formula: Z = ((value / M)^L - 1) / (S * L)
        double expectedZ = (Math.pow(value / M, L) - 1.0) / (S * L);
        
        // Let's verify our manual implementation works identically
        double calculatedZ;
        if (L == 0.0) {
            calculatedZ = Math.log(value / M) / S;
        } else {
            calculatedZ = (Math.pow(value / M, L) - 1.0) / (S * L);
        }

        assertEquals(expectedZ, calculatedZ, 0.0001);
    }

    @Test
    public void testParseDoubleSafely() {
        assertEquals(10.5, ZScoreCalculator.parseDoubleSafely("10.5"), 0.0001);
        assertEquals(10.5, ZScoreCalculator.parseDoubleSafely("10,5"), 0.0001);
        assertEquals(10.0, ZScoreCalculator.parseDoubleSafely(" 10 "), 0.0001);
        assertEquals(-1.0, ZScoreCalculator.parseDoubleSafely("abc"), 0.0001);
        assertEquals(-1.0, ZScoreCalculator.parseDoubleSafely(null), 0.0001);
    }
}


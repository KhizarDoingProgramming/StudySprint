package com.example.studysprint;
import static org.junit.Assert.*;
import com.example.studysprint.data.Calculators;
import org.junit.Test;
public class CalculatorsTest {
    private static final double EPS = 0.001;
    @Test public void gpaWeighted() {
        assertEquals(3.6, Calculators.gpa(new double[]{4.0,3.0}, new double[]{3,2}), EPS);
    }
    @Test public void cgpaCombines() {
        assertEquals(3.5, Calculators.cgpa(3.0, 30, 4.0, 30), EPS);
    }
    @Test public void attendanceAndTarget() {
        assertEquals(75.0, Calculators.attendancePercent(30,40), EPS);
        assertEquals(0, Calculators.classesNeededForTarget(30,40,75));
        assertEquals(40, Calculators.classesNeededForTarget(20,40,75));
    }
    @Test public void finance() {
        assertEquals(2.0, Calculators.currentRatio(200,100), EPS);
        assertEquals(500, Calculators.breakEvenUnits(10000,50,30), EPS);
        assertEquals(40.0, Calculators.profitMargin(100,60), EPS);
        assertEquals(1000, Calculators.simpleInterest(10000,10,1), EPS);
        assertEquals(1210, Calculators.compoundAmount(1000,10,2,1), EPS);
        assertEquals(1000, Calculators.presentValue(1210,10,2), EPS);
        assertEquals(1210, Calculators.futureValue(1000,10,2), EPS);
    }
    @Test public void stats() {
        double[] v={1,2,3,4};
        assertEquals(2.5, Calculators.mean(v), EPS);
        assertEquals(2.5, Calculators.median(v), EPS);
        assertEquals(1.118, Calculators.standardDeviation(v,false), 0.001);
    }
    @Test public void marketing() {
        assertEquals(5.0, Calculators.ctr(50,1000), EPS);
        assertEquals(2.0, Calculators.cpc(100,50), EPS);
        assertEquals(50.0, Calculators.roi(150,100), EPS);
    }
    @Test public void conversions() {
        assertEquals(1.0, Calculators.convert(1000,"m","km"), EPS);
        assertEquals(212.0, Calculators.convert(100,"C","F"), EPS);
        assertEquals(1024.0, Calculators.convert(1,"GB","MB"), EPS);
    }
    @Test(expected = IllegalArgumentException.class)
    public void invalidInputsThrow() { Calculators.breakEvenUnits(100, 20, 30); }
    @Test(expected = IllegalArgumentException.class)
    public void parseRejectsText() { Calculators.parseNumbers("1, two, 3"); }
}

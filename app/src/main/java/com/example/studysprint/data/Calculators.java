package com.example.studysprint.data;
import java.util.ArrayList; import java.util.Collections; import java.util.List;
/** Pure, unit-tested maths for the Student Toolkit. Throws on invalid input. */
public final class Calculators {
    private Calculators() {}
    private static void require(boolean ok, String msg) { if (!ok) throw new IllegalArgumentException(msg); }

    public static double gpa(double[] gradePoints, double[] creditHours) {
        require(gradePoints != null && creditHours != null && gradePoints.length == creditHours.length
                && gradePoints.length > 0, "Enter matching grade points and credit hours.");
        double pts = 0, hrs = 0;
        for (int i = 0; i < gradePoints.length; i++) {
            require(creditHours[i] > 0, "Credit hours must be positive.");
            require(gradePoints[i] >= 0 && gradePoints[i] <= 4.0, "Grade points must be 0.0-4.0.");
            pts += gradePoints[i] * creditHours[i]; hrs += creditHours[i];
        }
        return pts / hrs;
    }
    public static double cgpa(double previousCgpa, double previousCredits, double semesterGpa, double semesterCredits) {
        require(previousCredits >= 0 && semesterCredits > 0, "Credits must be positive.");
        require(previousCgpa >= 0 && previousCgpa <= 4 && semesterGpa >= 0 && semesterGpa <= 4, "GPA must be 0.0-4.0.");
        return (previousCgpa * previousCredits + semesterGpa * semesterCredits) / (previousCredits + semesterCredits);
    }
    public static double attendancePercent(double attended, double total) {
        require(total > 0 && attended >= 0 && attended <= total, "Attended must be between 0 and total classes.");
        return attended / total * 100.0;
    }
    public static int classesNeededForTarget(double attended, double total, double targetPercent) {
        require(total > 0 && targetPercent > 0 && targetPercent < 100, "Target must be 1-99%.");
        if (attendancePercent(attended, total) >= targetPercent) return 0;
        double t = targetPercent / 100.0;
        return (int) Math.ceil((t * total - attended) / (1 - t));
    }
    public static double percentage(double part, double whole) {
        require(whole != 0, "Whole cannot be zero."); return part / whole * 100.0;
    }
    public static double currentRatio(double currentAssets, double currentLiabilities) {
        require(currentLiabilities != 0, "Current liabilities cannot be zero.");
        return currentAssets / currentLiabilities;
    }
    public static double debtToEquity(double totalLiabilities, double equity) {
        require(equity != 0, "Equity cannot be zero."); return totalLiabilities / equity;
    }
    public static double returnOnEquity(double netIncome, double equity) {
        require(equity != 0, "Equity cannot be zero."); return netIncome / equity * 100.0;
    }
    public static double breakEvenUnits(double fixedCosts, double pricePerUnit, double variableCostPerUnit) {
        require(pricePerUnit > variableCostPerUnit, "Price must exceed variable cost per unit.");
        require(fixedCosts >= 0, "Fixed costs cannot be negative.");
        return fixedCosts / (pricePerUnit - variableCostPerUnit);
    }
    public static double profitMargin(double revenue, double costs) {
        require(revenue != 0, "Revenue cannot be zero."); return (revenue - costs) / revenue * 100.0;
    }
    public static double markup(double cost, double price) {
        require(cost != 0, "Cost cannot be zero."); return (price - cost) / cost * 100.0;
    }
    public static double simpleInterest(double principal, double annualRatePercent, double years) {
        require(principal >= 0 && years >= 0, "Principal and years cannot be negative.");
        return principal * annualRatePercent / 100.0 * years;
    }
    public static double compoundAmount(double principal, double annualRatePercent, double years, int compoundsPerYear) {
        require(principal >= 0 && years >= 0 && compoundsPerYear > 0, "Invalid compound interest inputs.");
        return principal * Math.pow(1 + annualRatePercent / 100.0 / compoundsPerYear, compoundsPerYear * years);
    }
    public static double presentValue(double futureValue, double annualRatePercent, double years) {
        require(years >= 0, "Years cannot be negative.");
        return futureValue / Math.pow(1 + annualRatePercent / 100.0, years);
    }
    public static double futureValue(double presentValue, double annualRatePercent, double years) {
        require(years >= 0, "Years cannot be negative.");
        return presentValue * Math.pow(1 + annualRatePercent / 100.0, years);
    }
    public static double mean(double[] values) {
        require(values != null && values.length > 0, "Enter at least one value.");
        double s = 0; for (double v : values) s += v; return s / values.length;
    }
    public static double median(double[] values) {
        require(values != null && values.length > 0, "Enter at least one value.");
        List<Double> list = new ArrayList<>(); for (double v : values) list.add(v);
        Collections.sort(list); int n = list.size();
        return n % 2 == 1 ? list.get(n / 2) : (list.get(n / 2 - 1) + list.get(n / 2)) / 2.0;
    }
    public static double standardDeviation(double[] values, boolean sample) {
        require(values != null && values.length > (sample ? 1 : 0), "Not enough values.");
        double m = mean(values), s = 0;
        for (double v : values) s += (v - m) * (v - m);
        return Math.sqrt(s / (sample ? values.length - 1 : values.length));
    }
    public static double ctr(double clicks, double impressions) {
        require(impressions > 0, "Impressions must be positive."); return clicks / impressions * 100.0;
    }
    public static double cpc(double spend, double clicks) {
        require(clicks > 0, "Clicks must be positive."); return spend / clicks;
    }
    public static double roi(double gain, double cost) {
        require(cost != 0, "Cost cannot be zero."); return (gain - cost) / cost * 100.0;
    }
    public static double conversionRate(double conversions, double visitors) {
        require(visitors > 0, "Visitors must be positive."); return conversions / visitors * 100.0;
    }
    public static double convert(double value, String from, String to) {
        // length to metres, mass to kg, data to MB, temperature handled separately
        java.util.Map<String, Double> f = new java.util.HashMap<>();
        f.put("m",1.0); f.put("km",1000.0); f.put("cm",0.01); f.put("mm",0.001);
        f.put("mi",1609.344); f.put("ft",0.3048); f.put("in",0.0254);
        f.put("kg",1.0); f.put("g",0.001); f.put("lb",0.45359237);
        f.put("MB",1.0); f.put("GB",1024.0); f.put("KB",1.0/1024); f.put("TB",1048576.0);
        if ("C".equals(from) && "F".equals(to)) return value * 9.0/5.0 + 32;
        if ("F".equals(from) && "C".equals(to)) return (value - 32) * 5.0/9.0;
        require(f.containsKey(from) && f.containsKey(to), "Unsupported unit conversion.");
        return value * f.get(from) / f.get(to);
    }
    public static double[] parseNumbers(String text) {
        require(text != null && !text.trim().isEmpty(), "Enter numbers separated by commas or spaces.");
        String[] parts = text.trim().split("[,\\s]+");
        double[] out = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try { out[i] = Double.parseDouble(parts[i]); }
            catch (NumberFormatException e) { throw new IllegalArgumentException("Not a number: " + parts[i]); }
        }
        return out;
    }
}

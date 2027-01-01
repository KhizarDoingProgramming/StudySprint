package com.example.studysprint.data;
/**
 * Transparent SM-2-style scheduling. Quality 0-5 (0 blackout, 3 recalled
 * with difficulty, 5 perfect). No claim of AI: it is ordinary scheduling.
 */
public final class SpacedRepetition {
    private SpacedRepetition() {}
    public static final class Result {
        public final double ease; public final int repetitions, intervalDays;
        Result(double e, int r, int i) { ease=e; repetitions=r; intervalDays=i; }
    }
    public static Result review(double ease, int repetitions, int intervalDays, int quality) {
        if (quality < 0 || quality > 5) throw new IllegalArgumentException("Quality must be 0-5.");
        double newEase = ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        if (newEase < 1.3) newEase = 1.3;
        if (quality < 3) return new Result(newEase, 0, 1);
        int reps = repetitions + 1;
        int interval;
        if (reps == 1) interval = 1;
        else if (reps == 2) interval = 6;
        else interval = Math.max(1, (int) Math.round(intervalDays * newEase));
        return new Result(newEase, reps, interval);
    }
    public static int masteryPercent(int repetitions, int intervalDays) {
        if (repetitions <= 0) return 0;
        int score = Math.min(60, repetitions * 12) + Math.min(40, intervalDays);
        return Math.min(100, score);
    }
}

package com.example.studysprint.data;
import java.util.ArrayList; import java.util.LinkedHashMap; import java.util.List; import java.util.Map;
public final class QuizScoring {
    private QuizScoring() {}
    public static int score(List<Integer> answers, List<Integer> correct) {
        if (answers == null || correct == null || answers.size() != correct.size())
            throw new IllegalArgumentException("Answers and key must match.");
        int s = 0; for (int i = 0; i < answers.size(); i++)
            if (answers.get(i) != null && answers.get(i).equals(correct.get(i))) s++;
        return s;
    }
    public static double percent(int score, int total) {
        if (total <= 0) throw new IllegalArgumentException("No questions.");
        return score * 100.0 / total;
    }
    /** Topics with at least one wrong answer, most-missed first. */
    public static List<String> weakTopics(List<String> topics, List<Integer> answers, List<Integer> correct) {
        Map<String,Integer> missed = new LinkedHashMap<>();
        for (int i = 0; i < topics.size(); i++) {
            if (answers.get(i) == null || !answers.get(i).equals(correct.get(i))) {
                String t = topics.get(i) == null || topics.get(i).isEmpty() ? "General" : topics.get(i);
                missed.put(t, missed.containsKey(t) ? missed.get(t)+1 : 1);
            }
        }
        List<Map.Entry<String,Integer>> entries = new ArrayList<>(missed.entrySet());
        entries.sort((a,b) -> b.getValue().compareTo(a.getValue()));
        List<String> out = new ArrayList<>();
        for (Map.Entry<String,Integer> e : entries) out.add(e.getKey());
        return out;
    }
}

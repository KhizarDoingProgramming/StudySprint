package com.example.studysprint;
import static org.junit.Assert.*;
import com.example.studysprint.data.QuizScoring;
import com.example.studysprint.data.SpacedRepetition;
import org.junit.Test;
import java.util.Arrays; import java.util.List;
public class StudyLogicTest {
    @Test public void srsProgression() {
        SpacedRepetition.Result r1 = SpacedRepetition.review(2.5,0,0,5);
        assertEquals(1, r1.repetitions); assertEquals(1, r1.intervalDays);
        SpacedRepetition.Result r2 = SpacedRepetition.review(r1.ease,1,1,4);
        assertEquals(2, r2.repetitions); assertEquals(6, r2.intervalDays);
        SpacedRepetition.Result r3 = SpacedRepetition.review(r2.ease,2,6,4);
        assertTrue(r3.intervalDays > 6);
    }
    @Test public void srsFailureResets() {
        SpacedRepetition.Result r = SpacedRepetition.review(2.5,5,30,1);
        assertEquals(0, r.repetitions); assertEquals(1, r.intervalDays);
        assertTrue(r.ease >= 1.3);
    }
    @Test public void quizScoringAndWeakTopics() {
        List<Integer> answers = Arrays.asList(0,1,2,3);
        List<Integer> correct = Arrays.asList(0,2,2,1);
        assertEquals(2, QuizScoring.score(answers, correct));
        assertEquals(50.0, QuizScoring.percent(2,4), 0.001);
        List<String> weak = QuizScoring.weakTopics(
            Arrays.asList("SQL","Joins","SQL","Keys"), answers, correct);
        assertEquals(2, weak.size());
        assertTrue(weak.contains("Joins")); assertTrue(weak.contains("Keys"));
    }
    @Test public void questionBankIntegrity() {
        assertTrue(com.example.studysprint.data.QuestionBank.questions().size() >= 40);
        for (com.example.studysprint.data.QuestionBank.Question q
                : com.example.studysprint.data.QuestionBank.questions()) {
            assertEquals(4, q.options.length);
            assertTrue(q.correctIndex >= 0 && q.correctIndex <= 3);
            assertFalse(q.question.trim().isEmpty());
            assertFalse(q.explanation.trim().isEmpty());
        }
    }
}

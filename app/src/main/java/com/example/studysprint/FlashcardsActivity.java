package com.example.studysprint;
import android.app.AlertDialog; import android.os.Bundle; import android.view.View;
import android.widget.EditText; import android.widget.LinearLayout; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.example.studysprint.data.SpacedRepetition;
import com.example.studysprint.data.model.Flashcard;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.StudyRepository;
import java.util.ArrayList; import java.util.List;
/** Phase 7: flashcards with transparent SM-2-style spaced repetition. */
public class FlashcardsActivity extends AppCompatActivity {
    private StudyRepository repo; private String email;
    private List<Flashcard> queue = new ArrayList<>();
    private int index, reviewed; private boolean flipped;
    private TextView tvMeta, tvSide, tvText; private View rowQuality;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_flashcards);
        email = UserManager.getLoggedInUserEmail(this);
        repo = new StudyRepository(this);
        Toolbar toolbar = findViewById(R.id.toolbarCards);
        toolbar.setNavigationOnClickListener(v -> finish());
        tvMeta = findViewById(R.id.tvCardMeta); tvSide = findViewById(R.id.tvCardSide);
        tvText = findViewById(R.id.tvCardText); rowQuality = findViewById(R.id.rowQuality);
        findViewById(R.id.cardFlash).setOnClickListener(v -> flip());
        findViewById(R.id.btnQualityHard).setOnClickListener(v -> grade(2));
        findViewById(R.id.btnQualityGood).setOnClickListener(v -> grade(4));
        findViewById(R.id.btnQualityEasy).setOnClickListener(v -> grade(5));
        findViewById(R.id.btnAddCard).setOnClickListener(v -> showAddDialog());
        findViewById(R.id.btnAllCards).setOnClickListener(v -> showAllCards());
        loadQueue();
    }
    private void loadQueue() {
        repo.loadFlashcards(email, true, new BaseRepository.Callback<List<Flashcard>>() {
            public void onSuccess(List<Flashcard> cards) {
                queue = cards; index = 0; reviewed = 0; flipped = false; render();
            }
            public void onError(String m) { toast(m); }
        });
    }
    private void render() {
        if (index >= queue.size()) {
            tvMeta.setText(getString(R.string.flashcards_done_meta, reviewed));
            tvSide.setText("🎉");
            tvText.setText(queue.isEmpty() && reviewed == 0
                    ? getString(R.string.flashcards_empty) : getString(R.string.flashcards_done));
            rowQuality.setVisibility(View.GONE);
            return;
        }
        Flashcard c = queue.get(index);
        tvMeta.setText(getString(R.string.flashcards_meta, index + 1, queue.size(),
                c.deck, SpacedRepetition.masteryPercent(c.repetitions, c.intervalDays)));
        tvSide.setText(flipped ? R.string.flashcard_answer : R.string.flashcard_question);
        tvText.setText(flipped ? c.back : c.front);
        rowQuality.setVisibility(flipped ? View.VISIBLE : View.GONE);
    }
    private void flip() {
        if (index >= queue.size()) return;
        View card = findViewById(R.id.cardFlash);
        card.animate().rotationY(90f).setDuration(140).withEndAction(() -> {
            flipped = !flipped; render();
            card.setRotationY(-90f);
            card.animate().rotationY(0f).setDuration(140).start();
        }).start();
    }
    private void grade(int quality) {
        Flashcard c = queue.get(index);
        repo.reviewFlashcard(email, c, quality, new BaseRepository.Callback<Flashcard>() {
            public void onSuccess(Flashcard updated) {
                reviewed++; index++; flipped = false; render();
            }
            public void onError(String m) { toast(m); }
        });
    }
    private void showAddDialog() {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        EditText deck = field(box, R.string.hint_deck);
        EditText front = field(box, R.string.hint_flashcard_front);
        EditText back = field(box, R.string.hint_flashcard_back);
        new AlertDialog.Builder(this).setTitle(R.string.btn_add_flashcard).setView(box)
            .setPositiveButton(R.string.dialog_save, (d, w) ->
                repo.addFlashcard(email, deck.getText().toString(), "",
                        front.getText().toString(), back.getText().toString(),
                        new BaseRepository.Callback<Flashcard>() {
                            public void onSuccess(Flashcard f) { toast(getString(R.string.msg_flashcard_added)); loadQueue(); }
                            public void onError(String m) { toast(m); }
                        }))
            .setNegativeButton(R.string.dialog_cancel, null).show();
    }
    private EditText field(LinearLayout box, int hint) {
        EditText et = new EditText(this); et.setHint(hint); box.addView(et); return et;
    }
    private void showAllCards() {
        repo.loadFlashcards(email, false, new BaseRepository.Callback<List<Flashcard>>() {
            public void onSuccess(List<Flashcard> cards) {
                if (cards.isEmpty()) { toast(getString(R.string.flashcards_empty)); return; }
                String[] labels = new String[cards.size()];
                for (int i = 0; i < cards.size(); i++) {
                    Flashcard c = cards.get(i);
                    labels[i] = c.front + "\n" + c.deck + " · mastery "
                            + SpacedRepetition.masteryPercent(c.repetitions, c.intervalDays) + "%";
                }
                new AlertDialog.Builder(FlashcardsActivity.this)
                    .setTitle(R.string.btn_all_cards)
                    .setItems(labels, (d, which) -> {
                        Flashcard c = cards.get(which);
                        new AlertDialog.Builder(FlashcardsActivity.this)
                            .setTitle(c.front).setMessage(c.back)
                            .setPositiveButton(R.string.btn_delete_card, (dd, w) ->
                                repo.deleteFlashcard(email, c.id, new BaseRepository.Callback<Boolean>() {
                                    public void onSuccess(Boolean b) { loadQueue(); }
                                    public void onError(String m) { toast(m); }
                                }))
                            .setNegativeButton(R.string.btn_close, null).show();
                    }).show();
            }
            public void onError(String m) { toast(m); }
        });
    }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }
}

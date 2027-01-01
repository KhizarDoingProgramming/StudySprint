package com.example.studysprint;

import android.app.Activity;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;

import androidx.recyclerview.widget.RecyclerView;

/** Shared smooth-but-subtle motion for StudySprint 4.0 screens. */
public final class UiAnimations {
    private UiAnimations() { }

    /** Call after startActivity for a soft slide/fade instead of a hard cut. */
    public static void transition(Activity activity) {
        activity.overridePendingTransition(R.anim.slide_fade_in, R.anim.fade_out);
    }

    /** Staggered fade/slide for list items; short enough to never block use. */
    public static void applyListAnimation(RecyclerView recyclerView) {
        LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(
                recyclerView.getContext(), R.anim.layout_fall_down);
        recyclerView.setLayoutAnimation(controller);
    }

    public static void runListAnimation(RecyclerView recyclerView) {
        if (recyclerView.getLayoutAnimation() != null) {
            recyclerView.scheduleLayoutAnimation();
        }
    }
}

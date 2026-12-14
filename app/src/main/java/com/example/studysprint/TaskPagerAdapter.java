package com.example.studysprint;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * ViewPager2 adapter that maps the three Task Planner tabs
 * (To Do / In Progress / Done) to {@link TaskListFragment} instances.
 */
public class TaskPagerAdapter extends FragmentStateAdapter {

    private static final String[] STATUSES = {
            StudySprintDbHelper.STATUS_TODO,
            StudySprintDbHelper.STATUS_DOING,
            StudySprintDbHelper.STATUS_DONE
    };

    public TaskPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return TaskListFragment.newInstance(STATUSES[position]);
    }

    @Override
    public int getItemCount() {
        return STATUSES.length;
    }
}

package com.example.youtubeexplorer;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class VideoPagerAdapter extends FragmentStateAdapter {

    public VideoPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new VideoListFragment() : new VideoDetailFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}

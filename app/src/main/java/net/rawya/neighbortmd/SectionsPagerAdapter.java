package net.rawya.neighbortmd;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 * </pre>
 */

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import android.util.Log;


import net.rawya.neighbortmd.ui.main.MonitorFragment;

import java.util.List;

public class SectionsPagerAdapter extends FragmentPagerAdapter {

    private static final String LOG_TAG = SectionsPagerAdapter.class.getName();

    private List<Fragment> fragments;

    public SectionsPagerAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        // getItem is called to instantiate the fragment for the given page.
        // Return a SettingFragment (defined as a static inner class below).

        Fragment fragment = null;

        Log.d(SectionsPagerAdapter.LOG_TAG, "getItem position: " + position);

        if (0 == position) {
            fragment = MonitorFragment.newInstance();
        } else if (1 == position) {
            //fragment = RecordFragment.newInstance();
        } else if (2 == position) {
            //fragment = SettingFragment.newInstance();
        } else if (3 == position) {
            //fragment = ScheduleFragment.newInstance();
        }

        return fragment;
    }

    @Override
    public int getCount() {
        return 4;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return "SECTION " + position;
    }
}

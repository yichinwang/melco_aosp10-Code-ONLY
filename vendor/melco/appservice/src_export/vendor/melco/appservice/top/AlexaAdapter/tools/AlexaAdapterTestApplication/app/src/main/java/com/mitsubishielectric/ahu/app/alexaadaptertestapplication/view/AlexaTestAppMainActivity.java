/**
 * @file       AlexaTestAppMainActivity.java
 * @brief      Main activity class and is starting point for test app.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view;

import android.content.res.Configuration;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.adapter.TabAdapter;

import com.google.android.material.tabs.TabLayout;


public class AlexaTestAppMainActivity extends AppCompatActivity {

    private static final String TAG = AlexaTestAppMainActivity.class.getSimpleName();
    private String mPreviousValue = "";
    private LogViewerFragment mLogViewerFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //AlexaAdapterLog.log(TAG, "#onCreate");
        setContentView(R.layout.activity_main);
        Toolbar toolbar = (Toolbar) findViewById(R.id.tool_bar);
        setSupportActionBar(toolbar);
        TabLayout tabLayout = (TabLayout) findViewById(R.id.tab_layout);
        tabLayout.addTab(tabLayout.newTab().setText(getString(R.string.media)));
        tabLayout.addTab(tabLayout.newTab().setText(getString(R.string.phone)));
        final ViewPager viewPager = (ViewPager) findViewById(R.id.view_pager);
        TabAdapter tabsAdapter = new TabAdapter(getSupportFragmentManager(), 2);
        viewPager.setAdapter(tabsAdapter);
        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        mLogViewerFragment = new LogViewerFragment();
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_log_viewer, mLogViewerFragment);
        fragmentTransaction.commit();
        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }
}
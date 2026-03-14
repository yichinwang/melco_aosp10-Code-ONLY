package com.mitsubishielectric.ahu.efw.cms.demo;

import android.os.Bundle;
import android.support.design.widget.TabLayout;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.SectionsPagerAdapter;
import com.mitsubishielectric.ahu.efw.cms.demo.ui.main.tabs.PageChangeListener;

public class CMSRefreshActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cms_refresh_activity);
        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this,
                getSupportFragmentManager());
        ViewPager viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(sectionsPagerAdapter);
        viewPager.addOnPageChangeListener(new PageChangeListener(sectionsPagerAdapter));
        TabLayout tabs = findViewById(R.id.main_menu);
        tabs.setupWithViewPager(viewPager);
        TextView title = findViewById(R.id.title);
        title.setOnClickListener(v -> finish());
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.app.Activity;
import android.app.DialogFragment;
import android.app.FragmentManager;
import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.commonappdrawer.fragments.DriverDistractionPopupFragment;

/**
 * Created by dmytro.s.morozov@globallogic.com on 28.01.20.
 */
public class DriverDistractionActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_distraction);
        showDialog();
    }

    private void showDialog() {
        FragmentManager fragmentManager = getFragmentManager();

        DialogFragment fragment = new DriverDistractionPopupFragment();
        fragmentManager.beginTransaction().add(R.id.content, fragment,
                DriverDistractionPopupFragment.LOG_TAG).commit();
    }
}
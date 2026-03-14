/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popuptest;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.popuptest.presentation.FirstFragment;
import com.mitsubishielectric.ahu.efw.popuptest.presentation.FirstPresenter;


public class MainActivity extends Activity {

    private static final String TAG = "PopupTest:MainActivity";
    private ExtSrvManager mExtSrvManager;

    /**
     * Lifecycle onCreate.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "onCreate()");

        super.onCreate(savedInstanceState);

        int sActivityLayoutFile = R.layout.activity_main;
        int sFragmentFrameId = R.id.main_frame;

        setContentView(sActivityLayoutFile);

        FirstFragment firstFragment =
                (FirstFragment)getFragmentManager().findFragmentById(sFragmentFrameId);
        if (firstFragment == null) {
            firstFragment = new FirstFragment();

            addFragmentToActivity(getFragmentManager(), firstFragment, sFragmentFrameId);
        }
        bindESM();
        new FirstPresenter(firstFragment, getResources());
    }

    private void addFragmentToActivity(FragmentManager fragmentManager,
                                       Fragment fragment, int frameId) {
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.add(frameId, fragment);
        transaction.commit();
    }

    private ServiceConnection mEsmConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d(TAG, "Succesfully connected to ESM");
            ExtSrvManager.setBinder(service);
            mExtSrvManager = ExtSrvManager.getInstance();
            IBinder popupServiceBinder = mExtSrvManager.getService(Const.POPUP_SERVICE);
            if (popupServiceBinder != null) {
                PopupManager.setBinder(popupServiceBinder);
            } else {
                Log.e(TAG, "popupServiceBinder is null");
            }
        }
        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d(TAG, "Disconnected from ESM");
        }
    };

    private void bindESM() {
        Log.d(TAG, "bindESM");
        Intent eSmIntent = new Intent();
        eSmIntent.setClassName(com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE,
                com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE);
        bindService(eSmIntent, mEsmConnection, Context.BIND_AUTO_CREATE);
    }

    /**
     * Lifecycle onResume.
     */
    @Override
    protected void onResume() {
        Log.d(TAG, "onResume()");

        super.onResume();
    }

    /**
     * Lifecycle onPause.
     */
    @Override
    public void onPause() {
        Log.d(TAG, "onPause()");

        super.onPause();
    }
}

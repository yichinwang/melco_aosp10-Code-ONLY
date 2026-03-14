/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.fragment;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class MeaaFragment extends Fragment {
    private static final String TAG = "MeaaFragment";

    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container) {//NOSONAR
        return null;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {//NOSONAR
        Log.i(TAG, "onCreateView inflater: " + inflater + " context: " + inflater.getContext() + " View: " + container);
        try {
            return onCreateView(inflater, container);
        } catch (Exception e) {//NOSONAR
            Log.e(TAG, e.getMessage(), e);
        }
        return null;
    }

    /**
     * Override this method if {@link MeaaFragment} supports Fullscreen. (R1Low)
     *
     * @return is Fullscreen supported by {@link MeaaFragment}
     */
    public boolean isFullScreenSupported() {
        return false;
    }

    /**
     * This function will be called after click on 'Fullscreen' button on Launcher (R1Low)
     */
    public void onFullScreenMode() {
    }

    public Context getApplicationContext() {
        if (getActivity() != null) {
            return getActivity().getApplicationContext();
        } else {
            Log.w(TAG, "Activity has been destroyed; getApplicationContext() = null");
            return null;
        }
    }
}

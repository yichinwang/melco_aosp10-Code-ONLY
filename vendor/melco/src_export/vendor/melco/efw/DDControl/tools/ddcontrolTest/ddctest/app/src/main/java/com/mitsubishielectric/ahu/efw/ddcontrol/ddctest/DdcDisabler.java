package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;

public class DdcDisabler implements View.OnClickListener {
    private static final String TAG = "DdcDisabler";
    private DDControlDiagnosticManager mDdControlDiagnosticManager;
    private Activity mActivity;

    public DdcDisabler(DDControlDiagnosticManager ddControlDiagnosticManager, Activity activity) {
        mDdControlDiagnosticManager = ddControlDiagnosticManager;
        mActivity = activity;
        Button enableButton = mActivity.findViewById(R.id.enable);
        Button disableButton = mActivity.findViewById(R.id.disable);
        enableButton.setOnClickListener(this);
        disableButton.setOnClickListener(this);
    }

    public void enable() {
        try {
            mDdControlDiagnosticManager.enable();
            TextView view = (TextView) mActivity.findViewById(R.id.ddcDisableState);
            view.setText("ddc is enabled");
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to enable DDC" + e);
        }
    }

    public void disable() {
        try {
            mDdControlDiagnosticManager.disable();
            TextView view = (TextView) mActivity.findViewById(R.id.ddcDisableState);
            view.setText("ddc is disabled");
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to disable DDC" + e);
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.disable) {
            disable();
        } else if (view.getId() == R.id.enable) {
            enable();
        }
    }
}

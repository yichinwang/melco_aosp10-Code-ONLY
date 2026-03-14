/*
 *******************************************************************************
 *
 * AdminUiBase.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.swm_common.ui;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.redbend.app.DilActivity;
import com.redbend.app.Event;
import com.redbend.swm_common.DmcDeviceAdminReceiver;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Perform admin operations.
 */
public abstract class AdminUiBase extends DilActivity {
    private final static int REQUEST_CODE_ENABLE_ADMIN = 100;
    protected DevicePolicyManager m_dpm;
    protected ComponentName m_adminName;
    protected Event m_ev;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        m_dpm = (DevicePolicyManager)getSystemService(Context.DEVICE_POLICY_SERVICE);
        m_adminName = new ComponentName(this, DmcDeviceAdminReceiver.class);
    }

    protected abstract void performOperation(Event event, int enableAdminResult);
    protected abstract boolean performNonAdminOperation(Event event);

    @Override
    protected void setActiveView(boolean start, Event ev) {
        // Must be implemented, but we don't need to display anything
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    	if (!isFinishing() && !isDestroyed()) {
    		if (requestCode == REQUEST_CODE_ENABLE_ADMIN) {
        		if (resultCode == RESULT_OK) {
        			Log.d(LOG_TAG, "onActivityResult: user accepted admin permissions request");
        		} else if (resultCode == RESULT_CANCELED) {
        			Log.d(LOG_TAG, "onActivityResult: user declined admin permissions request");
        		} else {
        			Log.d(LOG_TAG, "onActivityResult: admin permissions request failed");
        		}
        		performOperation(m_ev, resultCode);
        	}
    	}
    }

    @Override
    protected void newEvent(Event receivedEvent) {
        super.newEvent(receivedEvent);
        Log.d(LOG_TAG, "+newEvent");

        m_ev = new Event(receivedEvent);
        if (!performNonAdminOperation(m_ev)) {
        	//early return
        	finish();
        	//it's possible that request for admin permissions was already send
        	finishActivity(REQUEST_CODE_ENABLE_ADMIN);
        } else if (isAdmin(this, m_dpm)) {
            Log.d(LOG_TAG, "newEvent: application already has Admin permissions");
            performOperation(m_ev, RESULT_OK);
        } else {
            startAdminPermissionActivity(this, m_adminName);
        }
    }
    
    @Override
    protected void onDestroy() {
        finishActivity(REQUEST_CODE_ENABLE_ADMIN);
        super.onDestroy();
    }
    
    public static void startAdminPermissionActivity(Activity ActivityCtx, ComponentName adminName) {
        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminName);
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                ActivityCtx.getString(R.string.swm_device_admin_explanation));
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        ActivityCtx.startActivityForResult(intent, REQUEST_CODE_ENABLE_ADMIN);
    }

    public static boolean isAdmin(Context ctx, DevicePolicyManager dpm) {
        ComponentName cn = new ComponentName(ctx.getApplicationContext(), DmcDeviceAdminReceiver.class);
        return dpm.isAdminActive(cn);
    }
}

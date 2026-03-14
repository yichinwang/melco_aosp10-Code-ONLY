/*
 *******************************************************************************
 *
 * DmcDeviceAdminReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Required for the DM operations related to LAWMO factory reset and lock
 * operations.
 */

package com.redbend.swm_common;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/* Required for the DM operations related to LAWMO factory reset, lock
 * operations, DESCMO.  
 */
public class DmcDeviceAdminReceiver extends DeviceAdminReceiver {
	@Override
	public void onReceive(Context context, Intent intent) {
		Log.d("DmcDeviceAdminReceiver", "onReceive()");
		super.onReceive(context, intent);
	}
	@Override
	public CharSequence onDisableRequested(Context context, Intent intent) {
		Log.d("DmcDeviceAdminReceiver", "onDisableRequested() showing warning");
		return context.getString(R.string.common_device_admin_disable_warning);
	}
}

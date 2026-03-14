/*
 *******************************************************************************
 *
 * PermissionHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.swm_common.permissions;

import com.redbend.app.DilActivity;
import com.redbend.app.Event;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class PermissionHandler extends DilActivity implements ActivityCompat.OnRequestPermissionsResultCallback {

	private final static String LOG = "PermissionHandler";
	
	public static boolean hasPermission(String permission, Context ctx) {
			if (ctx.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
				Log.d(LOG, "Dont have the permission: " + permission);
				return false;
			}
		Log.d(LOG, "hasPermission for: " + permission);
		return true;
	}
	
	/* TODO -- check if for WAP we need to request only 1 or also SMS? If the group gets the permission */
	public static boolean hasPermissions(String[] wantedPermissions, Context ctx){
		for (int i = 0; i < wantedPermissions.length ; i++) {
			Log.d(LOG, "hasPermissions, checking the permission: " + wantedPermissions[i]);

			if (ctx.checkSelfPermission(wantedPermissions[i]) != PackageManager.PERMISSION_GRANTED) {
				Log.d(LOG, "hasPermissions, dont have the permission: " + wantedPermissions[i]);
				return false;
			}
		}
		Log.d(LOG, "hasPermissions, has all permissions");
		return true;
	}
	
	public static boolean ShouldShowRational(Activity act, String permission) {
		if (ActivityCompat.shouldShowRequestPermissionRationale(act, permission)) {
			Log.d(LOG, "Should show rational for permission: " + permission);
			return true;
		}
		Log.d(LOG, "Should not show rational for permission: " + permission);
		return false;
	}
	
	public static boolean ShouldHandlePermissions() {
		return Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1;
	}
	
	@Override
	protected void setActiveView(boolean start, Event ev) {
		return;
	}
	
	@Override
	public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		Log.d(LOG, "+onRequestPermissionsResult");
	    finish();
	}
	
	public static void displayRationalMessage(String message, DialogInterface.OnClickListener okListener, Activity act) {
	    new AlertDialog.Builder(act)
	    		.setCancelable(false)
	            .setMessage(message)
	            .setPositiveButton("OK", okListener)
	            .create()
	            .show();
	}
}

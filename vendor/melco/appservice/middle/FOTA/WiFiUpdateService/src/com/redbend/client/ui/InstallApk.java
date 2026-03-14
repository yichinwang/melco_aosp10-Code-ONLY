/*
 *******************************************************************************
 *
 * InstallApk.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Manages APK installation / uninstallation.
 *
 * Receives DIL events:
 * B2D_SCOMO_INSTALL_COMP_REQUEST
 * B2D_SCOMO_REMOVE_COMP_REQUEST
 * B2D_SCOMO_CANCEL_COMP_REQUEST
 * 
 * Sends BL events:
 * D2B_SCOMO_INSTALL_COMP_RESULT
 * D2B_SCOMO_REMOVE_COMP_RESULT
 */
 
package com.redbend.client.ui;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageInstaller.Session;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import com.redbend.client.ClientService;
import com.redbend.client.SelfUpdateHelper;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;


public class InstallApk extends EventHandler {

	public InstallApk(Context ctx) {
		super(ctx);
		selfUpdateHelper = new SelfUpdateHelper(ctx);
	}

	static private final String INSTALL_EVENT = "B2D_SCOMO_INSTALL_COMP_REQUEST";
	static private final String REMOVE_EVENT = "B2D_SCOMO_REMOVE_COMP_REQUEST";
	static private final String CANCEL_EVENT = "B2D_SCOMO_CANCEL_COMP_REQUEST";
	static private final String FAILURE = "Failure";
	static private final String INSTALL_INTENT = "com.redbend.client.APK_INSTALLED";
	static private final String REMOVE_INTENT = "com.redbend.client.APK_REMOVED";
	
	static private final String PM_EXEC = "pm";

	/* values taken from swm_general_errors.h */
	public static final int SWM_UA_ERR_FAILED_TO_UNINSTALL_APK = 0x0200;
	public static final int SWM_UA_ERR_FAILED_TO_INSTALL_APK = 0x0201;
	public static final int SWM_RESULT_SUCCESS = 0;

	private static final String LOG_TAG = "InstallApk";
	SelfUpdateHelper selfUpdateHelper;

	private void sendResult(boolean install, int ret) {
		String event = install ? "D2B_SCOMO_INSTALL_COMP_RESULT"
				: "D2B_SCOMO_REMOVE_COMP_RESULT";
		String varName = install ? "DMA_VAR_SCOMO_INSTALL_COMP_RESULT"
				: "DMA_VAR_SCOMO_REMOVE_COMP_RESULT";
		((ClientService)ctx).sendEvent(new Event(event).addVar(new EventVar(varName, ret)));
	}
	
	/*
	 * Installs a given APK file
	 */
	public void installRoot(String apkFile, Event event) {
		int res = 0;

		Log.i(LOG_TAG, "Installing " + apkFile);

		/**
		 * Handle the self update using a persistence file with version information
		 */
		if (selfUpdateHelper.isSelfUpdate(apkFile)) {
			Log.d(LOG_TAG, "This is self update");

			int r = selfUpdateHelper.handleSelfUpdate();
			if (r == selfUpdateHelper.REPORT_RESULT_SUCCESS) {
				sendResult(true, SWM_RESULT_SUCCESS);
				return;
			} else if (r == selfUpdateHelper.REPORT_RESULT_FAILED) {
				sendResult(true, SWM_UA_ERR_FAILED_TO_INSTALL_APK);
				return;
			}

			Log.d(LOG_TAG, "installRoot: installing self update");

			//first time self update
			if (!selfUpdateHelper.setAlarmForSelfStart()) {
				selfUpdateHelper.deleteSelfUpdateCacheFolder();
				sendResult(true, SWM_UA_ERR_FAILED_TO_INSTALL_APK);
				return;
			}
		}

		if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.LOLLIPOP) {
			res = runProcess(PM_EXEC, "install", "-r", apkFile);
			if (res != 0) {
				res = SWM_UA_ERR_FAILED_TO_INSTALL_APK;
				if (selfUpdateHelper.isSelfUpdate(apkFile)) {
					selfUpdateHelper.deleteSelfUpdateCacheFolder();
				}
			}
			sendResult(true, res);
			Log.i(LOG_TAG, "installRoot: result: 0x" + Integer.toHexString(res));
		} else {
			try {
				installPackage(apkFile);
			} catch (Exception e) {
				res = SWM_UA_ERR_FAILED_TO_INSTALL_APK;
				if (selfUpdateHelper.isSelfUpdate(apkFile)) {
					selfUpdateHelper.deleteSelfUpdateCacheFolder();
				}
				Log.d(LOG_TAG, "Installation failed for " + apkFile);
				e.printStackTrace();
				sendResult(true, res);
			}
		}
	}


	protected void installPackage(String packageLocation) {
		Log.d(LOG_TAG, "installPackage: request to install package," +
				"this function disabled due to security reason: packageLocation " + packageLocation);
	}
	
	private IntentSender getCommitCallback(int sessionId, String action) {

		Intent broadcastIntent = new Intent(action);
		PendingIntent pendingIntent = PendingIntent.getBroadcast(
				ctx, sessionId, broadcastIntent, PendingIntent.FLAG_UPDATE_CURRENT);
		return pendingIntent.getIntentSender();
	}


	/*
	 * Uninstall a given APK file
	 */
	private void uninstallRoot(String compName) {
		int res = 0;
		Log.i(LOG_TAG, "+uninstallRoot: compName = " + compName);

		if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M) {
			res = runProcess(PM_EXEC, "uninstall", compName);
			if (res != 0)
				res = SWM_UA_ERR_FAILED_TO_UNINSTALL_APK;
			sendResult(false, res);
		} else {
			IntentSender intentSender = getCommitCallback(0, REMOVE_INTENT);
			PackageInstaller packageInstaller = ctx.getPackageManager().getPackageInstaller();
			packageInstaller.uninstall(compName, intentSender);
		}
		Log.i(LOG_TAG, "uninstallRoot: result: 0x" + Integer.toHexString(res));
	}

	public void exec(Event event) {
		final String eventName = event.getName();

		if (INSTALL_EVENT.equals(eventName)) {
			String apkFile = new String(
					event.getVarStrValue("DMA_VAR_SCOMO_COMP_FILE"));
			installRoot(apkFile, event);

		} else if (REMOVE_EVENT.equals(eventName)) {
			String compName = new String(
					event.getVarStrValue("DMA_VAR_SCOMO_COMP_NAME"));
			uninstallRoot(compName);
		} else {
			Log.e(LOG_TAG, "Unknown event: " + eventName);
		}
	}

	@Override
	protected void genericHandler(Event ev) {

		if (CANCEL_EVENT.equals(ev.getName()) ) {
			Log.i(LOG_TAG,
					"Requested to cancel the installation, finishing the activity");
			return;
		}

		exec(ev);
	}

	private static int runProcess(String... cmd) {
		int ret = 0;
		StringBuilder command = new StringBuilder();

		for (String c : cmd) {
			command.append(' ');
			command.append(c);
		}
		command.deleteCharAt(0);

		try {
			Process process = new ProcessBuilder().command(cmd)
					.redirectErrorStream(true).start();

			Reader reader = new InputStreamReader(process.getInputStream());
			int chr;
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			while ((chr = reader.read()) != -1) {
				out.write(chr);
			}
			String str = out.toString("UTF-8");
			out.close();
			reader.close();
			Log.d(LOG_TAG, "runProcess buffer: " + str);
			ret = str.contains(FAILURE) ? -1 : 0;

			Log.i(LOG_TAG, "Finished executing '" + command + "', ret=" + ret);
			process.destroy();

		} catch (IOException e) {
			e.printStackTrace();
		}
		return ret;
	}
}

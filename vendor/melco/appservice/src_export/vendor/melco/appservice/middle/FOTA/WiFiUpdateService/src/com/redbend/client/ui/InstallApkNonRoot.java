/*
 *******************************************************************************
 *
 * InstallApkNonRoot.java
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

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.PackageInstaller.Session;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.Runnable;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.redbend.app.DilActivity;
import com.redbend.app.Event;
import com.redbend.app.EventVar;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class InstallApkNonRoot extends DilActivity {

	private PackageManager pm;

	static private final String INSTALL_EVENT = "B2D_SCOMO_INSTALL_COMP_REQUEST";
	static private final String REMOVE_EVENT = "B2D_SCOMO_REMOVE_COMP_REQUEST";
	static private final String CANCEL_EVENT = "B2D_SCOMO_CANCEL_COMP_REQUEST";
	static private final String INSTALL_INTENT = "com.redbend.client.APK_INSTALLED";

	private static final int INSTALL_REQUEST = 1;
	private static final int UNINSTALL_REQUEST = 2;

	/* values taken from swm_general_errors.h */
	private static final int SWM_UA_ERR_FAILED_TO_UNINSTALL_APK = 0x0200;
	private static final int SWM_UA_ERR_FAILED_TO_INSTALL_APK = 0x0201;

	/* taken from Intent, since there it's hidden */
	private static final String EXTRA_INSTALL_RESULT = "android.intent.extra.INSTALL_RESULT";

	private ProcessEvent mProcessEvent;
	private boolean mNeedSecondRun;
	private BroadcastReceiver mPackageReceiver;

	private class PackageReceiver extends BroadcastReceiver {
		private final String mPkgName;
		private final boolean mInstall;

		public PackageReceiver(boolean install, String pkgName) {
			mPkgName = pkgName;
			mInstall = install;
		}

		@Override
		public void onReceive(Context context, Intent intent) {
			Uri data = intent.getData();
			String pkgName = data != null ? data.getSchemeSpecificPart() : null;

			Log.i(LOG_TAG, MelcoPL.format(
					"Action: %s, Package expected: %s, Package received: %s",
					intent.getAction(), mPkgName, pkgName));
			if (mPkgName.equals(pkgName)) {
				InstallApkNonRoot.this.finishActivity(mInstall? INSTALL_REQUEST : UNINSTALL_REQUEST);
				sendResult(mInstall, 0);
				Log.i(LOG_TAG, "finishing activity: " + mInstall);
			}
		}
	}

	private void registerInstallReceiver(String apkPath) {
		PackageInfo pkgInfo = pm.getPackageArchiveInfo(apkPath, 0);

		mPackageReceiver = new PackageReceiver(true, pkgInfo.packageName);
		IntentFilter intentFilter = new IntentFilter();
		intentFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
		intentFilter.addDataScheme("package");

		registerReceiver(mPackageReceiver, intentFilter);
	}

	private void registerUninstallReceiver(String pkgName) {
		mPackageReceiver = new PackageReceiver(false, pkgName);
		IntentFilter intentFilter = new IntentFilter();
		intentFilter.addAction(Intent.ACTION_PACKAGE_REMOVED);
		intentFilter.addDataScheme("package");

		registerReceiver(mPackageReceiver, intentFilter);
	}

	/*
	 * Installs a given APK file
	 */
	private void installNonRoot(final Context context, final String apkFile,
			int requestCode, boolean needRegister) {
		int res = 0;

		Log.i(LOG_TAG, "installNonRoot --> Installing " + apkFile);
		Intent intent = new Intent(Intent.ACTION_INSTALL_PACKAGE);
		if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.LOLLIPOP) {
			//For older android, because before api 21 ACTION_INSTALL_PACKAGE supports only file: uri (despite documentation says)
			intent.setDataAndType(Uri.parse("file://" + apkFile),
					"application/vnd.android.package-archive");
			if (needRegister) {
				registerInstallReceiver(apkFile);
			}
			startActivityForResult(intent, requestCode);
		} else {
			try {
				installPackage(context, apkFile);
			} catch (Exception e) {
				res = SWM_UA_ERR_FAILED_TO_INSTALL_APK;
				Log.d(LOG_TAG, "Installation failed for " +  apkFile);
				e.printStackTrace();
				sendResult(true, res);
			}
		}
	}


	protected void installPackage(Context ctx, String packageLocation) {
		Log.d(LOG_TAG, "installPackage: request to install package," +
				"this function disabled due to security reason: packageLocation " + packageLocation);
	}
	
	private static IntentSender getCommitCallback(Context ctx, int sessionId, String action) {

        Intent broadcastIntent = new Intent(action);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                ctx, sessionId, broadcastIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        return pendingIntent.getIntentSender();
    }

	/**
	 * Uninstall apk.
	 */
	private void uninstallNonRoot(String compId, int requestCode) {
		Log.d(LOG_TAG, MelcoPL.format("uninstall compId: %s", compId));

		Intent intent = new Intent(Intent.ACTION_DELETE);
		intent.setData(Uri.fromParts("package", compId, null));

		registerUninstallReceiver(compId);
		startActivityForResult(intent, requestCode);
	}

	@SuppressWarnings("deprecation")
	@SuppressLint("NewApi")
	private boolean canInstallNonMarketApps() {
		boolean unknownSource = false;
		if (Build.VERSION.SDK_INT < 3) {
			unknownSource = Settings.System.getInt(getContentResolver(), Settings.System.INSTALL_NON_MARKET_APPS, 0) == 1;
		}
		else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
			unknownSource = Settings.Secure.getInt(getContentResolver(), Settings.Secure.INSTALL_NON_MARKET_APPS, 0) == 1;
		} else {
			unknownSource = Settings.Global.getInt(getContentResolver(), Settings.Global.INSTALL_NON_MARKET_APPS, 0) == 1;
		}
		return unknownSource;
	}

	static boolean mResultAlreadySent;

	private synchronized void sendResult(boolean install, int ret) {
		/*
		 * avoid sending result more than once, for example after the
		 * PackageReceiver calls it, onActivityResult could call it again
		 */
		if (mResultAlreadySent) {
			Log.i(LOG_TAG, "Result has been sent already");
			return;
		}
		String event = install ? "D2B_SCOMO_INSTALL_COMP_RESULT"
				: "D2B_SCOMO_REMOVE_COMP_RESULT";
		String varName = install ? "DMA_VAR_SCOMO_INSTALL_COMP_RESULT"
				: "DMA_VAR_SCOMO_REMOVE_COMP_RESULT";
		sendEvent(new Event(event).addVar(new EventVar(varName, ret)));
		mResultAlreadySent = true;
	}

	private class ProcessEvent implements Runnable {

		private final Event mEvent;
		private final Context mContext;
		private int mRequestCode;

		public ProcessEvent(Event event, Context context) {
			mEvent = event;
			mRequestCode = -1;
			mContext = context;
		}

		public void finishStartedActivity() {
			if (mRequestCode != -1) {
				finishActivity(mRequestCode);
			}
		}

		public void run() {
			final String eventName = mEvent.getName();

			if (INSTALL_EVENT.equals(eventName)) {
				String apkFile = new String(
						mEvent.getVarStrValue("DMA_VAR_SCOMO_COMP_FILE"));

				boolean needRegister;

				/*
				 * non root starts a new activity, so the result event is
				 * sent, when this activity ends and onActivityResult is
				 * called with negative result, or the new application has
				 * been installed
				 */
				if (!mNeedSecondRun) {
					mNeedSecondRun = !canInstallNonMarketApps();
					needRegister = true;
				}
				else {
					mNeedSecondRun = false;
					needRegister = false;
				}
				mRequestCode = INSTALL_REQUEST;
				installNonRoot(mContext, apkFile, mRequestCode, needRegister);

			} else if (REMOVE_EVENT.equals(eventName)) {
				String compName = new String(
						mEvent.getVarStrValue("DMA_VAR_SCOMO_COMP_NAME"));

				/*
				 * non root starts a new activity, so the result event is
				 * sent, when this activity ends, and onActivityResult is
				 * called with negative result, or the application has been
				 * uninstalled
				 */
				mRequestCode = UNINSTALL_REQUEST;
				uninstallNonRoot(compName, mRequestCode);

			} else {
				Log.e(LOG_TAG, "Unkown event: " + eventName);
			}
		}
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		int pmResult = data != null ? data.getIntExtra(EXTRA_INSTALL_RESULT, 0)
				: 0;

		Log.i(LOG_TAG, "+onActivityResult");
		/*
		 * since resultCode is not updated to OK, we need other way to check
		 * whether the operation has succeeded, so we have PackageReceiver that
		 * checks the success
		 */
		switch (requestCode) {
		case INSTALL_REQUEST:
			if (mNeedSecondRun) {
				if (canInstallNonMarketApps()) {
					Log.i(LOG_TAG,
							"Install has requested to confirm \"Unknown Sources\", "
									+ "performing second try");
					new Thread(mProcessEvent).start();
					return;
				}
				Log.w(LOG_TAG,
						"User didn't confirm \"Unknown Sources\", aborting");
			}
			Log.i(LOG_TAG, "Install finished with code: " + resultCode
					+ " pm result: " + pmResult);
			sendResult(true, SWM_UA_ERR_FAILED_TO_INSTALL_APK);
			break;
		case UNINSTALL_REQUEST:
			Log.i(LOG_TAG, "Uninstall finished with code: " + resultCode
					+ " pm result: " + pmResult);
			sendResult(false, SWM_UA_ERR_FAILED_TO_UNINSTALL_APK);
			break;
		default:
			Log.e(LOG_TAG, "Invalid requestCode received: " + requestCode);
			finish();
			break;
		}
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		pm = getPackageManager();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		if (mPackageReceiver != null) {
			unregisterReceiver(mPackageReceiver);
		}
		mPackageReceiver = null;
		mProcessEvent = null;
	}

	@Override
	protected void setActiveView(boolean start, Event receivedEvent) {
		
	}

	@Override
	protected void onStop() {
		super.onStop();
	}

	@Override
	protected void newEvent(Event receivedEvent) {
		super.newEvent(receivedEvent);
		Log.d(LOG_TAG,"+newEvent " + receivedEvent.getName());
		/* make sure we clear previous unfinished requests */
		if (mProcessEvent != null) {
			Log.w(LOG_TAG, "Closing previous non-confirmed window");
			mProcessEvent.finishStartedActivity();
			if (mPackageReceiver != null) {
				unregisterReceiver(mPackageReceiver);
				mPackageReceiver = null;
			}
		}

		mNeedSecondRun = false;
		mResultAlreadySent = false;

		if (CANCEL_EVENT.equals(receivedEvent.getName()) ) {
			Log.i(LOG_TAG,
					"Requested to cancel the installation, finishing the activity");
			finish();
			return;
		} else if ("B2D_SCOMO_INSTALL_DONE".equals(receivedEvent.getName())){
			Log.i(LOG_TAG,
					"Install done, finishing the activity");
			finish();
			return;
		} else {
			mProcessEvent = new ProcessEvent(receivedEvent, getApplication());
			new Thread(mProcessEvent).start();
		}
	}
}

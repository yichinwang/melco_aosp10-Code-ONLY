/*
 *******************************************************************************
 *
 * RequestReboot.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Reboots to recovery mode.
 *
 * Receives DIL events:
 * B2D_SCOMO_REBOOT_REQUEST
 *
 * Sends BL events:
 * D2B_SCOMO_INSTALL_CANNOT_PROCEED
 * D2B_SCOMO_VERIFICATION_FAILURE
 */

package com.redbend.client.ui;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.util.concurrent.TimeUnit;
import android.app.Activity;
import android.os.Bundle;
import android.os.PowerManager;
import android.os.RecoverySystem;
import android.os.CountDownTimer;
import android.content.Context;
import android.widget.TextView;
import android.view.View;
import android.view.LayoutInflater;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.app.DilActivity;
import com.redbend.app.Event;
import com.redbend.client.ClientService;
import com.redbend.client.ClientService.PRODUCT_TYPE;
import android.content.res.Resources;
import android.widget.Button;

/**
 * Display a reboot to recovery mode dialog box. Reboots automatically if a silent update.
 */
public class RequestReboot extends DilActivity {
	
	private final static String LOG_TAG = RequestReboot.class.getSimpleName();
	private Thread mGotaThread;
	private File mGotaFile;
	public final static String DP_TEMP_POSTFIX = "_COPY";
	public static final int BYTE_ARRAY_SIZE = 1024;
	private static CountDownTimer mRebootTimer = null;
	private static TextView rebootText;
	private Button rebootNowButton;
	private Button rebootDismissButton;

	private static void copyFile(File src, File dst) throws IOException {
		try (InputStream in = new FileInputStream(src);
			 OutputStream out = new FileOutputStream(dst)){
			byte[] buffer = new byte[BYTE_ARRAY_SIZE];
			int count;
			while ((count = in.read(buffer)) != -1) {
				out.write(buffer, 0, count);
			}
		} catch (FileNotFoundException e) {
			Log.d(LOG_TAG, new Exception().initCause(e).getCause().toString());
			throw e;
		} catch (IOException e) {
			Log.d(LOG_TAG, new Exception().initCause(e).getCause().toString());
			throw e;
		}
	}
	
	private final void reboot() {
		if (mGotaFile != null) {
			mGotaThread = new Thread(new Runnable() {
				public void run() {
					if (!mGotaFile.exists())
					{// means that the rb OTA file is not in /data/data/<pkg name>/files
					 // so we need to copy it to the new location
						try {
							copyFile(new File(MelcoPL.getFilesDir(RequestReboot.this), mGotaFile.getName()), mGotaFile);
						} catch (IOException e1) {
							sendEvent(new Event("D2B_SCOMO_INSTALL_CANNOT_PROCEED"));
							runOnUiThread(new Runnable() {
								public void run() {
									finish();
								}
							});
							return;
						}
					}
					try {
						RecoverySystem.verifyPackage(mGotaFile, null, null);
						finish();
						RecoverySystem.installPackage(RequestReboot.this, mGotaFile);
						Log.d(LOG_TAG, "RequestReboot Performing GOTA update with file  '" +
								mGotaFile + "'");
					} catch (GeneralSecurityException e) {
						Log.d(LOG_TAG, "RequestReboot GOTA update file  '" +
								mGotaFile + "' verification has failed");
						sendEvent(new Event("D2B_SCOMO_VERIFICATION_FAILURE"));
					} catch (Exception e) {
						Log.d(LOG_TAG, "RequestReboot Request of GOTA update for file  '" + 
								mGotaFile + "' has failed");
						sendEvent(new Event("D2B_SCOMO_INSTALL_CANNOT_PROCEED"));
					}
					runOnUiThread(new Runnable() {
						public void run() {
							finish();
						}
					});
				}
			});
			mGotaThread.start();

			return;
		}
		
		PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
		try {
			pm.reboot("recovery");
		} catch (SecurityException e) {
			Log.d(LOG_TAG, "RequestReboot=>SecurityException " + e.toString());
			sendEvent(new Event("D2B_SCOMO_INSTALL_CANNOT_PROCEED"));
		}

		finish();
	}

	public void rebootNow(View view) {
		PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
		try {
			pm.reboot(null);
		} catch (SecurityException e) {
			Log.d(LOG_TAG, "RequestReboot=>SecurityException " + e.toString());
		}
	}

	protected void setActiveView(boolean start, Event ev) {
		String eventName = ev.getName();

		/**
		 * in case of force reboot event from BL
		 * the code create a countdown timer to count back 3 minutes for reboot
		 */
		if( 1 == ev.getVarValue("DMA_VAR_IS_DUAL_PART_RECOVERY"))
		{	
			if( mRebootTimer != null )
			{
				return;
			}
			final Resources res = getApplicationContext().getResources();
			mRebootTimer = new CountDownTimer(3 * 60 * 1000 , 1000) {
				
				long min = 0;
				long sec = 0;
				public void onTick(long millisUntilFinished) {
					min = TimeUnit.MILLISECONDS.toMinutes( millisUntilFinished);
					sec = (TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) -
							TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)));
					Log.d(LOG_TAG, "Reboot in "+String.format("%02d:%02d" + " minutes",min,sec));
					rebootText.setText(String.format(res.getString(R.string.reboot_in_x_minutes_info), min, sec));
				}
		   
				public void onFinish() {
					rebootNow(null);
				}
			 }.start();
			 return;
		}
		

		if(ClientService.getProductType(this) != PRODUCT_TYPE.SYSTEM){
			Log.d(LOG_TAG, "RequestReboot PRODUCT_TYPE is DOWNLOADABLE, do not reboot");		
			sendEvent(new Event("D2B_SCOMO_INSTALL_CANNOT_PROCEED"));
			finish();
			return;
		}

		// if a regular boot request
		if (eventName.equals("B2D_REBOOT_TO_BOOT_PARTITION")) 
		{
			PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
			try {
				pm.reboot("boot");
			} catch (SecurityException e) {
				Log.e(LOG_TAG, "RequestReboot=>SecurityException " + e.toString());
				sendEvent(new Event("D2B_REBOOT_FAILURE"));
			}
			finish();
			return;
		}
		
		mGotaFile = getLocalDropInFile(ev);
		if (mGotaFile == null)
		{
			//if the ota zip file was not stored at integration, it might been 
			// download from server
			Log.i(LOG_TAG, "Looking for ota zip file for remote DropIn integration.");
			mGotaFile = getRemoteDropInFile(ev);
		}
		
		Log.d(LOG_TAG, "RequestReboot called" + ", GOTA file: " + mGotaFile);		
		reboot();
	}
	
	private File getLocalDropInFile(Event ev){
		//ota zip file was placed in the device at integration time 
		byte file[] = ev.getVarStrValue("DMA_VAR_SCOMO_UPDATE_CONFIG_FILE");
		byte path[] = ev.getVarStrValue("DMA_VAR_SCOMO_UPDATE_CONFIG_PATH");

		if (file == null)
		{
			//if the ota zip file was not stored at integration, it might been 
			// download from server 
			Log.d(LOG_TAG, "This is not local drop in integration");
			return null;
		}

		String gotaFile = new String(file);
		String gotaPath = null;
		if(path != null) {
			gotaPath =  new String(path);
		} else {
			gotaPath = MelcoPL.getFilesDir(this).getAbsolutePath();
		}
		return new File(gotaPath, gotaFile);
	}
	
	private File getRemoteDropInFile(Event ev){
		byte fileByteArr[] = ev.getVarStrValue("DMA_VAR_DP_INSTALLER_PATHS_ARRAY");
		if (fileByteArr == null){
			Log.d(LOG_TAG, "This is not remote drop in integration");
			return null;
		}
		String filePath = new String(fileByteArr).split(";")[0];
		return new File(filePath);
	}
	
}


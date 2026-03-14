/*
 *******************************************************************************
 *
 * GenericInstallerHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import com.redbend.client.ui.InstallApk;
import com.redbend.swm_common.SmmCommonConstants;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInstaller;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import java.io.IOException;

import static com.redbend.client.PlanFileReader.getCommandsFromPlanFile;
import static com.redbend.client.PlanFileReader.isPlanFileExist;
import static com.redbend.client.PlanFileReader.performCommands;

public class GenericInstallerHandler extends EventHandler {
	public final static String TAG = "GenericInstallerHandler";
	private final static int RESULT_OK = 0;
	private final static String OPERATION_SUCCEED = "succeed";
	private final static String OPERATION_FAILED = "failed";

	public GenericInstallerHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected void genericHandler(Event ev) {
		Log.d(TAG, "+ GenericInstallerHandler receive events");
		if ("B2D_SCOMO_GENERIC_INSTALL_REQUEST".equals(ev.getName())) {
			Log.d(TAG, "receive B2D_SCOMO_GENERIC_INSTALL_REQUEST");
			GenericInstallDCInfo info = new GenericInstallDCInfo(ev);
			Log.d(TAG, info.toString());
			int res = 0;
			int insPhase = ev.getVarValue("DMA_VAR_INS_PHASE");
			switch(info.currType) {
			case 201:		// In this reference-code installer 201 implements relocation of DC.
				res = GenericInstallerIpl.moveDC(info);
				break;
			default:		// All other installers implement install/update/remove of DC.
				if (isPlanFileExist(info.dcId, insPhase)){
					Log.d(TAG, "Execute plan file");
					try {
						res = performCommands(getCommandsFromPlanFile(info.dcId, insPhase));
					} catch (IOException e) {
						e.printStackTrace();
					}
				}

				if (info.mode != 3 ) {/* install, update */
					InstallApk installerApk = new InstallApk(ctx);
					installerApk.installRoot(GenericInstallerIpl.getDCfile(info), ev);
				}
				else { // remove starting in android M
					PendingIntent pendingIntent = 
						PendingIntent.getBroadcast(ctx, 0, 
							new Intent("com.redbend.client.APK_REMOVED"), PendingIntent.FLAG_UPDATE_CURRENT);
					IntentSender intentSender = pendingIntent.getIntentSender();
					PackageInstaller packageInstaller = ctx.getPackageManager().getPackageInstaller();
					packageInstaller.uninstall(info.dcId, intentSender);				
				}
			}
			Log.d(TAG, "Generic Installer IPL install result =" + res);
			Event event = new Event("D2B_SCOMO_INSTALL_RESULT")
					.addVar(new EventVar("DMA_VAR_SCOMO_INSTALL_COMP_RESULT", res))
					.addVar(new EventVar("INSTANCE_VAR", SmmCommonConstants.RB_SINGLE_INSTANCE_ID));
			((ClientService) ctx).sendEvent(event);
		}
		else if ("B2D_SCOMO_GET_ERC_RESPONSE".equals(ev.getName())) {
			int result = ev.getVarValue("VAR_SCOMO_ERC_RESULT");
			String resultStr = result == RESULT_OK ? OPERATION_SUCCEED : OPERATION_FAILED;
			String compId = new String(ev.getVarStrValue("VAR_SCOMO_DC_ID"));

			Log.d(TAG, "Get ERC for component "+ compId + " " + resultStr + ", result " + result);
			if (result == RESULT_OK) {
				Log.d(TAG, "ERC: " + ev.getVarStrValue("VAR_SCOMO_ERC"));
			}
		}
		else if ("B2D_SCOMO_SET_ERC_RESPONSE".equals(ev.getName())) {
			int result = ev.getVarValue("VAR_SCOMO_ERC_RESULT");
			String resultStr = result == RESULT_OK ? OPERATION_SUCCEED : OPERATION_FAILED;
			String compId = new String(ev.getVarStrValue("VAR_SCOMO_DC_ID"));

			Log.d(TAG, "Set ERC for component " + compId + " " + resultStr + ", result " + result);
		}
		else if ("B2D_SCOMO_GET_DP_ERC_RESPONSE".equals(ev.getName())) {
			int result = ev.getVarValue("VAR_SCOMO_ERC_RESULT");
			String resultStr = result == RESULT_OK ? OPERATION_SUCCEED : OPERATION_FAILED;
			Log.d(TAG, "Get Dp ERC " + resultStr);
			if (result == RESULT_OK) {
				Log.d(TAG, "ERC: " + ev.getVarStrValue("VAR_SCOMO_ERC"));
			}
		}
		else if ("B2D_SCOMO_SET_DP_ERC_RESPONSE".equals(ev.getName())) {
			int result = ev.getVarValue("VAR_SCOMO_ERC_RESULT");
			String resultStr = result == RESULT_OK ? OPERATION_SUCCEED : OPERATION_FAILED;
			Log.d(TAG, "Set Dp ERC " + resultStr);
		}
		Log.d(TAG, "- GenericInstallerHandler receive events" + ev.getName());
	}

	class GenericInstallDCInfo {
		int mode = -1;
		String dpLocation = null;
		String dcId = null;
		long dcOffset = 0;
		long dcLength = 0;
		int currType = 0;

		public GenericInstallDCInfo(Event ev) {
			mode = ev.getVarValue("DMA_VAR_SCOMO_MODE");

			byte[] d = ev.getVarStrValue("DMA_VAR_SCOMO_DP_LOCATION");
			if (d != null) {
				dpLocation = new String(d);
			}

			d = ev.getVarStrValue("DMA_VAR_SCOMO_DC_ID");
			if (d != null) {
				dcId = new String(d);
			}

			dcOffset = ev.getVarLongValue("DMA_VAR_SCOMO_DC_OFFSET");

			dcLength = ev.getVarLongValue("DMA_VAR_SCOMO_DC_LENGTH");

			currType = ev.getVarValue("DMA_VAR_SCOMO_DC_CURRTYPE");
		}

		public int getMode() {
			return mode;
		}

		public String getDpLocation() {
			return dpLocation;
		}

		public String getDcId() {
			return dcId;
		}

		public long getDcOffset() {
			return dcOffset;
		}

		public long getDcLength() {
			return dcLength;
		}

		public int getCurrType() {
			return currType;
		}

		public void setCurrType(int currType) {
			this.currType = currType;
		}

		@Override
		public String toString() {
			return "GenericInstallDCInfo [mode=" + mode + ", dpLocation="
					+ dpLocation + ", dcId=" + dcId + ", dcOffset=" + dcOffset
					+ ", dcLength=" + dcLength + ", currType=" + currType + "]";
		}
	}
}

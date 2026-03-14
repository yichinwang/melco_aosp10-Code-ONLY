/*
 *******************************************************************************
 *
 * FwInstallRequestHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.redbend.app.Event;
import com.redbend.app.EventHandler;


/**
 * 
 */
public class FwInstallRequestHandler extends EventHandler
{
	private final static String LOG_TAG = "FwInstallRequestHandler";
	public final static String RESULT_FILE = "/result";

	public FwInstallRequestHandler(Context ctx) {
		super(ctx);
	}
	
	@Override
	protected void genericHandler(Event ev) {
		// TODO: #migration_fixme
//		Log.d(LOG_TAG, "genericHandler");
//		DualPartInstallerInt dualPartInstaller;
//		boolean isSimulation = ctx.getResources().getBoolean(R.bool.isABUpdateSimulation);
//		if (isSimulation) {
//			dualPartInstaller = new DualPartInstallerSim();
//		} else {
//			dualPartInstaller = new DualPartInstallerImpl();
//		}
//
//		String zipPath = null;
//		try {
//			byte[] b = ev.getVar("DMA_VAR_OTA_ZIP_FILE_PATH").getStrValue();
//			if (b != null) {
//				zipPath = new String(ev.getVar("DMA_VAR_OTA_ZIP_FILE_PATH").getStrValue());
//			}
//		} catch (Exception e) {}
//
//		int insPhase = ev.getVarValue("DMA_VAR_INS_PHASE");
//
//		dualPartInstaller.install(ctx, zipPath, insPhase);
	}
}

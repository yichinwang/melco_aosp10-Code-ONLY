/*
 *******************************************************************************
 *
 * ScomoConfirmProgressBase.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Base class for:
 * - ScomoConfirm
 * - ScomoDownloadInterrupted
 * - ScomoDownloadProgress
 * - ScomoInstallConfirm
 * - ScomoInstallProgress
 */

package com.redbend.client.ui;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Formatter;
import java.util.Vector;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.webkit.URLUtil;
import android.widget.TextView;

import androidx.core.content.FileProvider;

import com.redbend.app.DilActivity;
import com.redbend.app.Event;
import com.redbend.client.uialerts.DdTextHandler;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;


public abstract class ScomoConfirmProgressBase extends DilActivity {
	
	protected final static String D2B_SCOMO_ACCEPT = "D2B_SCOMO_ACCEPT";
	protected final static String D2B_SCOMO_POSTPONE = "D2B_SCOMO_POSTPONE";
	protected final static String D2B_SCOMO_CANCEL = "D2B_SCOMO_CANCEL";
	protected final static String D2B_SCOMO_PAUSE = "D2B_SCOMO_PAUSE";
	protected final static String D2B_SCOMO_RESUME = "D2B_SCOMO_RESUME";
	protected final static String DMA_VAR_IS_POSTPONE_ENABLED = "DMA_VAR_IS_POSTPONE_ENABLED";
	protected final static String DMA_VAR_SCOMO_CRITICAL = "DMA_VAR_SCOMO_CRITICAL";
	protected final static String DMA_VAR_DP_SIZE_MULTI = "DMA_VAR_DP_SIZE_MULTI";
	protected final static String DMA_VAR_CAMPAIGN_NAME = "DMA_VAR_CAMPAIGN_NAME";
	private static final char DELIMITER = 0x1F;

	@Override
	public void onDestroy() {
		super.onDestroy();
		File fileToDelete = new File(getExternalFilesDir(null), "RELEASE_NOTES.html");
		Log.d(LOG_TAG, "File to delete : " + fileToDelete.getName());
		fileToDelete.delete();
	}

	protected String formatSize(long size){
		Log.d(LOG_TAG, "formatSize:" + size);
		long BASE = 1024, KB = BASE, MB = KB*BASE, GB = MB*BASE;		
		BigDecimal valDec = null;
		String valueType = null;
		
		if(size >= GB) {		
			valDec = BigDecimal.valueOf((double)size/GB);
			valueType = getString(R.string.GB);
		}
		else if(size >= MB) {
			valDec = BigDecimal.valueOf((double)size/MB);
			valueType = getString(R.string.MB);
		}
		else if(size >= KB) {
			valDec = BigDecimal.valueOf((double)size/KB);
			valueType = getString(R.string.KB);
		}
		if (valDec != null && valueType != null) {
			BigDecimal roundedDec = valDec.setScale(1, BigDecimal.ROUND_UP);
			DecimalFormat df = new DecimalFormat("#.#");
			return df.format(roundedDec.doubleValue()) + " " + valueType;
		}
		else {
			valDec = null;
			valueType = null;
		}
		
		return size + " " + getString(R.string.bytes);
	}	
	
	private String getDpMultiSizes(Event ev) {
		String dpSizes = null;
		byte dpSizesByte [] =  ev.getVarStrValue(DMA_VAR_DP_SIZE_MULTI);
		if (dpSizesByte != null){
			dpSizes = new String(dpSizesByte);  
			dpSizes = dpSizes.replace(DELIMITER, ',');
			// if 1 DP file use the int size and format
			int numberOfDPSizes = dpSizes.split(",").length;
			if (numberOfDPSizes <= 1){
				long dpSize = Long.parseLong(dpSizes);
				if (dpSize != 0) {
					dpSizes = formatSize(dpSize);
				}
			}
		}
		return dpSizes;
	}
	
	protected String getDpSizeText(Event ev){
		String retVal = "";
		String dpSize = getDpMultiSizes(ev);
		
		if (dpSize != null) {
			retVal = getString(R.string.size) + ": " + dpSize;
		}
		return retVal;
	}

	protected String getCampaignName(Event ev) {
		String campaignName = null;
		try {
			byte[] rawCampaignName = ev.getVarStrValue(DMA_VAR_CAMPAIGN_NAME);
			if (rawCampaignName != null) {
				campaignName = new String(rawCampaignName);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return campaignName;
	}
	
	protected static String getAppListString(Context inCtx, Event ev, boolean inUpdate){		
		Vector<DdTextHandler.AppNameVersion> appNameVersions = DdTextHandler.getApplicationsNames(ev, inUpdate);
		
		if(appNameVersions == null || appNameVersions.size() == 0){
			return "";
		}
		
		StringBuilder appsList = new StringBuilder();		
		for(DdTextHandler.AppNameVersion appNameVersion: appNameVersions){			
			StringBuilder applicationAttribute = new StringBuilder();
			if (!inUpdate) {
				// version is all zeroes, add name only to dpRemoveText
				applicationAttribute.append("-");
				applicationAttribute.append(appNameVersion.m_name);
				applicationAttribute.append("\n");
			} 
			else {
				// version is not all zeroes, add name + version to dpUpdateText				
				String  nameVersion;
				if (appNameVersion.m_version.length() > 0 && appNameVersion.m_name.length() > 0) { 
					// If got version, then return full pkg name
					Formatter format = new Formatter();
					nameVersion = 
						format.format(inCtx.getString(R.string.sw_component_string), appNameVersion.m_name, appNameVersion.m_version).toString();
					format.close();
				}
				else {
					// return only name without version
					nameVersion = appNameVersion.m_name;
				}
				applicationAttribute.append("-");
				applicationAttribute.append(nameVersion);
				applicationAttribute.append("\n");
			}
			appsList.append(applicationAttribute);
		}
		return appsList.toString();
	}
}

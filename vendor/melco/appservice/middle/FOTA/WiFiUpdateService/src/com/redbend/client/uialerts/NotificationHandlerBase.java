/*
 *******************************************************************************
 *
 * NotificationHandlerBase.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Base class for:
 * - InstallDoneNotificationHandler
 * - ProgressNotificationHandler
 */

package com.redbend.client.uialerts;

import java.util.Formatter;
import java.util.Vector;

import android.content.Context;
import android.os.Build;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.NotificationBuilder;
import com.redbend.swm_common.SmmCommonConstants;

import com.mitsubishielectric.ahu.appservice.ota.rb.R;
public abstract class NotificationHandlerBase extends EventHandler {
	
	protected final String LOG_TAG = getClass().getSimpleName();
	
	protected static class NotificationBaseBuilder extends NotificationBuilder {
		protected int mResIdSingleApp = -1; //resource for string if there is one application only
		protected int mResIdAppsList = -1; //resource for string if there are a few applications  
		protected int mAppListLen = 0;
		protected String mAppsList = null;

		public static NotificationBaseBuilder getInstance(Context context){
			NotificationBaseBuilder notificationBuilder = null;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
				notificationBuilder = new NotificationBaseBuilder(context, context.getString(R.string.notify_channel_id));
			} else {
				notificationBuilder = new NotificationBaseBuilder(context);
			}
			return notificationBuilder;
		}
		public NotificationBaseBuilder(Context context) {
			super(context);
		}
		public NotificationBaseBuilder(Context context, String channelId) {
			super(context, channelId);
		}

		public NotificationBaseBuilder setResIdSingleApp(int resIdSingleApp) {
			this.mResIdSingleApp = resIdSingleApp;
			return this;
		}

		public NotificationBaseBuilder setResIdAppsList(int resIdAppsList) {
			this.mResIdAppsList = resIdAppsList;
			return this;
		}

		public NotificationBaseBuilder setAppListLen(int appListLen) {
			this.mAppListLen = appListLen;
			return this;
		}

		public NotificationBaseBuilder setAppsList(String appsList) {
			this.mAppsList = appsList;
			return this;
		}

		@Override
		protected void setupTexts() {
			setContentTitle(NotificationHandlerBase.getContentTitle(mContext, mAppListLen, mAppsList, mResIdAppsList));
			setContentText(NotificationHandlerBase.getContentText(mContext, mAppListLen, mContentTextId, mAppsList));
			setTicker(NotificationHandlerBase.getTickerText(mContext, mAppListLen, mResIdSingleApp, mAppsList, mResIdAppsList));
		}
	}

	protected int m_resIdSingleApp = -1; //resource for string if there is one application only
	protected int m_resIdAppsList = -1; //resource for string if there are a few applications
	protected int m_resIdContentText = -1; //resource for a string in content text line, e.g. "Downloading"  
	protected int m_appListLen = 0;
	protected String m_appsList = null;
	protected NotificationBaseBuilder m_notificationBuilder = null;
	protected String m_eventName = null;
	protected int m_largeIconResId;
	protected int m_smallIconResId;
	protected boolean  m_isInstall = true;
	protected static int ERROR = -1;
	protected static int SUCCESS = 0;
	protected MoType m_moType;

	public NotificationHandlerBase(Context ctx) {
		super(ctx);
		// TODO Auto-generated constructor stub
	}
	
	protected enum MoType{
		SCOMO,
		FUMO,
		FUMO_IN_SCOMO
	}
	
	private static String formatApplicationNamesToString(
			Vector<DdTextHandler.AppNameVersion> inFullApplicationNames) {
		StringBuilder appList = new StringBuilder();
		int counter = 0;
		for (DdTextHandler.AppNameVersion fullApplicationName : inFullApplicationNames) {
			if (counter > 0) {
				appList.append(", ");
			}
			appList.append(fullApplicationName.m_name);
			counter++;
		}
		return appList.toString();
	}
	
	protected void prepareApplicationNamesString(Event ev){
		m_appListLen = 0;
		m_appsList = null;
		m_isInstall = true;
		if(m_moType == MoType.FUMO){
			m_appListLen = 1;
			m_appsList = ctx.getString(R.string.fumo_update);
		} else {
			Vector<DdTextHandler.AppNameVersion> appNameVersion = DdTextHandler
					.getApplicationsNames(ev, true);
			if (appNameVersion == null) {
				return;
			}
			if (appNameVersion.size() == 0) {
				m_isInstall = false;
				appNameVersion = DdTextHandler.getApplicationsNames(ev, false);
			}
			m_appListLen = appNameVersion.size();
			m_appsList = formatApplicationNamesToString(appNameVersion);
		}
	}
	
	// create string for ticker text:
	protected static String getTickerText(Context ctx, int appListLen, int resIdSingleApp, String appsList, int resIdAppsList) {
		if (appListLen == 0) {
			return "";
		}		
		
		StringBuilder textResult = new StringBuilder();
		Formatter formatter = new Formatter();
		if(appListLen == 1){
			textResult.append(formatter.format(
					ctx.getString(resIdSingleApp), appsList)
					.toString());
		}else {
			textResult.append(formatter.format(
					ctx.getString(resIdAppsList), appListLen).toString());
		}
		
		formatter.close();
		return textResult.toString();
	}
	
	// Get apps list names if there are more than one app else return 
	// a predefined string, e.g.: installing 
	protected static String getContentText(Context ctx, int appListLen, int resIdContentText, String appsList) {
		if (appListLen == 0) {
			return "";
		}
		
		StringBuilder textResult = new StringBuilder();
		if(appListLen == 1){
			textResult.append(ctx.getString(resIdContentText));
		}else { 
			textResult.append(appsList);
		}
		
		return textResult.toString();
	}
	
	// 
	protected static String getContentTitle(Context ctx, int appListLen, String appsList, int resIdAppsList) {
		if (appListLen == 0) {
			return "";
		}
		StringBuilder textResult = new StringBuilder();
		if(appListLen == 1){
			textResult.append(appsList);
		}else {
			Formatter formatter = new Formatter();
			textResult.append(formatter.format(
					ctx.getString(resIdAppsList), appListLen).toString());
			formatter.close();
		}
		return textResult.toString();
	}
	
	protected static MoType getMoType(int inMoType) {
		switch (inMoType) {
		case SmmCommonConstants.E_DP_Type_Fumo:
			return MoType.FUMO;
		case SmmCommonConstants.E_DP_Type_FumoInScomo:
			return MoType.FUMO_IN_SCOMO;
		default:
			return MoType.SCOMO;
		}
	}
	
	protected abstract int initiate(Event ev);
}

/*
 *******************************************************************************
 *
 * ProgressNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a download progress notification, or handles a download failure or
 * cancellation. The current progress value is defined in DMA_VAR_DL_PROGRESS or
 * DMA_VAR_INSTALL_PROGRESS.
 * 
 * Receives DIL events:
 * B2D_SCOMO_DL_PROGRESS (not silent update only, background only)
 * DMA_MSG_SCOMO_INSTALL_PROGRESS (not silent update only, background only)
 */

package com.redbend.client.uialerts;

import android.app.Notification.Builder;
import android.content.Context;
import android.os.Build;

import com.redbend.app.Event;
import com.redbend.app.FlowManager;
import com.redbend.app.NotificationBuilder;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Display progress notification
 */
public class ProgressNotificationHandler extends NotificationHandlerBase {
	
	private static final int MAX_PROGRESS = 100;	
	private static final String B2D_SCOMO_INSTALL_PROGRESS_UI = "B2D_SCOMO_INSTALL_PROGRESS_UI";
//	private static final String DMA_VAR_SCOMO_INSTALL_PROGRESS = "DMA_VAR_SCOMO_INSTALL_PROGRESS";
	private static final String DMA_VAR_DL_PROGRESS = "DMA_VAR_DL_PROGRESS";

	private static class ProgressNotificationBuilder extends NotificationBaseBuilder {
		private int mDownloadPercentageResId = -1;
		private int mProgressPercentage = -1;

		public static ProgressNotificationBuilder getInstance(Context context){
			ProgressNotificationBuilder notificationBuilder = null;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
				notificationBuilder = new ProgressNotificationBuilder(context, context.getString(R.string.notify_channel_id));
			} else {
				notificationBuilder = new ProgressNotificationBuilder(context);
			}
			return notificationBuilder;
		}
		public ProgressNotificationBuilder(Context context) {
			super(context);
		}
		public ProgressNotificationBuilder(Context context, String channelId) {
			super(context, channelId);
		}

		public boolean areTextChanged(int resIdSingleApp, int resIdAppsList, int appListLen, int resIdContentText, String appsList) {
			if (mAppsList == null && appsList == null) {
				return ((mResIdSingleApp != resIdSingleApp) || (mResIdAppsList != resIdAppsList)
						|| (mAppListLen != appListLen) || (mContentTextId != resIdContentText));
			} else if (mAppsList != null && appsList != null) {
				return ((mResIdSingleApp != resIdSingleApp) || (mResIdAppsList != resIdAppsList)
						|| (mAppListLen != appListLen) || (mContentTextId != resIdContentText) || (!mAppsList.equals(appsList)));
			} else {
				return true;
			}
		}

		public ProgressNotificationBuilder setDownloadResId(int downloadResId) {
			this.mDownloadPercentageResId = downloadResId;
			return this;
		}

		@Override
		public Builder setProgress(int max, int progress, boolean indeterminate) {
			mProgressPercentage = progress;
			return super.setProgress(max, progress, indeterminate);
		}

		@Override
		protected void setupTexts() {
			super.setupTexts();
			if (mDownloadPercentageResId != -1 && mProgressPercentage != -1) {
				setSubText(mContext.getString(mDownloadPercentageResId, mProgressPercentage));
			}
		}
	}

//	private String m_downloadingPercentage = null;
	private int m_progressPercentage;
	
	private static int[] m_appsListActionResIdsArray = new int[]{
		R.string.installing_x_apps,                     /*SCOMO_INSTALL*/
		R.string.removing_x_apps,						/*SCOMO_REMOVE*/
		R.string.downloading_x_apps,					/*SCOMO_DOWNLOAD*/
		R.string.fumo_update,							/*FUMO_INSTALL*/
		R.string.fumo_update,							/*FUMO_DOWNLOAD*/
		R.string.installing_x_updates,					/*FUMO_AND_SCOMO_INSTALL*/
		R.string.downloading_x_updates};				/*FUMO_AND_SCOMO_DOWNLOAD*/
	
	

	public ProgressNotificationHandler(Context ctx) {
		super(ctx);
	}
	
	private int getCorrectIndex(boolean isDownloadingEvent) {
		 boolean conditionsArray[] = new boolean[] {
				(m_moType == MoType.SCOMO && m_isInstall && !isDownloadingEvent), 		/*SCOMO_INSTALL*/
				(m_moType == MoType.SCOMO && !m_isInstall && !isDownloadingEvent),		/*SCOMO_REMOVE*/
				(m_moType == MoType.SCOMO && isDownloadingEvent),							/*SCOMO_DOWNLOAD*/
				(m_moType == MoType.FUMO && !isDownloadingEvent),							/*FUMO_INSTALL*/
				(m_moType == MoType.FUMO && isDownloadingEvent),							/*FUMO_DOWNLOAD*/
				(m_moType == MoType.FUMO_IN_SCOMO && m_isInstall && !isDownloadingEvent),	/*FUMO_AND_SCOMO_INSTALL*/
				(m_moType == MoType.FUMO_IN_SCOMO && isDownloadingEvent)					/*FUMO_AND_SCOMO_DOWNLOAD*/
			};
			
			for (int i = 0; i < conditionsArray.length; i++) {
				if(conditionsArray[i]){
					return i;
				}
			}
			return ERROR;
	}

	@Override
	protected int initiate(Event ev) {
		m_eventName = ev.getName();
		boolean isDownloadingEvent = true;
		m_moType = getMoType(ev.getVarValue("DMA_VAR_OPERATION_TYPE"));
		
		prepareApplicationNamesString(ev);		
		if (m_appListLen == 0) {
			return ERROR;
		}
		
		if (m_eventName.equals(B2D_SCOMO_INSTALL_PROGRESS_UI)) {
			// installation event
			isDownloadingEvent = false;
			if(!m_isInstall){ //removing
				m_smallIconResId = R.drawable.uninstall_anim;
				m_resIdSingleApp = R.string.scomo_remove_progress;
				m_resIdContentText = R.string.removing;				
			}else{	//installing
				m_smallIconResId = android.R.drawable.stat_sys_download;
				m_resIdSingleApp = R.string.scomo_install_progress;
				m_resIdContentText = R.string.installing;
//				progressStatusVarName = DMA_VAR_SCOMO_INSTALL_PROGRESS;				
			}
		}else{
			m_resIdSingleApp = R.string.scomo_downloading_notify_title;
			m_resIdContentText = R.string.downloading;
				try {
					m_progressPercentage = ev.getVar(DMA_VAR_DL_PROGRESS)
							.getValue();
				} catch (Exception e) {
					Log.e(LOG_TAG, "Wrong event " + m_eventName + " value "
							+ DMA_VAR_DL_PROGRESS);
					return ERROR;
			}
			m_smallIconResId = android.R.drawable.stat_sys_download;
		}

		int index = getCorrectIndex(isDownloadingEvent);
		if(index == ERROR){
			return ERROR;
		}
		m_resIdAppsList = m_appsListActionResIdsArray[index];
		return SUCCESS;
	}
	
	@Override
	protected NotificationBuilder notificationHandler(Event ev, int flowId)
			throws CancelNotif {
		Log.d(LOG_TAG, "+notificationHandler");	
		
		if(initiate(ev) == ERROR){
			Log.d(LOG_TAG, "-notificationHandler=>initiate notification problems, return null");	
			return null;
		}
		Log.d(LOG_TAG, "notificationHandler=>Received event " + m_eventName);
		
		ProgressNotificationBuilder builder = null;
		boolean isDownloadingEvent = 
				m_eventName.equals(B2D_SCOMO_INSTALL_PROGRESS_UI) ? 
						false : true;

//		// check if its new event or not
		if (m_notificationBuilder == null
				|| ((ProgressNotificationBuilder)m_notificationBuilder).areTextChanged(m_resIdSingleApp,
						m_resIdAppsList, m_appListLen, m_resIdContentText, m_appsList)) {
			builder = ProgressNotificationBuilder.getInstance(ctx);
			builder.setSmallIcon(m_smallIconResId)
					.setOngoing(true)
					.setAutoCancel(true)
					.setContentIntent(
							FlowManager.getReturnToFgIntent(ctx, flowId));
			
			builder.setResIdSingleApp(m_resIdSingleApp)
				.setResIdAppsList(m_resIdAppsList)
				.setAppListLen(m_appListLen)
				.setAppsList(m_appsList)
				.setContentTextId(m_resIdContentText);
			m_notificationBuilder = builder;
		}
	
		if (isDownloadingEvent) {// download
			Log.d(LOG_TAG, "notificationHandler=>displaying progress: "
					+ m_progressPercentage + "%");
			((ProgressNotificationBuilder)m_notificationBuilder).setDownloadResId(R.string.downloading_percentage)
				.setProgress(MAX_PROGRESS, m_progressPercentage, false);	
		}
		Log.d(LOG_TAG, "-notificationHandler");
		return m_notificationBuilder;
	}
}

/*
 *******************************************************************************
 *
 * InterruptionNotificationHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Displays a notification that the download was interrupted.
 *
 * Receives DIL events:
 * B2D_DNLD_FAILURE (not silent update only, background only)
 * B2D_SCOMO_DL_CANCELED_UI (background only)
 */

package com.redbend.client.uialerts;

import java.util.EmptyStackException;

import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.redbend.client.ui.DataSaverNotification;

import com.redbend.app.*;
import com.redbend.client.ClientService;
import com.redbend.client.DataSaverUtils;

import android.content.Context;
import android.os.Build;
import com.redbend.android.RbException.VdmError;

/**
 * Display notification that the download was interrupted.
 */
public class InterruptionNotificationHandler extends EventHandler {

	private final String LOG_TAG = "InterruptionNotificationHandler::";
	private final static int ERR_TYPE_DL_CANCELED_DUE_TO_POLICY = 0x639A;
	
	private static class InterruptionNotificationBuilder extends NotificationBuilder {
		public static InterruptionNotificationBuilder getInstance(Context context){
			InterruptionNotificationBuilder notificationBuilder = null;
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
				notificationBuilder = new InterruptionNotificationBuilder(context, context.getString(R.string.notify_channel_id));
			else
				notificationBuilder = new InterruptionNotificationBuilder(context);
			return notificationBuilder;
		}
		public InterruptionNotificationBuilder(Context context) {
			super(context);
		}
		public InterruptionNotificationBuilder(Context context, String channelId) {
			super(context, channelId);
		}

		@Override
		protected void setupTexts() {
			if (this.mContentTitleId != -1) {
				setContentTitle(this.mContext.getText(this.mContentTitleId));
			}
			if (this.mContentTextId != -1) {
				setContentText(this.mContext.getText(this.mContentTextId));
			}
			if (this.mContentTitleId != -1 && this.mContentTextId != -1) {
				String ticker = this.mContext.getText(this.mContentTitleId) + "-" + this.mContext.getText(this.mContentTextId);
				setTicker(ticker);
			}
		}
	}

	private static enum NetworkUIReason {
			E_FAILURE_UI_NO_ERROR,
			E_FAILURE_UI_UNKNOWN,
			E_FAILURE_UI_ROAMING,
			E_FAILURE_UI_NO_NETWORK,
			E_FAILURE_UI_WIFI_ONLY_WIFI_OFF
		 }
	
	public InterruptionNotificationHandler(Context ctx) {
		super(ctx);
	}	
	
	private int getNumOfRetries(Event event){
		try {
			EventVar retriesCount = null;
			retriesCount = event
					.getVar("DMA_VAR_DL_RETRY_COUNTER");
			return retriesCount.getValue();
		} catch (Exception e) {
			Log.e(LOG_TAG, e.toString());
			return 0;
		}
	}

	@Override
	protected NotificationBuilder notificationHandler(Event event, int flowId)
		throws CancelNotif {
		String eventName = event.getName();
		Log.d(LOG_TAG, "event name: " + eventName);

		//check about notify datasaver 
		if (DataSaverNotification.isDataSaverCase(ctx, event) && DataSaverUtils.getDataSaverShouldNotifyFlag(ctx)){
			NotificationBuilder notificationBuilder = DataSaverNotification.build(ctx, R.string.datasaver_whitelist_req_notify_title, 
						R.string.datasaver_whitelist_req_notify_msg);
			DataSaverUtils.setDataSaverShouldNotifyFlag(ctx, false);
			return notificationBuilder;		
		}
		Log.d(LOG_TAG, "notificationHandler=> Data saver notification not displayed.");
		
		if (finishFlow(event))
			return null;
		// If DL resume counter > 1 we don't show any more notifications so the user
		// won't see a notification per retry
		if (getNumOfRetries(event) > 0)
			return null;
		
		int text = getText(event);		
		
		NotificationBuilder notificationBuilder = InterruptionNotificationBuilder.getInstance(ctx);
		notificationBuilder.setContentTitleId(R.string.dl_interruption_notify_title)
			.setContentTextId(text)
			.setSmallIcon(R.drawable.ic_notify_failure)
			.setOngoing(false)
			.setAutoCancel(true)
			.setContentIntent(FlowManager.getReturnToFgIntent(ctx, flowId));
		Log.d(LOG_TAG, "-notificationHandler=>text for notification: " + ctx.getText(text));
		return notificationBuilder;
	}
	
	private int getText(Event event) {
		
		int text = R.string.dl_interruption_notify;

		if (event.getName().equals("B2D_DNLD_FAILURE")) {
			EventVar network_reason_var = null;
			EventVar err_var = null;
			try {
				network_reason_var = event.getVar("DMA_VAR_NETWORK_UI_REASONS");
				err_var = event.getVar("DMA_VAR_ERROR");
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				network_reason_var = null;
				err_var = null;
			}

			if (network_reason_var != null) {
				int network_interrupt_reason_val = network_reason_var.getValue();
				
				Log.d(LOG_TAG, "getText=>network_interrupt_reason = "
						+ network_interrupt_reason_val);
				
				if (network_interrupt_reason_val == NetworkUIReason.E_FAILURE_UI_WIFI_ONLY_WIFI_OFF
						.ordinal()) {
					text = R.string.wifi_only;
				} else if (network_interrupt_reason_val == NetworkUIReason.E_FAILURE_UI_ROAMING
						.ordinal()) {
					text = R.string.roaming_zone;
				} else if (network_interrupt_reason_val == NetworkUIReason.E_FAILURE_UI_NO_NETWORK
						.ordinal()) {
					text = R.string.no_network;
				}
			}
			if (err_var != null) {
				if (err_var.getValue() == VdmError.PURGE_UPDATE.val) {
					text = R.string.cancel_due_purge;
				} else if (err_var.getValue() == VdmError.COMMS_HTTP_FORBIDDEN.val) {
					text = R.string.url_expiration;
				} else if (err_var.getValue() == ERR_TYPE_DL_CANCELED_DUE_TO_POLICY) {
					text = R.string.Update_rejected_due_to_policy;
				}				
			}
		} else if (event.getName().equals("B2D_SCOMO_DL_CANCELED_UI")) {
			text = R.string.download_canceled;
		} else if (event.getName().equals("B2D_DL_INST_ERROR_UI")) {
			text = R.string.user_interaction_timeout;
			
			EventVar err_var = null;
			try {
				err_var = event.getVar("DMA_VAR_ERROR");
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (err_var != null) {
				if (err_var.getValue() == VdmError.PURGE_UPDATE.val) {
					text = R.string.cancel_due_purge;
				}
				// TODO: fixme
				// } else if (err_var.getValue() == ErrorHandler.ERR_TYPE_FLOW_SUSPENDED) {
				// 	text = R.string.suspend_due_urgent;
				// }
			}
		} 
		return text;
	}
	
	private boolean finishFlow(Event ev) {
		try {
			EventVar willRetry = ev.getVar("DMA_VAR_DL_WILL_RETRY");
			EventVar retryCounter = ev.getVar("DMA_VAR_DL_RETRY_COUNTER");
			
			if (willRetry == null)
				return false;
			if (willRetry.getValue() == 0 && retryCounter.getValue() != 0) {
				//Stopping the flow as DL resume has finished its work
				((ClientService)ctx).requestFinishFlow(1, false);
				return true;
			}
		} catch (EmptyStackException e) {
			Log.e(LOG_TAG, e.toString());
		} catch (Exception e) {
			Log.e(LOG_TAG, e.toString());
		}
		return false;
	}
}

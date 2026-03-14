/*
 *******************************************************************************
 *
 * LoadingActivity.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Notifies the end-user that the device is checking for new updates.
 *
 * Receives DIL events:
 * B2D_USER_SESSION_TRIGGERED (foreground only)
 */

package com.redbend.client.ui;

import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
import com.redbend.app.DilActivity;
import com.redbend.app.Event;

/**
 * Notify end-user that the installation is complete.
 */
public class LoadingActivity extends DilActivity {
	private TextView m_textView;
	private Button m_confirmButton;
	private int LOADING_PAGE_CHECKING = 0;

	@Override
	protected void setActiveView(boolean start, Event ev) {
		setContentView(R.layout.loading_activity);
		m_textView = (TextView) findViewById(R.id.loading_text);
		m_confirmButton = (Button) findViewById(R.id.ConfirmButton);
		m_confirmButton.setOnClickListener(new OnClickListener() {
			public void onClick(View v) {
				Log.i(LOG_TAG,
						"LoadingActivity: 'ok' button was clicked, finish activity");
				moveTaskToBack(true);
			}
		});
		updateText(ev);
	}

	@Override
	protected void newEvent(Event ev) {
		updateText(ev);
	}

	private void updateText(Event ev) {
		String resultText = "";
		String eventName = ev.getName();

		if (eventName.equals("B2D_DP_PROCESSING_UPDATE_UI")) {
			resultText = getString(R.string.processing_update);

			m_textView.setText(resultText);
		}
		else if (eventName.equals("B2D_USER_SESSION_TRIGGERED")) {
			int messageType = ev.getVarValue("DMA_VAR_LOADING_MSG_TYPE");
			if (messageType == LOADING_PAGE_CHECKING) {
				resultText = getString(R.string.loading);
			}
			else {
				resultText = getString(R.string.scomo_dm_during_initialize);
			}

			m_textView.setText(resultText);
		}
		else {
			Log.i(LOG_TAG,
					"LoadingActivity: event is not handled");
		}
	}
}

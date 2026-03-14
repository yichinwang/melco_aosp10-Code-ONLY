/*
 *******************************************************************************
 *
 * DspValidationEventHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;
import com.redbend.app.Event;
import com.redbend.app.EventHandler;

public class DspValidationEventHandler extends EventHandler {
	public DspValidationEventHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected void genericHandler(Event ev) {
		ClientService cs = (ClientService) ctx;

		if (DspValidation.isDspValid()){
			cs.sendEvent(DspValidation.getDspValidationSuccessEvent());
		}
		else {
			cs.sendEvent(DspValidation.getDspValidationFailedEvent());
		}
	}
}

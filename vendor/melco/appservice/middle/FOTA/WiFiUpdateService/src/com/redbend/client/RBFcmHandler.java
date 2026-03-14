/*
 *******************************************************************************
 *
 * RBFcmHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.redbend.swm_common.FcmHandler;
import android.content.Context;

public class RBFcmHandler extends FcmHandler{
	
	public RBFcmHandler(Context ctx) {
		super(ctx);
	}

	@Override
	protected Class<?> getReceiverClass(){
		return RBFcmReceiver.class;
	}
}

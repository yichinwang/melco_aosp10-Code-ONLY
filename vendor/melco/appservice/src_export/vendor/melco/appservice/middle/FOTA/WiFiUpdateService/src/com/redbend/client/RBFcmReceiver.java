/*
 *******************************************************************************
 *
 * RBFcmReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.redbend.swm_common.FcmReceiver;

public class RBFcmReceiver extends FcmReceiver{
	
	@Override
	protected Class<?> getServiceClass(){
		return ClientService.class;
	}
}

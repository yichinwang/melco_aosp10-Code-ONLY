/*
 *******************************************************************************
 *
 * VdmCommFactory.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;



/**
 * @see	CommFactory
 */
public class VdmCommFactory implements CommFactory {


//	public VdmCommFactory() {
//		VdmAgnosticLog.i("mem_check", "VdmCommFactory#ctor");
//	}
	
/**
 * @see CommFactory.createRawConnection
 */

	public CommRawConnection createRawConnection() {
		return new VdmRawConnection();
	}
	
}

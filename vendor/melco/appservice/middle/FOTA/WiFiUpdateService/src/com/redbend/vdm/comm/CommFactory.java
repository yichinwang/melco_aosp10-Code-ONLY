/*
 *******************************************************************************
 *
 * CommFactory.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;



/**
 * Communication factory interface
 */
public interface CommFactory {

/**
 * Create a raw connection.
 *
 * @return	Raw connection object
 */
	public CommRawConnection createRawConnection();	
}

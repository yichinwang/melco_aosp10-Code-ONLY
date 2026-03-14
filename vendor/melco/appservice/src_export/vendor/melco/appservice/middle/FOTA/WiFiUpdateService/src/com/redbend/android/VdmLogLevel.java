/*
 *******************************************************************************
 *
 * VdmLogLevel.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.android;


/**
 * Log levels enumeration
 */
public enum VdmLogLevel {
	/** Failure - always printed */
	ERROR(1),
	
	//TRACE(2),
	
	/** Warning */
	WARNING(3),
	
	/** Notice (default level) */
	NOTICE(4),
	
	/** Info */
	INFO(5),
	
	/** Debug */
	DEBUG(6),
	
	/** Verbose */
	VERBOSE(7);
	
	/** Get integer value of enum */
	public int val() { return _val; }
	
    private VdmLogLevel(int val) {
        this._val = val;
    }
    private int _val;
}

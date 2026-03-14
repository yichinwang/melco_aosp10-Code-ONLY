/*
 *******************************************************************************
 *
 * PLLogger.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.android;


/**
 * 
 * Porting Layer Logging Interface.
 *
 * The OMA DM Protocol Engine framework uses logging functions to write log messages.
 * The implementation can write the messages to a log file, the console screen,
 * or both, as desired.<br><br>
 *
 * <b>Note:</b>
 * The OMA DM Protocol Engine framework is provided in one of two possible build
 * modes: "release" or "trace". "Release" mode eliminates most of the logging 
 * messages in order to enhance performance. "Trace" mode includes full logging, 
 * and is recommended while developing the DM client application.
 */
public interface PLLogger {

/**
 * Log a message.
 *
 * @param	level		Severity level
 *						You may choose to assign different display attributes
 *						according to severity level, for example different
 *						levels in different colors.
 * @param	message		Message to log
 */
	public void logMsg(VdmLogLevel level, String message);
}


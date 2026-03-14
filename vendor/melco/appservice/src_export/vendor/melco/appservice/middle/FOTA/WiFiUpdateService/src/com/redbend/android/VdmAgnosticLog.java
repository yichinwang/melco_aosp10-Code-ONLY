/*
 *******************************************************************************
 *
 * VdmAgnosticLog.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.android;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

/**
 * A library agnostic wrapper for android.util.Log.
 *
 * The tag is formatted to include current thread name. Format is: tag(threadname)
 * Note:
 * The use of this class is dependent upon the prior loading of the shared object
 * library in which the isRls JNI call implementation was compiled.
 * Use a class which loads the library and then calls the API or directly call
 * it if is certain that the lib was already loaded.
 * Otherwise logging is permanently disabled when the class is loaded.
 */

public class VdmAgnosticLog {

	private VdmAgnosticLog(){
	}

	private static class Logger {

		public void destroy() {
		}

		protected void logMsg(VdmLogLevel l, String message) {
		}

		public void v(String tag, String msg) {
		}

		public void v(String tag, String msg, Throwable tr) {
		}

		public void d(String tag, String msg) {
		}

		public void d(String tag, String msg, Throwable tr) {
		}

		public void i(String tag, String msg) {
		}

		public void i(String tag, String msg, Throwable tr) {
		}

		public void w(String tag, String msg) {
		}

		public void w(String tag, String msg, Throwable tr) {
		}

		public void e(String tag, String msg) {
		}

		public void e(String tag, String msg, Throwable tr) {
		}
	}

	static class EmptyLogger extends Logger {

		public void e(String tag, String msg) {
			OtaLog.w(OtaWifiRBUpdateLog.LogID.RBClient, tag, msg);
		}
		public void e(String tag, String msg, Throwable tr) {
			OtaLog.w(OtaWifiRBUpdateLog.LogID.RBClient, tag, msg, tr);
		}
	}

	static class DefaultLogger extends Logger {

		public void v(String tag, String msg) {
			Log.v(vdmTag(tag), msg);
		}
		public void v(String tag, String msg, Throwable tr) {
			Log.v(vdmTag(tag), msg, tr);
		}

		public void d(String tag, String msg) {
			Log.d(vdmTag(tag), msg);
		}
		public void d(String tag, String msg, Throwable tr) {
			Log.d(vdmTag(tag), msg, tr);
		}

		public void i(String tag, String msg) {
			Log.i(vdmTag(tag), msg);
		}
		public void i(String tag, String msg, Throwable tr) {
			Log.i(vdmTag(tag), msg, tr);
		}

		public void w(String tag, String msg) {
			Log.w(vdmTag(tag), msg);
		}
		public void w(String tag, String msg, Throwable tr) {
			Log.w(vdmTag(tag), msg, tr);
		}

		public void e(String tag, String msg) {
			OtaLog.w(OtaWifiRBUpdateLog.LogID.RBClient, tag, msg);
		}
		public void e(String tag, String msg, Throwable tr) {
			OtaLog.w(OtaWifiRBUpdateLog.LogID.RBClient, tag, msg, tr);
		}
	}

	static class PLLoggerImpl extends Logger {

		static PLLogger l;

		PLLoggerImpl(PLLogger in_l) {
			l = in_l;
			initIDs();
		}
		
		//free JNI values
		public void destroy() {
			terminate();
			l = null;
		}
		protected void logMsg(VdmLogLevel level, String message) {
			l.logMsg(level, message);
		}

		// Android Verbose = vDM Debug level
		public void v(String tag, String msg) {
			l.logMsg(VdmLogLevel.DEBUG, msg);
		}
		public void v(String tag, String msg, Throwable tr) {
			l.logMsg(VdmLogLevel.DEBUG, msg);
		}

		// Android Debug = vDM Info level
		public void d(String tag, String msg) {
			l.logMsg(VdmLogLevel.INFO, msg);
		}
		public void d(String tag, String msg, Throwable tr) {
			l.logMsg(VdmLogLevel.INFO, msg);
		}

		// Android Info = vDM Info Notice
		public void i(String tag, String msg) {
			l.logMsg(VdmLogLevel.NOTICE, msg);
		}
		public void i(String tag, String msg, Throwable tr) {
			l.logMsg(VdmLogLevel.NOTICE, msg);
		}

		// Android Warning = vDM Warning
		public void w(String tag, String msg) {
			l.logMsg(VdmLogLevel.WARNING, msg);
		}
		public void w(String tag, String msg, Throwable tr) {
			l.logMsg(VdmLogLevel.WARNING, msg);
		}

		// Android Error = vDM Error
		public void e(String tag, String msg) {
			l.logMsg(VdmLogLevel.ERROR, msg);
		}
		public void e(String tag, String msg, Throwable tr) {
			l.logMsg(VdmLogLevel.ERROR, msg);
		}
	}

	public static void v(String tag, String msg) {
		logger.v(tag, msg);
	}
	public static void v(String tag, String msg, Throwable tr) {
		logger.v(tag, msg, tr);	
	}

	public static void d(String tag, String msg) {
		logger.d(tag, msg);
	}
	public static void d(String tag, String msg, Throwable tr) {
		logger.d(tag, msg, tr);	
	}

	public static void i(String tag, String msg) {
		logger.i(tag, msg);
	}
	public static void i(String tag, String msg, Throwable tr) {
		logger.i(tag, msg, tr);	
	}
	
	public static void w(String tag, String msg) {
		logger.w(tag, msg);
	}
	public static void w(String tag, String msg, Throwable tr) {
		logger.w(tag, msg, tr);	
	}

	public static void e(String tag, String msg) {
		logger.e(tag, msg);
	}
	public static void e(String tag, String msg, Throwable tr) {
		logger.e(tag, msg, tr);	
	}
	
	private static String vdmTag(String tag) {
		return new String(tag + " (" + Thread.currentThread().getName() + ") ");
	}

	//API for non default logger implementation classes to determine the build
	//type
	public static boolean getIsRls(){
		return isRls;
	}

	//free JNI values if a non default logger is used
	public static synchronized void destroy() {
		logger.destroy();
		if (isRls) {
			logger = new VdmAgnosticLog.EmptyLogger();
		}
		else {
			logger = new VdmAgnosticLog.DefaultLogger();
		}
	}

	//set non default logger
	public static synchronized void setLogger(PLLogger l) {
		if (!isRls) {
			logger = new VdmAgnosticLog.PLLoggerImpl(l);
		}
	}

	//API used by JNI code to log with the non default logger
	protected static void logMsg(int level, String message) {
		logger.logMsg(VdmLogLevel.values()[level-1], message);
	}

	private static boolean isRelease() {
		try {
			return isRls();
		} catch (UnsatisfiedLinkError e) {
			return false;
		}
	}

	private static Logger logger;
	private static boolean isRls;
	private static native boolean isRls();
	private static native void initIDs();
	protected static native void terminate();

	static {
		isRls = isRelease();
		if (isRls) {
			logger = new VdmAgnosticLog.EmptyLogger();
		}
		else {
			logger = new VdmAgnosticLog.DefaultLogger();
		}
	}
}

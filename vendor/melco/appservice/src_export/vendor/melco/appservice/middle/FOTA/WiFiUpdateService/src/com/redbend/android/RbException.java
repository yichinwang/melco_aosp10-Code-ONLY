/*
 *******************************************************************************
 *
 * RbException.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.android;


public class RbException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * OMA DM Protocol Engine error codes
	 */
	public enum VdmError {
		
		/** Success */
		OK("VDM_ERR_OK", 0x0000), /* 0 */

		/** Invalid input */
		INVALID_INPUT_PARAM("VDM_ERR_INVALID_INPUT_PARAM", 0x0002), /* 2 */

		/** Unspecific error */
		UNSPECIFIC("VDM_ERR_UNSPECIFIC", 0x0010), /* 16 */

		/** Memory error */
		MEMORY("VDM_ERR_MEMORY", 0x0011), /* 17 */

		/** Routine called when not allowed or bad params */
		INVALID_CALL("VDM_ERR_INVALID_CALL", 0x0012), /* 18 */

		/** Attempt to call TRG_RDM_run with non-resume trigger when suspended */
		IS_SUSPENDED("VDM_ERR_IS_SUSPENDED", 0x0013), /* 19 */

		/** SyncML message Protocol or version error */
		INVALID_PROTO_OR_VERSION("VDM_ERR_INVALID_PROTO_OR_VERSION", 0x0020), /* 32 */

		/** RTK workspace buffer too small */
		RTK_BUFFER_OVERFLOW("VDM_ERR_RTK_BUFFER_OVERFLOW", 0x2002), /* 8194 */
		
		/** Start range of synchronous Exec return code (not an error) */
		EXEC_START_RANGE					("VDM_ERR_EXEC_START_RANGE", 	0x3000), /* 12288 */

		/** End range of synchronous Exec return code (not an error) */
		EXEC_END_RANGE						("VDM_ERR_EXEC_END_RANGE", 		0x3FFF), /* 16383 */

		/** Failed to create database */
		DATABASE_CREATE_FAILED("VDM_ERR_DATABASE_CREATE_FAILED", 0x4200), /* 16896 */

		/** Failed to open database */
		DATABASE_OPEN_FAILED("VDM_ERR_DATABASE_OPEN_FAILED", 0x4201), /* 16897 */

		/** Failed to insert data to database */
		DATABASE_INSERT_DATA_FAILED("VDM_ERR_DATABASE_INSERT_DATA_FAILED", 0x4202), /* 16898 */

		/** Failed to update data to database */
		DATABASE_UPDATE_DATA_FAILED("VDM_ERR_DATABASE_UPDATE_DATA_FAILED", 0x4203), /* 16899 */

		/** Failed to select data from database */
		DATABASE_SELECT_DATA_FAILED("VDM_ERR_DATABASE_SELECT_DATA_FAILED", 0x4204), /* 16900 */

		/** Failed to delete data from database */
		DATABASE_DELETE_DATA_FAILED("VDM_ERR_DATABASE_DELETE_DATA_FAILED", 0x4205), /* 16901 */

		/** Failed to purge data from database */
		DATABASE_PURGE_DATA_FAILED("VDM_ERR_DATABASE_PURGE_DATA_FAILED", 0x4206), /* 16902 */

		/** Failed to upgrade the database schema */
		DATABASE_UPGRADE_FAILED("VDM_ERR_DATABASE_UPGRADE_FAILED", 0x4207),	/* 16903 */

		/** Bad Message from server */
		BAD_MSG("VDM_ERR_BAD_MSG", 0x4230), /* 16944 */

		/** Supplied buffer isn't long enough */
		BUFFER_OVERFLOW("VDM_ERR_BUFFER_OVERFLOW", 0x6000), /* 24576 */

		/** Badly formatted input */
		BAD_INPUT("VDM_ERR_BAD_INPUT", 0x6001), /* 24577 */

		/** Tree node already exists */
		NODE_ALREADY_EXISTS("VDM_ERR_NODE_ALREADY_EXISTS", 0x6002), /* 24578 */

		/** Tree node is missing */
		NODE_MISSING("VDM_ERR_NODE_MISSING", 0x6003), /* 24579 */

		/** Parent node is missing */
		PARENT_MISSING("VDM_ERR_PARENT_MISSING", 0x6004), /* 24580 */

		/** Error in leaf node */
		LEAF_NODE("VDM_ERR_LEAF_NODE", 0x6005), /* 24581 */

		/** Leaf node expected */
		NOT_LEAF_NODE("VDM_ERR_NOT_LEAF_NODE", 0x6006), /* 24582 */

		/** Unknown property */
		UNKNOWN_PROPERTY("VDM_ERR_UNKNOWN_PROPERTY", 0x6007), /* 24583 */

		/** An attempt was made to delete a permanent node */
		PERMANENT_NODE("VDM_ERR_PERMANENT_NODE", 0x6008), /* 24584 */

		/** Not allowed by AccessType */
		NOT_ALLOWED("VDM_ERR_NOT_ALLOWED", 0x6009), /* 24585 */

		/** Client aborted */
		ABORT("VDM_ERR_ABORT", 0x600a), /* 24586 */

		/** Client access denied */
		TREE_ACCESS_DENIED("VDM_ERR_TREE_ACCESS_DENIED", 0x600b), /* 24587 */

		/** Partial write of external data not allowed */
		TREE_EXT_NOT_PARTIAL("VDM_ERR_TREE_EXT_NOT_PARTIAL", 0x600c), /* 24588 */

		/** Write of external data not allowed at this time */
		TREE_EXT_NOT_ALLOWED("VDM_ERR_TREE_EXT_NOT_ALLOWED", 0x600d), /* 24589 */

		/** May not replace */
		TREE_MAY_NOT_REPLACE("VDM_ERR_TREE_MAY_NOT_REPLACE", 0x600e), /* 24590 */

		/** Persistent storage read error */
		STORAGE_READ("VDM_ERR_STORAGE_READ", 0x600f), /* 24591 */

		/** Persistent storage write error */
		STORAGE_WRITE("VDM_ERR_STORAGE_WRITE", 0x6010), /* 24592 */

		/** Authentication failure */
		AUTHENTICATION("VDM_ERR_AUTHENTICATION", 0x6011), /* 24593 */

		/** Access denied by ACL */
		NODE_ACCESS_DENIED("VDM_ERR_NODE_ACCESS_DENIED", 0x6012), /* 24594 */

		/** External data value is not readable */
		NODE_VALUE_NOT_READABLE("VDM_ERR_NODE_VALUE_NOT_READABLE", 0x6013), /* 24595 */

		/** External data value is not writable */
		NODE_VALUE_NOT_WRITEABLE("VDM_ERR_NODE_VALUE_NOT_WRITEABLE", 0x6014), /* 24596 */

		/** Node not registered for execute */
		NODE_NOT_EXECUTABLE("VDM_ERR_NODE_NOT_EXECUTABLE", 0x6015), /* 24597 */

		/** Persistent storage item open error */
		STORAGE_OPEN("VDM_ERR_STORAGE_OPEN", 0x6016), /* 24598 */

		/** Persistent storage item commit error */
		STORAGE_COMMIT("VDM_ERR_STORAGE_COMMIT", 0x6017), /* 24599 */

		/** No more commands */
		NO_MORE_COMMANDS("VDM_ERR_NO_MORE_COMMANDS", 0x6100), /* 24832 */

		/** Missing start message command */
		MISSING_START_MESSAGE_CMD("VDM_ERR_MISSING_START_MESSAGE_CMD", 0x6101), /* 24833 */

		/** Missing end message command */
		MISSING_STATUS_CMD("VDM_ERR_MISSING_STATUS_CMD", 0x6102), /* 24834 */

		/** Optional feature not implemented */
		NOT_IMPLEMENTED("VDM_ERR_NOT_IMPLEMENTED", 0x6103), /* 24835 */

		/** Alert options parsing error */
		ALERT_PARSING_ERROR("VDM_ERR_ALERT_PARSING_ERROR", 0x6105), /* 24837 */

		/** Not enough items with Alert */
		ALERT_MISSING_ITEMS("VDM_ERR_ALERT_MISSING_ITEMS", 0x6106), /* 24838 */

		/** Not enough items with Alert */
		ALERT_MISSING_DATA("VDM_ERR_ALERT_MISSING_DATA", 0x6107), /* 24839 */

		/** Not enough items with Alert */
		NO_DATA("VDM_ERR_NO_DATA", 0x6108), /* 24840 */

		/** User cancelled or aborted the Alert */
		ALERT_USER_ABORTED("VDM_ERR_ALERT_USER_ABORTED", 0x6109), /* 24841 */

		/** Too many choices passed to implementation */
		ALERT_TOO_MANY_CHOICES("VDM_ERR_ALERT_TOO_MANY_CHOICES", 0x610a), /* 24842 */

		/** Server has sent a session-abort alert */
		ALERT_SESSION_ABORTED("VDM_ERR_ALERT_SESSION_ABORTED", 0x610b), /* 24843 */

		/** Large object item has been handled - this is not really an error */
		LO_HANDLED("VDM_ERR_LO_HANDLED", 0x610c), /* 24844 */

		/** Data is too long to pass back as a large object */
		TOO_BIG("VDM_ERR_TOO_BIG", 0x610d), /* 24845 */

		/** Command lblStatus code is failed */
		COMMAND_FAILED("VDM_ERR_COMMAND_FAILED", 0x610e), /* 24846 */

		/** The media type or format for the data item is not supported by the recipient */
		UNSUPPORTED_MEDIA("VDM_ERR_UNSUPPORTED_MEDIA", 0x610f), /* 24847 */

		/** Notification message has invalid length */
		NOTIF_BAD_LENGTH("VDM_ERR_NOTIF_BAD_LENGTH", 0x6200), /* 25088 */

		/** Notification message has invalid digest */
		NOTIF_BAD_DIGEST("VDM_ERR_NOTIF_BAD_DIGEST", 0x6201), /* 25089 */

		/** Boot message has invalid digest */
		BOOT_DIGEST("VDM_ERR_BOOT_DIGEST", 0x6202), /* 25090 */

		/** Could not get NSS for bootstrap */
		BOOT_NSS("VDM_ERR_BOOT_NSS", 0x6203), /* 25091 */

		/** Could not get PIN for bootstrap */
		BOOT_PIN("VDM_ERR_BOOT_PIN", 0x6204), /* 25092 */

		/** Bad bootstrap PIN length */
		BOOT_PINLENGTH("VDM_ERR_BOOT_PINLENGTH", 0x6205), /* 25093 */

		/** Bad bootstrap SEC value */
		BOOT_BAD_SEC("VDM_ERR_BOOT_BAD_SEC", 0x6206), /* 25094 */

		/** Bad bootstrap MAC */
		BOOT_BAD_MAC("VDM_ERR_BOOT_BAD_MAC", 0x6207), /* 25095 */

		/** Bad bootstrap message */
		BOOT_BAD_MESSAGE("VDM_ERR_BOOT_BAD_MESSAGE", 0x6208), /* 25096 */

		/** Bad bootstrap profile */
		BOOT_BAD_PROF("VDM_ERR_BOOT_BAD_PROF", 0x6209), /* 25097 */

		/** Bad trigger reason */
		TRG_BAD_REASON("VDM_ERR_TRG_BAD_REASON", 0x6210), /* 25104 */

		/** Notification message contains unsupported version info */
		NOTIF_UNSUPPORTED_VERSION("VDM_ERR_NOTIF_UNSUPPORTED_VERSION", 0x6211), /* 25105 */

		/** Bootstrap not currently allowed */
		BOOT_DISABLED("VDM_ERR_BOOT_DISABLED", 0x6212), /* 25106 */

		/** Non-DM Bootstrap message */
		CP_BOOSTRAP_WITHOUT_DM_PROFILE("VDM_ERR_CP_BOOSTRAP_WITHOUT_DM_PROFILE", 0x6213),	/* 25107 */

		/** Download object too large */
		DL_OBJ_TOO_LARGE("VDM_ERR_DL_OBJ_TOO_LARGE", 0x6214), /* 25108 */

		/*! Bad Nia Format */
		BAD_NIA_FORMAT("VDM_ERR_BAD_NIA_FORMAT", 0x6215), /* 25109 */

		/** Unsupported protocol */
		COMMS_BAD_PROTOCOL("VDM_ERR_COMMS_BAD_PROTOCOL", 0x6300), /* 25344 */

		/** Mismatched reply (XML received when WBXML sent or vice-versa) */
		COMMS_MIME_MISMATCH("VDM_ERR_COMMS_MIME_MISMATCH", 0x6301), /* 25345 */

		/** General fatal transport error */
		COMMS_FATAL("VDM_ERR_COMMS_FATAL", 0x6302), /* 25346 */

		/** General non-fatal (retriable) transport error */
		COMMS_NON_FATAL("VDM_ERR_COMMS_NON_FATAL", 0x6303), /* 25347 */

		/** Socket timeout - non-fatal (retriable) transport error */
		COMMS_SOCKET_TIMEOUT("VDM_ERR_COMMS_SOCKET_TIMEOUT", 0x6304), /* 25348 */

		/** General socket non-fatal (retriable) socket error */
		COMMS_SOCKET_ERROR("VDM_ERR_COMMS_SOCKET_ERROR", 0x6305), /* 25349 */

		/** HTTP result wasn't found */
		HTTP_RESULT_NOT_FOUND("VDM_ERR_HTTP_RESULT_NOT_FOUND",	0x6306), /* 25350 */

		/** HTTP error - non-fatal (retriable) transport error */
		COMMS_HTTP_ERROR("VDM_ERR_COMMS_HTTP_ERROR", 0x6340), /* 25408 */

		/** HTTP error - fatal (not-retriable) error */
		COMMS_HTTP_FORBIDDEN("VDM_ERR_COMMS_HTTP_FORBIDDEN", 0x6341), /* 25409 */

		/** Internal error has occurred */
		INTERNAL("VDM_ERR_INTERNAL", 0x6401), /* 25601 */

		/** Error accessing MO external storage */
		MO_STORAGE("VDM_ERR_MO_STORAGE", 0x6402), /* 25602 */

		/** User cancelled update/download */
		CANCEL("VDM_ERR_CANCEL", 0x6404), /* 25604 */

		/** Could not initiate update client */
		UPDATE_INIT("VDM_ERR_UPDATE_INIT", 0x6405), /* 25605 */

		/** DL URL is malformed or bad */
		BAD_URL("VDM_ERR_BAD_URL", 0x6406), /* 25606 */

		/** DD of DL is bad */
		BAD_DD("VDM_ERR_BAD_DD", 0x6407), /* 25607 */
		
		/*! Error while parsing Download Descriptor - descriptor size is 0*/
		BAD_DD_INVALID_SIZE("VDM_ERR_BAD_DD_INVALID_SIZE", 0x6409), /* 25609 */
		
		/** Purge incompatible update file*/
		PURGE_UPDATE("VDM_ERR_PURGE_UPDATE", 0x638C), /* 25484 */

		/** etag changed, 412 returned because of If-match: */
		COMMS_OBJECT_CHANGED("VDM_ERR_COMMS_OBJECT_CHANGED", 0x6408), /* 25608 */

		/*
		 * State machine (event driven) specific errors
		 */
		/** When calling to RDM_TRG_Run with unexpected trigger */
		OUT_OF_SYNC("VDM_ERR_OUT_OF_SYNC", 0x6500), /* 25856 */

		/*
		 * OMA DM Protocol Engine errors
		 */
		/** Error accessing registry */
		REGISTRY("VDM_ERR_REGISTRY", 0x8001), /* 32769 */

		/** Shutting down - cannot enqueue triggers or timed events */
		SHUTTING_DOWN("VDM_ERR_SHUTTING_DOWN", 0x8002), /* 32770 */

		/** Out of Bounds - an array was accessed out of bounds */
		OUT_OF_BOUNDS("VDM_ERR_OUT_OF_BOUNDS", 0x8003), /* 32771 */

		/** Download package cannot be removed */
		STORAGE_REMOVE("VDM_ERR_STORAGE_REMOVE", 0x8004), /* 32772 */

		/** Error accessing storage */
		STORAGE_SEEK("VDM_ERR_STORAGE_SEEK", 0x8005);	/* 32773 */

		private VdmError(String str, int v) {
			this.string = str;
			this.val = v;
		}

		public static VdmError fromInt(int errNum) {
			for (VdmError err : VdmError.values()) {
				if (err.val == errNum){
					return err;
				}
			}
			return VdmError.UNSPECIFIC;
		}

		public String string;
		public int val;
	}
	
	public VdmError vdmError;

	/**
	 * Constructor
	 * 
	 * @param err	Error text
	 */
	public RbException(VdmError err) {
		vdmError = err;
	}

	/**
	 * Constructor
	 * 
	 * @param err	Error number
	 */
	public RbException(int err) {
		vdmError = VdmError.fromInt(err);
	}

	/**
	 * Constructor
	 * 
	 * @param msg	Error message
	 */
	public RbException(String msg) {
		super(msg);
		int error = 0x0010; // UNSPECIFIC
		try {
			error = Integer.parseInt(msg);
		} catch (Exception e) {
			error = 0x0010; // UNSPECIFIC
		}
		vdmError = VdmError.fromInt(error);
	}

	/**
	 * Get an error message.
	 * 
	 * @return The error message
	 */
	@Override
	public String getMessage() {
		String s = super.getMessage();
		if (s == null){
			s = Integer.toString(vdmError.val);
		}
		return s;
	}

	/**
	 * Get error code.
	 * 
	 * @return Error code
	 */
	public VdmError getError() {
		return vdmError;
	}

	public int intValue() {
		return vdmError.val;
	}
}

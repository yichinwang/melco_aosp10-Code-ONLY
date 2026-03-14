/*
 *******************************************************************************
 *
 * VdmCommException.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

/**
 * Communication: Errors
 */
public class VdmCommException extends Exception {
	
/**
 * Constructor
 *
 * @param	error	The error code
 */
	public VdmCommException(int error) {
		vdmCommError = VdmCommError.fromInt(error);
	}
	
	public VdmCommException(VdmCommError error) {
		vdmCommError = error;
	}

/**
 * Communication error structure
 */	
	public enum VdmCommError {

/** Invalid input */
		INVALID_INPUT_PARAM					("VDM_ERR_INVALID_INPUT_PARAM", 0x0002),/*     2 */
	
/** Unspecific error */
		UNSPECIFIC							("VDM_ERR_UNSPECIFIC", 0x0010),			/*    16 */

/** Unsupported protocol */
		COMMS_BAD_PROTOCOL					("VDM_ERR_COMMS_BAD_PROTOCOL", 0x6300),	 /* 25344 */

/** Mismatched reply (XML received when WBXML sent or vice-versa) */
		COMMS_MIME_MISMATCH					("VDM_ERR_COMMS_MIME_MISMATCH", 0x6301), /* 25345 */

/** General fatal transport error */
		COMMS_FATAL							("VDM_ERR_COMMS_FATAL", 0x6302), 		/* 25346 */

/* start non-fatal range */

/** General non-fatal (retriable) transport error */
		COMMS_NON_FATAL						("VDM_ERR_COMMS_NON_FATAL", 0x6303), 	/* 25347 */

/** Socket timeout - non-fatal (retriable) transport error */
		COMMS_SOCKET_TIMEOUT				("VDM_ERR_COMMS_SOCKET_TIMEOUT", 0x6304), 	/* 25348 */
		
/** General socket non-fatal (retriable) socket error */
		COMMS_SOCKET_ERROR					("VDM_ERR_COMMS_SOCKET_ERROR", 0x6305), /* 25349 */

/* end of non-fatal range */

/** HTTP error - non-fatal (retriable) transport error */
		COMMS_HTTP_ERROR					("VDM_ERR_COMMS_HTTP_ERROR", 0x6340), 	/* 25408 */
		
/** URL is malformed */
		BAD_URL								("VDM_ERR_BAD_URL", 0x6406); 			/* 25606 */
		
		private VdmCommError(String str, int v) {
	    	this.string = str;
	        this.val = v;
	     }

		public int getValue() {
			return val;
		}
		
/**
 * Get the error code, given the error number.
 *
 * @param	errNum	The number
 *
 * @return	The code
 */
	    public static VdmCommError fromInt(int errNum) {
	    	for (VdmCommError err : VdmCommError.values()) {
	    		if (err.val == errNum) {
	    		    return err;
	    		}
	    	}
	    	return VdmCommError.UNSPECIFIC;
	    }

        private String string;
        private int val;
	}

/**
 * Get the error message of the current exception.
 *
 * @return	The message
 */
	@Override
	public String getMessage() {
		String s = super.getMessage();
		if (s== null) {
			s = Integer.toString(vdmCommError.val);
		}
		return s;
	}

	public VdmCommError getCommError() {
		return vdmCommError;
	}
	
	private static final long serialVersionUID = 1L;
	private VdmCommError vdmCommError;

}

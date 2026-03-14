/*
 *******************************************************************************
 *
 * CommHttpAuth.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

/**
 * Communication: HTTP Authentication
 */
public class CommHttpAuth {

/**
 * HTTP authentication levels
 */
	public enum Level { 
/** No authentication */
		NONE, 
/** Basic authentication */
		BASIC, 
/** Digest authentication. <b>Note:</b> Not supported. */
		DIGEST;
	
		static Level fromInt(int i) {
			for (Level l : Level.values()) {
				if (l.ordinal() == i) {
					return l;
				}
			}
			return NONE;
		}
	};
	
/**
 * Constructor
 * 
 * @param	level		Authentication level
 * @param	usernamePwd	B64 encoded "username:password" string
 * 
 * @throws	VdmCommException
 */
	public CommHttpAuth(Level level, String usernamePwd) throws VdmCommException {
		if (level == Level.NONE && usernamePwd != null) {
			throw new VdmCommException(VdmCommException.VdmCommError.INVALID_INPUT_PARAM);
		}
		if (level != Level.NONE && usernamePwd == null) {
			throw new VdmCommException(VdmCommException.VdmCommError.INVALID_INPUT_PARAM);
		}
		_level = level;
		if (usernamePwd != null) {
			_usernamePwd = new String(usernamePwd);
		}
	}
	
/**
 * Constructor.
 *
 * Used to copy a constructor.
 *
 * @param	auth		Constructor
 */
	public CommHttpAuth(CommHttpAuth auth) {
		this._level = auth._level;
		if (auth._usernamePwd != null) {
			this._usernamePwd = new String(auth._usernamePwd);
		}
	}

/**
 * Create an HTTP authorization header.
 *
 * @return	HTTP "Authorization:" header
 */
	public String toHttpHeaderField() {
		
		String str = null;
		if (_level != Level.NONE) {
			str = new String(_level.toString());
			str += " " + _usernamePwd;
		}
		return str;
	}

/**
 * Get HTTP authentication level.
 *
 * @return	HTTP authentication level
 */
	public Level getLevel() {
		return _level;
	}
		
	private Level _level = Level.NONE;
	private String _usernamePwd = null;
}

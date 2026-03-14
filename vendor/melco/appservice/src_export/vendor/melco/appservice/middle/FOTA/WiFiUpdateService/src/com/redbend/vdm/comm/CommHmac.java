/*
 *******************************************************************************
 *
 * CommHmac.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

import java.util.HashMap;

/**
 * Communication: HMAC Authentication
 */
public class CommHmac {
	
/**
 * Constructor.
 *
 * Create HMAC info using default user and MAC. The default algorithm is
 * "MD5".
 */
	CommHmac() {
		this("MD5", null, null);
	}
	
/**
 * Constructor.
 *
 * Create HMAC info from a username and MAC, using MD5.
 * 
 * @param	 username		User sending the message
 * @param	 mac			Digest values
 */
	CommHmac(String username, String mac) {
		this("MD5", username, mac);
	}
	
/**
 * Constructor.
 *
 * Create HMAC info from a username, mac, and algorithm.
 *
 * @param	 algorithm		Algorithm
 * @param	 username		User sending the message
 * @param	 mac			Digest values
 */
	CommHmac(String algorithm, String username, String mac) {
		_algorithm = algorithm;
		_username = username;
		_mac = mac;
	}
	
/**
 * Get the HMAC algorithm.
 *
 * @return	The HMAC algorithm
 */
	public String get_algorithm() {
		return _algorithm;
	}

/**
 * Set the HMAC algortithm.
 *
 * @param	_algorithm		The algorithm
 */
	public void set_algorithm(String _algorithm) {
		this._algorithm = _algorithm;
	}

/**
 * Get the HMAC user name.
 *
 * @return	The HMAC user name
 */
	public String get_username() {
		return _username;
	}

/**
 * Set the HMAC user name.
 *
 * @param	_username	The user name
 */
	public void set_username(String _username) {
		this._username = _username;
	}

/**
 * Get the HMAC MAC.
 *
 * @return	The HMAC MAC
 */
	public String get_mac() {
		return _mac;
	}

/**
 * Set the HMAC MAC.
 *
 * @param	_mac		The MAC
 */
	public void set_mac(String _mac) {
		this._mac = _mac;
	}

/**
 * Create an HTTP "X-SyncML-HMAC" header from HMAC info.
 *
 * @return	 HTTP "x-syncml-hmac" header
 */
	public String toHttpHeaderField() {
		
		return new String("algorithm=" +  _algorithm + "," +
				"username=\"" + _username +  "\"," +
				"mac=" + _mac);
	}
	
/**
 * Parse an HTTP 'X-SyncML-HMAC' header into HMAC info.
 *
 * @param	 header		The header
 */
	public void fromHttpHeaderField(String header) {
		
		HashMap<String, String> hmacMap = new HashMap<String, String>();
		String [] s = header.split( "," );
		for ( String hpart : s ) {
			String[] sub = hpart.split( "=", 2 );
			hmacMap.put( sub[0].trim(), sub[1].trim() );
		}
		_algorithm = hmacMap.get("algorithm");
		_username  = hmacMap.get("username");
		_mac	   = hmacMap.get("mac");
	}
		
	private String _algorithm;
	private String _username;
	private String _mac;

}

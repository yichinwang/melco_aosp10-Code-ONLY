/*
 *******************************************************************************
 *
 * CommRawConnection.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

import javax.net.ssl.KeyManagerFactory;


/**
 * Communication: Raw connection interface.
 */
public interface CommRawConnection {

	/**
	 * Constructor.
	 *
	 * Create a Raw Connection object. 
	 * 
	 * @param	proxy					Proxy server address; format is:
	 *									http://{host}[:{port}]
	 * @param	proxyAuthLevel			Proxy server authentication level
	 * @param	proxyUsernamePassword	Proxy server username and password
	 * @param	userAgent				Value of "User-Agent" field in HTTP header
	 * @param	isSslMandatory			Whether only secure connections are allowed
	 * @param	isClientAuthenticatedEnabled if true it mean that client/server authentication is supported on client site
	 * 
	 * @throws	VdmCommException
	 */
	public 	void init(String proxy, CommHttpAuth.Level proxyAuthLevel, 
			String proxyUsernamePassword, String userAgent,
			boolean isSslMandatory, boolean isClientAuthenticatedEnabled) throws VdmCommException;
		
	/**
	 * Open a connection to a URL.
	 * 
	 * @param	url		The URL to open
	 * 
	 * @throws	VdmCommException
	 */
	public void open(String url, int[] preferIPv6orIPv4) throws VdmCommException;

	public default void open(String inUrl, int[] ioPreferIPv6orIPv4, boolean isChina, boolean isDevServer)
			throws VdmCommException {
		open(inUrl, ioPreferIPv6orIPv4);
	}

	/**
	 * Send request content to the server.
	 * 
	 * @param	msg		Buffer containing the request content
	 * 
	 * @throws	VdmCommException
	 */
	public void send(byte[] msg) throws VdmCommException;
	
	/**
	 * Read the content of server reply into a buffer. 
	 *
	 * This method can be called multiple times until all the content is read.
	 * 
	 * @param	msg	 	Pre-allocated buffer to receive the content
	 *
	 * @return	The length of the data read. Set to -1 if there is no more data.
	 *
	 * @throws	VdmCommException
	 */
	public int receive(byte[] msg, boolean isKeepAlive) throws VdmCommException;
	
	/**
	 * Close the connection.
	 */
	public void close();
	
	/**
	 * Set the connection timeout.
	 *
	 * @param	seconds		Number of seconds to wait on a connection
	 */
	public void  setConnectionTimeout(int seconds);

	/**
	 * Set the key management factory
	 * 
	 * @param keyManagerFactory factory for key managment 
	 */
	public void setKeyManagerFactory(ClientAuthKeyManagersFactory keyManagerFactory);
}

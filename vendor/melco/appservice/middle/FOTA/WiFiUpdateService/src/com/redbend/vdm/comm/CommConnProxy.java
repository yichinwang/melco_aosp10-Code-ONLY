/*
 *******************************************************************************
 *
 * CommConnProxy.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

import java.util.ArrayList;

import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.redbend.android.VdmAgnosticLog;

class CommConnProxy {
	
	private CommFactory	_factory;
	private boolean isClientAuthenticatedEnabled = true;
	private ClientAuthKeyManagersFactory keyManagerFactory;

	CommConnProxy(CommFactory factory) {
//		VdmAgnosticLog.i("mem_check", "CommConnProxy#ctor");
		initInstance();
		isClientAuthenticatedEnabled = isClientAuthenticatedEnabled();
		_factory = factory;
		_connections = new ArrayList<CommRawConnection>();
	}
	
	static {
		initIDs();
	}
	
	protected void finalize() throws Throwable {
		VdmAgnosticLog.i("mem_check", "CommConnProxy#finalize");	
		super.finalize();
	}
	
	CommRawConnection init(String proxy, int proxyAuthLevel, 
			String proxyUsernamePassword, String userAgent,
			boolean isHttpsMandatory) throws VdmCommException {
				
		CommRawConnection conn = _factory.createRawConnection();
		
		conn.init(proxy, CommHttpAuth.Level.values()[proxyAuthLevel],
			proxyUsernamePassword, userAgent, isHttpsMandatory, isClientAuthenticatedEnabled);
		conn.setConnectionTimeout(_timeout);
		conn.setKeyManagerFactory(this.keyManagerFactory);
		_connections.add(conn);
		return conn;
	}
	
	int open(String url, CommRawConnection conn, int[] preferIPv6orIPv4) throws VdmCommException {
		conn.open(url, preferIPv6orIPv4,
				FeatureSet.getInstance().isRegionChina(),
				MelcoPL.getUseDevServer());
		return ++_connId;
	}
	
	void send(byte[] msg, CommRawConnection conn) throws VdmCommException {
		conn.send(msg);
	}
	
	int receive(byte[] msg, boolean isKeepAlive, CommRawConnection conn) throws VdmCommException {
		return conn.receive(msg, isKeepAlive);
	}
	
	void close(CommRawConnection conn) {
		conn.close();		
	}
	
	void term(CommRawConnection conn){
		_connections.remove(conn);
	}
	
	public void  setConnectionTimeout(int seconds){	
		_timeout = seconds;
		
		for(int i=0; i<_connections.size(); i++){
			CommRawConnection conn = _connections.get(i);
			conn.setConnectionTimeout(seconds);
		}
	}

	public void setKeyManagerFactory(ClientAuthKeyManagersFactory impl)
	{
		this.keyManagerFactory = impl;
	}
	
	private static native void initIDs();
	private native void initInstance();
	
	/**
	 * This native method determine if client is compiled with authentication enabled feature
	 */
	private native boolean isClientAuthenticatedEnabled();
	
	private static int _connId = 0;
	private ArrayList<CommRawConnection> _connections;
	
	private int _timeout = VdmRawConnection.SOCKET_TIMEOUT;
	
}

/*
 *******************************************************************************
 *
 * VdmComm.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;

import com.redbend.vdm.comm.VdmCommException;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

/**
 * Comunication interface
 */
public class VdmComm {
	
/**
 * Constructor.
 *
 * Create and initialize the communication interface.
 * 
 * @param	commFactory		Communication factory interface
 *
 * @throws	VdmCommException
 */
	public VdmComm(CommFactory commFactory) throws VdmCommException {
//		VdmAgnosticLog.i("mem_check", "VdmComm#ctor");
		if (commFactory != null) {
			_connProxy = new CommConnProxy(commFactory);
		}
		if ( _connProxy == null) {
			throw new VdmCommException(VdmCommException.VdmCommError.INVALID_INPUT_PARAM);
		}
	}

//	protected void finalize() throws Throwable {
//		VdmAgnosticLog.i("mem_check", "VdmComm#finalize");
//		super.finalize();
//	}
	
/**
 * Destroy the communication interface.
 */
	public void destroy() {
        Log.d("vdmc", "VdmComm#destroy");
	}
	
/**
 * Set the connection timeout.
 *
 * @param	seconds		Number of seconds to wait on a connection
 */
	public void  setConnectionTimeout(int seconds){
		_connProxy.setConnectionTimeout(seconds);
	}

/**
 * Set the certificates trust-store file path.
 *
 * @param	path	The uri of the certificates trust-store file
 */
	public static void setCertificatePath(String path){
		VdmRawConnection.setCertificatePath(path);
	}
	
	public void setKeyManagerFactory(ClientAuthKeyManagersFactory impl) {
		_connProxy.setKeyManagerFactory(impl);
	}

	private CommConnProxy _connProxy;

}

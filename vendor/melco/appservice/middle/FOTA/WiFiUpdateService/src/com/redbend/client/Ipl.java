/*
 *******************************************************************************
 *
 * Ipl.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Gets the domain name and domain PIN from external storage, usually an SD
 * card.
 */

package com.redbend.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateFactory;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.util.Calendar;
import java.util.Locale;
import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.telephony.TelephonyManager;
import android.text.format.DateFormat;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoSecurityPL;
import com.redbend.app.stream_wrappers.ByteBufferInputStream;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Get the domain name and domain PIN from external storage, usually an SD card.
 */
public class Ipl
{
	protected final static String LOG_TAG = "IPL";
	protected final static String AUTO_SELF_REG_FILE_PATH = "/private/Credentials.txt";
	private static final  int MAC_ADDRESS_LENGTH = 17;
	private static final  int CERT_VALID = 0;
	private static final  int CERT_EXPIRED = 1;
	private static final  int CERT_NOT_YET_VALID = 2;
	private static final  int CERT_CANT_BE_VALIDATED = 3;


	public static int iplGetAutoSelfRegDomainInfo(Context appContext, 
			String []autoSelfRegDomainInfo) {
	    int err = -1;
	    return err;
	}

	//Checking if has external storage (typically a SD card) 
	private static boolean hasExternalStorage() {
		String state = Environment.getExternalStorageState();
		boolean ret =  Environment.MEDIA_MOUNTED.equals(state);
		return ret;
	}
	
	// used to get the model and write it to the tree on runtime 
	// it is recommended to use the Vehicle model for automotive products and not the 
	// head unit model
	public static String getDevModel(Context context) {
		return MelcoPL.getDevModel();
	}

	// used to get the manufacturer and write it to the tree on runtime
	// it is recommended to use the Vehicle model for automotive products and not the 
	// head unit model
	public static String getManufacturer(Context context) {
		return MelcoPL.getManufacturer();
	}

	/*
	used to get the device firmware ID which is later reported to the server

	The function returns array of string according to the order:
	[0] - fw id
	[1] - status
	[2] - errorMsg
	*/
	public static String[] getFwIdData(Context context) {
		return MelcoPL.getFwIdData();
	}

	// used to get the device firmware ID which is later reported to the server
	@Deprecated
	public static String getFwId(Context context) {
		return MelcoPL.getFwId();
	}

	@Deprecated
	public static String getFwVersion(Context context) {
		return MelcoPL.getFwVersion();
	}

	/*
	used to get the device firmware version which is later reported to the server

	The function returns array of string according to the order:
	[0] - fw version
	[1] - status
	[2] - errorMsg
	*/
	public static String[] getFwVersionData(Context context) {
		return MelcoPL.getFwVersionData();
	}

	@SuppressLint("NewApi")
	public static String getDeviceId(Context ctx) {
            return getVin(ctx);
	}
	public static String getVin(Context ctx) {
            return MelcoPL.getVin();
	}

	public static String getUserAgent(Context ctx) {
		return getDeviceId(ctx);
	}	
	
	public static String getDefaultValue(String Uri)
	{
		Log.d(LOG_TAG, "getDefaultValue URI: " + Uri);
		String res = null;

		switch (Uri){
		case "./Ext/RedBend/DmBootupMinDelay":
			res = "0s";
			break;
		case "./Ext/RedBend/UserInteractionTimeoutInterval":
			res = "1440";
			break;
		case "./Ext/RedBend/RecoveryPollingTimeout":
			res = "1440m";
			break;
		case "/Ext/Redbend/ExternalDownloadTimeout":
			res = "72h";
			break;		
		case "./Ext/RedBend/RecoveryPollingMaxCounter":
			res = "10";
			break;
		case "./Ext/RedBend/PostponePeriod":
			res = "60";
			break;
		case "./Ext/RedBend/PostponeMaxTimes":
			res = "3";
			break;
		case "./LAWMO/Ext/RedBend/Password/PwdFromServer":
			res = "true";
			break;
		default:
			break;
		}
		Log.d(LOG_TAG, "getDefaultValue, URI:"+ Uri + " value:" + res);
		return res;
	}
	
	private static String parseMac(String devID) {
		// If this is not mac address - use it 
		if (devID.length() < MAC_ADDRESS_LENGTH) {
			return devID;
		}
		// Remove from the mac address any ":" or "-" and pad with 0 
		String macDevId = devID.replaceAll(":|-", "");
		String ParsedDevId = macDevId + "000000000000000".substring(macDevId.length());
		return ParsedDevId;
	}

	public static final String IPL_BEARER_WIFI = "Wifi";
	public static final String IPL_BEARER_TCU = "TCU";
	public static final String IPL_BEARER_BLUETOOTH = "Bluetooth";
	public static final String IPL_BEARER_UNKNOWN = "Unknown";

	public static String getBearer(Context ctx)
	{
		return MelcoPL.getBearer();
	}
	
	
    public static String getRootCertificatePath()
    {
        return MelcoPL.getCodeSigningRootCertPath();
    }

    public static int getX509CertificateChainSize()
    {
        return MelcoSecurityPL.getX509CertificateChainSize();
    }

    public static String getX509Certificate(int index)
    {
        return MelcoSecurityPL.getX509Certificate(index);
    }

    public static String signatureSHA256withRSA(byte[] data)
    {
        return MelcoSecurityPL.signatureSHA256withRSA(data);
    }

    public static String digestSHA256(byte[] data)
    {
        return MelcoSecurityPL.digestSHA256(data);
    }

    public static int getLocateDuration() {
        return 1;
    }

    public static boolean getLocateSuccess() {
        return true;
    }

    public static String getLocation()
    {
        Log.w(LOG_TAG, "Invoke IPL getLocation - STUB!!!");
        Calendar c = Calendar.getInstance();
        String location = "locate:latitude:0.000;locate:longitude:0.000;locate:time:"
            + DateFormat.format("yyyy-MM-dd kk:mm:ss", c).toString() + ";";
        return location;
    }

    public static void reStartApplication()
    {
        android.os.Process.killProcess(android.os.Process.myPid());
    }

	public static int verifyCertificateExpireDate(ByteBuffer rawCertData)
	{
		int result = CERT_VALID;
		Log.d(LOG_TAG, "verifyCertificateExpireDate");
		InputStream is = new ByteBufferInputStream(rawCertData);
		try {
			CertificateFactory cf = CertificateFactory.getInstance("X.509");
			X509Certificate cert = (X509Certificate) cf.generateCertificate(is);
			cert.checkValidity();
		} catch (CertificateExpiredException e) {
			Log.d(LOG_TAG, "Certificate expired");
			result = CERT_EXPIRED;
		} catch (CertificateNotYetValidException e) {
			Log.d(LOG_TAG, "Certificate not yet valid");
			result = CERT_NOT_YET_VALID;
		} catch (CertificateException e) {
			Log.d(LOG_TAG, "Can't validate certificate", e);
			result = CERT_CANT_BE_VALIDATED;
		} finally {
			try {
				is.close();
			} catch (IOException e) {
				Log.d(LOG_TAG, "Unexpected exception on closing input stream", e);
			}
		}
		Log.d(LOG_TAG, MelcoPL.format("verifyCertificateExpireDate, result: %d", result));
		return result;
	}

	public static ComponentName getExternalComponentName(String action){
		// Implement to return ComponentName according to the action.
		// Since Android O, non-protected broadcast was showing as error on logcat.
		// You need to set ComponentName if you send the broadcast to external component in order to prevent to the error of non-protected broadcast
		if(action != null){
			Log.d(LOG_TAG, "getExternalComponentName: action=" + action);
			// Just as sample
 			ComponentName cn = new ComponentName("com.mitsubishielectric.ahu.appservice.ota.rb", "com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter");
            // TODO remove that line
            // Intent must be sent to the explicit component
            cn = null;
            Log.d(LOG_TAG, "Component choosen: " + "Broadcasting to all");
			return cn;
		}else{
			Log.e(LOG_TAG, "getExternalComponentName: No action provided");
			return null;
		}
	}

	public static String getUnlockPassword() {
        //When server request lock phone since Android O,
        //if both phone and server have not password, the password need to be
        //retrieved from porting layer for locking phone.
        //Customer need to implement password getter method.
		String pw = "123456";
		Log.d(LOG_TAG, "getUnlockPassword return: " + pw);
		return pw;
	}

	public static boolean handleUnlock() {
        //Since Android O, "resetPassword" can't be called with a null parameter for unlock case,
        //Customer will decide how to handle this case.
        //For example, add implementation to reset password to null.
		Log.d(LOG_TAG, "handleUnlock");
		return true;
	}

}

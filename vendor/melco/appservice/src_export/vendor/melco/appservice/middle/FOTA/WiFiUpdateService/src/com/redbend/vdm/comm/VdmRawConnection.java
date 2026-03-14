/*
 *******************************************************************************
 *
 * VdmRawConnection.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.vdm.comm;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.HostnameVerifier;
import org.apache.http.conn.ssl.StrictHostnameVerifier;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;

import java.util.regex.Pattern;
import java.security.KeyStore;
import java.io.FileInputStream;
import java.io.File;
import java.io.InputStream;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.KeyManagementException;
import java.security.cert.CertificateException;
import java.util.Vector;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.redbend.android.VdmAgnosticLog;
import com.redbend.client.KeyManagerFactoryImpl;
import com.redbend.vdm.comm.VdmCommException.*;
import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import android.os.Build;
import javax.net.ssl.SSLParameters;
import java.util.List;
import java.util.ArrayList;
import javax.net.ssl.SNIHostName;

public class VdmRawConnection implements CommRawConnection {

	private static final Pattern IPV4_PATTERN = 
			Pattern.compile(
					"^(25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)(\\.(25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)){3}$");


	private static final Pattern IPV6_STD_PATTERN = 
        Pattern.compile(
                "^(?:[0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$");

	private static final Pattern IPV6_HEX_COMPRESSED_PATTERN = 
			Pattern.compile(
					"^((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)::((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)$");

	public static boolean isIPv4Address(final String input) {
		return IPV4_PATTERN.matcher(input).matches();
	}

	public static boolean isIPv6StdAddress(final String input) {
		return IPV6_STD_PATTERN.matcher(input).matches();
	}

	public static boolean isIPv6HexCompressedAddress(final String input) {
		return IPV6_HEX_COMPRESSED_PATTERN.matcher(input).matches();
	}

	public static boolean isIPv6Address(final String input) {
		return isIPv6StdAddress(input) || isIPv6HexCompressedAddress(input); 
	}

	private final List<String> ROW_PROD_URLS_WHITELIST = new ArrayList<>();
	private final List<String> CHINA_PROD_URLS_WHITELIST = new ArrayList<>();

	public VdmRawConnection() {
		try {
			ROW_PROD_URLS_WHITELIST.add(new URL(MelcoPL.DM_SESSION_ROW_DEV_SERVER).getHost());
			ROW_PROD_URLS_WHITELIST.add(new URL(MelcoPL.DM_SESSION_ROW_RELEASE_SERVER).getHost());
			ROW_PROD_URLS_WHITELIST.add(new URL(MelcoPL.DP_SESSION_ROW_PROD_SERVER).getHost());

			CHINA_PROD_URLS_WHITELIST.add(new URL(MelcoPL.DM_SESSION_CHINA_DEV_SERVER).getHost());
			CHINA_PROD_URLS_WHITELIST.add(new URL(MelcoPL.DM_SESSION_CHINA_RELEASE_SERVER).getHost());
			CHINA_PROD_URLS_WHITELIST.add(new URL(MelcoPL.DP_SESSION_CHINA_PROD_SERVER).getHost());
		} catch (MalformedURLException e) {
			VdmAgnosticLog.e("vDM", "Open url in MelcoPL is malformed:" + e.toString());
		}
	}

	@Override
	public void init(String proxy, CommHttpAuth.Level proxyAuthLevel, 
			String proxyUsernamePassword, String userAgent, boolean isSslMandatory, boolean isClientAuthenticatedEnabled) throws VdmCommException {
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#init: proxyUsernamePassword " + proxyUsernamePassword + "; userAgent " + userAgent);
		if (proxy != null) {
			_proxy = new String(proxy);
		}
		
		if(userAgent != null) {
			_userAgent = new String(userAgent);
		}
		else {
			_userAgent = new String("");
		}
		
		if(proxyAuthLevel != null) {
			_proxyAuthLevel = proxyAuthLevel;
		}
		
		if(proxyUsernamePassword != null) {
			_proxyUsernamePassword = new String(proxyUsernamePassword);
		}
		else{
			_proxyUsernamePassword = new String("");
		}

		//Set whether HTTPS is mandatory for all connections
		_isSslMandatory = isSslMandatory;
		
		//Set default timeout in seconds
		setConnectionTimeout(SOCKET_TIMEOUT);
		setKeyManagerFactory(new KeyManagerFactoryImpl(null));
		this.isClientAuthEnabled = isClientAuthenticatedEnabled;
		VdmAgnosticLog.d("vDM", "-VdmRawConnection#init");
	}

	private boolean isUrlWhitelisted(String url, boolean isChina) {
		VdmAgnosticLog.i("vDM", "Checking url" + url);
		String hostToCheck = "";
		try {
			hostToCheck = new URL(url).getHost();
		} catch (MalformedURLException e) {
			VdmAgnosticLog.e("vDM", "Open url is malformed: " + url);
		}
		if (isChina) {
			return CHINA_PROD_URLS_WHITELIST.contains(hostToCheck);
		} else {
			return ROW_PROD_URLS_WHITELIST.contains(hostToCheck);
		}
	}


	@Override
	public void open(String inUrl, int[] ioPreferIPv6orIPv4, boolean isChina, boolean isDevServer)
			throws VdmCommException {
		if (!isDevServer) {
			if (isUrlWhitelisted(inUrl, isChina)) {
				open(inUrl, ioPreferIPv6orIPv4);
			}
			else {
				VdmAgnosticLog.e("vDM", "Open url is not whitelisted: " + inUrl);
				throw new VdmCommException(VdmCommError.BAD_URL);
			}
		} else {
			open(inUrl, ioPreferIPv6orIPv4);
		}
	}

	@Override
	public void open(String inUrl, int[] ioPreferIPv6orIPv4) throws VdmCommException {
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#open Url " + inUrl);
		URL urlProxy = null;
		URL urlhost = null;
		String proxyPortStr = new String("");
		
		if (ioPreferIPv6orIPv4 != null)
		{			
		    Log.i("VdmRawConnection", "ioPreferIPv6orIPv4[0]="+ioPreferIPv6orIPv4[0]);
		}
		
		//if URL doesn't contain "://" then this is may be a proprietary protocol.
		
		if (inUrl.contains("://")) {
			
			//assume this is a valid URL
			try {
				urlhost = new URL(inUrl);
				int port = urlhost.getPort();
							
				if(_proxy != null) {
					urlProxy = new URL( _proxy );
					int proxyPort = urlProxy.getPort();
					if(proxyPort == -1) {
						throw new VdmCommException(VdmCommError.BAD_URL);
					}
					proxyPortStr += proxyPort;
				}
				
				String protocol = urlhost.getProtocol();
				if (protocol.equalsIgnoreCase("http")) {
					openHttp(urlhost, urlProxy, port, ioPreferIPv6orIPv4);
				}
				else if (protocol.equalsIgnoreCase("https")) {
					openHttps(urlhost, urlProxy, port, proxyPortStr, ioPreferIPv6orIPv4);
				}
				else {
					Log.d("VdmRawConnection", "Unhandled protocol: " + protocol);
				}
			} catch (MalformedURLException e) {
				VdmAgnosticLog.e("vDM", "VdmRawConnection#open: MalformedURLException: " + e.getMessage());
				throw new VdmCommException(VdmCommError.BAD_URL);
			} catch (IOException e) {
				VdmAgnosticLog.e("vDM", "VdmRawConnection#open1: IOException: " + e.getMessage());
				throw new VdmCommException(VdmCommError.COMMS_SOCKET_ERROR);
			}
		}
		else {	//allow subclass to handle proprietary
			openProprietaryConnection(inUrl);
		}
			
		try {
			_conn.setSoLinger(false, 0);
			_conn.setSoTimeout(_timeout);
			VdmAgnosticLog.d("vDM", "VdmRawConnection#open set timeout " + _timeout);
			_out = new DataOutputStream(_conn.getOutputStream());
			_in =  new DataInputStream(_conn.getInputStream());
			
		} catch ( SocketException e ) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: SocketException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_ERROR);
		} catch ( SocketTimeoutException e ) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: SocketTimeoutException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_TIMEOUT);
		} catch ( IllegalArgumentException e ) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: IllegalArgumentException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.BAD_URL);
		} catch (UnknownHostException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: UnknownHostException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.BAD_URL);
		} catch (IOException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open2: IOException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_ERROR);
		}
		VdmAgnosticLog.d("vDM", "-VdmRawConnection#open");
	}

	static private final int PREFER_IPV6 = 2;
	static private final int PREFER_IPV4 = 1;
	static private final int PREFER_ANY = 0;
	
	/*
	 * open connected socket with fallback IP (also IPv6!!)
	 * conn - unconnected socket
	 * host - host address
	 * port - port
	 * ioPreferIPv6orIPv4 - in: which protocl is preffered to connect: PREFER_IPV6/PREFER_IPV4/PREFER_ANY
	 * 							if could not connect to the preffered protocol will connect to any of them
	 * 						out:  which prtocol actually tried to connect
	 */
	public static void connectSocket(Socket conn, String host, int port, int timeout, int[] ioPreferIPv6orIPv4)
			throws IOException {
		
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#connectSocket");
		
		int preferIPv6orIPv4 = PREFER_ANY;
		if (ioPreferIPv6orIPv4 != null)
		{
			preferIPv6orIPv4 = ioPreferIPv6orIPv4[0];
			ioPreferIPv6orIPv4[0] = PREFER_ANY;
		}

		InetAddress [] inetAddressArray = InetAddress.getAllByName(host);
		InetAddress address = null;
		if(inetAddressArray != null)
		{
			Log.i("VdmRawConnection", "inetAddressArray.length="+inetAddressArray.length);
			for(int i=0; i < inetAddressArray.length; i++)
			{
				String hostAddress = inetAddressArray[i].getHostAddress();
				Log.i("VdmRawConnection", "hostAddress="+hostAddress);
				if (isIPv6Address(hostAddress) == true && preferIPv6orIPv4 == PREFER_IPV6 ||//prefer to use IPv6
					isIPv4Address(hostAddress) == true && preferIPv6orIPv4 == PREFER_IPV4) //prefer to use IPv4
				{
					address = inetAddressArray[i];
					Log.i("VdmRawConnection", "found address="+address.getHostAddress());
					break;
				}
			}
			if (address == null) {
				address = inetAddressArray[0];
			}
			//Set return value to notify the on which protocol trying to connect 
			if (ioPreferIPv6orIPv4 != null) {
				ioPreferIPv6orIPv4[0] = isIPv6Address(address.getHostAddress()) ?
						PREFER_IPV6 : PREFER_IPV4;
			}
			Log.i("VdmRawConnection", "connecting to address="+address.getHostAddress() +" with timeout: "+ timeout);
			conn.connect(new InetSocketAddress(address, port), timeout);
		} 
		else 
		{
			IOException exp = new IOException("Did not find any ip address for host: " + host);
			throw exp;
		}
	}
	
	/*
	 * open non-secure HTTP connection 
	 */
	private void openHttp(URL urlhost, URL urlProxy, int port, int[] ioPreferIPv6orIPv4) 
			throws VdmCommException, IOException {
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#openHttp");
		
		String connectHost = new String("");
		int connectPort = -1;
		if(_proxy == null) {
			if(port == -1) {
				port = DEAFULT_HTTP_PORT;
			}
			connectHost = urlhost.getHost();
			connectPort = port;			
		}
		else if (urlProxy != null) {
			connectHost = urlProxy.getHost();
			connectPort = urlProxy.getPort();
		}

		if (_isSslMandatory == true) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: Error: configuration requires that HTTPS will be mandatory");
			throw new VdmCommException(VdmCommError.COMMS_BAD_PROTOCOL);
		}
		
		_conn = new Socket();
		connectSocket(_conn, connectHost, connectPort, _timeout, ioPreferIPv6orIPv4);
	}
	
	public SSLSocket createTunnelSocket(SSLSocketFactory inSf, 
			String hostAdd, int hostPort,
			String proxyAdd, int proxyPort,
			int[] preferIPv6orIPv4) 
					throws IOException, UnknownHostException 
	{
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#createTunnelSocket: hostAdd:"+hostAdd+
				" hostPort:"+ hostPort+" proxyAdd:"+proxyAdd+ " proxyPort:"+proxyPort);

		Socket socket = new Socket();
		//Call connectSocket to Support IPv6 and connection timeout
		connectSocket(socket, proxyAdd, proxyPort, _timeout,  preferIPv6orIPv4);
		socket.setSoLinger(false, 0);
		socket.setSoTimeout(_timeout);

		tunnelHandshake(socket,hostAdd,hostPort);

		SSLSocketFactory sf = (inSf != null) ? 
				inSf : (SSLSocketFactory)SSLSocketFactory.getDefault();

		SSLSocket sslSocket = (SSLSocket)sf.createSocket(socket, hostAdd, hostPort, true);
		VdmAgnosticLog.d("vDM", "VdmRawConnection#createTunnelSocket socket created");

		sslSocket.addHandshakeCompletedListener(
				new HandshakeCompletedListener() {
					public void handshakeCompleted(HandshakeCompletedEvent event) {
						VdmAgnosticLog.v("vDM", "Handshake finished with PeerHost " + event.getSession().getPeerHost());
					}
				}
				);

		return sslSocket;
	}

	private void tunnelHandshake(Socket tunnel, String host, int port) throws IOException
	{
		OutputStream os = tunnel.getOutputStream();
		String msg = "CONNECT " + host + ":" + port + " HTTP/1.1\r\n"
				+ "User-Agent: "
				+ _userAgent + "\r\n"
				+ "Host: " + host + ":" + port
				+ "\r\n";

		if(_proxyAuthLevel == CommHttpAuth.Level.BASIC)
		{
			msg += "Proxy-Authorization: Basic "
					+ _proxyUsernamePassword + "\r\n";
		}

		msg += "\r\n";

		byte buffer[];
		try {
			buffer = msg.getBytes("ASCII7");
		} catch (UnsupportedEncodingException ignored) {
			buffer = msg.getBytes();
		}
		os.write(buffer);
		os.flush();

		byte	replyBuffer[] = new byte[200];
		int	replyBufferLen = 0;
		int	newLineCounter = 0;
		boolean	headerEnd = false;	

		InputStream is = tunnel.getInputStream();
		int byteRead;

		while (newLineCounter < 2) 
		{
			byteRead = is.read();
			if (byteRead < 0) {
				throw new IOException("proxy Unexpected EOF");
			}

			if (byteRead == '\n') {
				headerEnd = true;
				newLineCounter++;
				continue;
			}

			if (byteRead != '\r') {
				newLineCounter = 0;
				if (!headerEnd && replyBufferLen < replyBuffer.length) {
					replyBuffer[replyBufferLen++] = (byte) byteRead;
				}
				continue; 
			}
		}

		String replyStr;
		try 
		{
			replyStr = new String(replyBuffer, 0, replyBufferLen, "ASCII7");
		} 
		catch (UnsupportedEncodingException ignored) 
		{
			replyStr = new String(replyBuffer, 0, replyBufferLen);
		}

		if(replyStr.toLowerCase().indexOf("200 ") == -1)
		{
			throw new IOException("Unable to tunnel through the defined proxy. " +
					"Proxy returns \"" + replyStr + "\"");
		}
	}

	private TrustManager[] loadCaCertificates() throws VdmCommException, IOException {
		TrustManager[] trustManagers;
		try {
			//create keystore instance initiated to the truststore file path
			KeyStore ks = KeyStore.getInstance("BKS");//BKS = bouncy castle type keystore
			InputStream is = new FileInputStream(_certPath);
			//using null instead of varification password
			ks.load(is, null);
			//create a socket factory instance
			TrustManagerFactory tmf =  
				TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()); 
			tmf.init(ks);
			trustManagers = tmf.getTrustManagers();
			VdmAgnosticLog.d("vDM", "VdmRawConnection#openHttps::after tmf.init(ks, null);");
		} catch (KeyStoreException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: KeyStoreException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_FATAL);
		} catch (NoSuchAlgorithmException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: NoSuchAlgorithmException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_FATAL);
		} catch (CertificateException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#open: CertificateException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.INVALID_INPUT_PARAM);
		} 
		
		return trustManagers;
	}

	private KeyManager[] prepareClientAuthKeyManagers() throws VdmCommException {
		// It is safe to pass null to the KeyManagerFactoryImpl ctor
		// if default RedBend implementation is not used
		KeyManagerFactory kmf = this.keyManagerFactoryImpl.getKeyManagersFactory();
		if(kmf == null)
		{
			VdmAgnosticLog.e("vDM", "VdmRawConnection#openHttps: Client authentication enabled but no authentication key managers retrieved.");
			throw new VdmCommException(VdmCommError.COMMS_FATAL);
		}

		return kmf.getKeyManagers();
	}

	/*
	 * open secure HTTPS connection 
	 */
	private void openHttps(URL urlhost, URL urlProxy, int port, String proxyPortStr, int[] preferIPv6orIPv4) 
			throws VdmCommException, IOException {
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#openHttps");
		if(port == -1) {
			port = DEAFULT_HTTPS_PORT;
		}
		
		SSLSocketFactory sf = null;
		TrustManager[] trustManagers = null;
		String fileDir = MelcoPL.getFilesDir(null).toString();
		_certPath = fileDir + File.separator + MelcoPL.getECUIdentityKeystorePath();
		if(_certPath != null)
		{
			trustManagers = loadCaCertificates();
		}
		
		KeyManager[] keyManagers = null;
		if (isClientAuthEnabled)
		{
			keyManagers = prepareClientAuthKeyManagers();
		
		}
		
		if(_certPath != null || isClientAuthEnabled ) {
			try {
				SSLContext ctx = SSLContext.getInstance("TLSv1.2"); 
				ctx.init(keyManagers, trustManagers, null);
				sf = ctx.getSocketFactory();
				VdmAgnosticLog.d("vDM", "VdmRawConnection#openHttps::after getSocketFactory");
			} catch (NoSuchAlgorithmException e) {
				VdmAgnosticLog.e("vDM", "VdmRawConnection#openHttps: NoSuchAlgorithmException: " + e.getMessage());
				throw new VdmCommException(VdmCommError.COMMS_FATAL);
			} catch (KeyManagementException e) {
				VdmAgnosticLog.e("vDM", "VdmRawConnection#openHttps: KeyManagementException: " + e.getMessage());
				throw new VdmCommException(VdmCommError.COMMS_FATAL);
			} 
		}
		
		if(_proxy == null) {
			VdmAgnosticLog.d("vDM", "VdmRawConnection#openHttps::_proxy == null");
			if (sf == null)
			{
				HttpsURLConnection httpsConn = (HttpsURLConnection) urlhost.openConnection();
				sf = httpsConn.getSSLSocketFactory();
			}
			_conn = sf.createSocket();
			connectSocket(_conn, urlhost.getHost(), port, _timeout, preferIPv6orIPv4);
		} 
		else {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#openHttps::proxy = "+urlProxy.getHost()+":"+proxyPortStr);
			_conn = createTunnelSocket(sf, urlhost.getHost(), port,
					urlProxy.getHost(), Integer.parseInt(proxyPortStr), 
					preferIPv6orIPv4);
		}
		
		setSNI((SSLSocket)_conn,urlhost.getHost());
		
		//Supporting only TLS, and disabling SSL
		Vector <String> supportedProtNoSslVector = new Vector<String>();
		for(String protocol : ((SSLSocket)_conn).getSupportedProtocols()){
			if(!protocol.toLowerCase().contains("ssl")) {//ssl is not supported
			
				supportedProtNoSslVector.add(protocol);
			}
		}
		
		String enabledProtocolsArr[] = 
				supportedProtNoSslVector.toArray(new String[supportedProtNoSslVector.size()]);
		
		if(supportedProtNoSslVector.size() > 0) {
			((SSLSocket)_conn).setEnabledProtocols(enabledProtocolsArr);
		}
		
		// Verify that the certicate hostname matches the requested one
		HostnameVerifier hv = new StrictHostnameVerifier();
		SSLSession s = ((SSLSocket)_conn).getSession();
		if (!hv.verify(urlhost.getHost(), s)) {
		    _conn.close();
			throw new SSLHandshakeException("Hostname mismatch: " + s.getPeerPrincipal());
		}
		VdmAgnosticLog.d("vDM", "-VdmRawConnection#openHttps");
	}

	/*
	 * Override this method with implementation of additional protocol,
	 * other than HTTP or HTTPS.
	 */
	protected void openProprietaryConnection(String inUrl) 
			throws VdmCommException {
		
		/*
		 * This implementation does not support any additional protocol and
		 * simply throws an exception
		 */
		throw new VdmCommException(VdmCommError.COMMS_BAD_PROTOCOL);
	}

	@Override
	public void send(byte[] msg) throws VdmCommException {
		VdmAgnosticLog.d("vDM", "+VdmRawConnection#send");
		try {
			_out.write(msg);
		} 
		catch (SocketTimeoutException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#send: SocketTimeoutException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_TIMEOUT);
		}
		catch (IOException e) {
			VdmAgnosticLog.e("vDM", "VdmRawConnection#send: IOException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_ERROR);
		}
		VdmAgnosticLog.d("vDM", "-VdmRawConnection#send");
	}


	@Override
	public int receive(byte[] msg, boolean isKeepAlive) throws VdmCommException {		
		int dataLen = 0;
		int bytesToRead = msg.length; 
		VdmAgnosticLog.w("vDM", "+VdmRawConnection#receive msg.length: " + bytesToRead + ", isKeepAlive: " + isKeepAlive);
		try {
			//read data from server
			//	Code for supporting servers that send very small packets:
			while (msg.length-dataLen > 0) {
				int len = _in.read(msg, dataLen, msg.length-dataLen);

				if (len <= 0) {
					if (len == -1 && dataLen == 0) {//reading first time
						dataLen = -1;
					}
					break;
				}
				dataLen += len;
				
				// In keep-alive case we continue waiting for response until the connection is closed.
				// the connection will not be closed so we will be stuck waiting,
				// therefore we want to read only once.
				if(isKeepAlive)
				{
					break;
				}
			}

			// There might be a small problem in throwing an exception when did not get 
			// anything from the socket- if we need to get empty packets this will be a problem
			// in analytics there was such scenario, but in SWMC we saw that sometime after
			// we shut down services in the server we also get empty packets - and this
			// is an network exception, so untill analytics will come back from the dead
			// we will keep throwing an exception.
			if(dataLen == -1){
				VdmAgnosticLog.e("vDM", "VdmRawConnection#receive: nothing received");
				throw new VdmCommException(VdmCommException.VdmCommError.COMMS_SOCKET_ERROR);
			}
		}
		catch (SocketTimeoutException e) {			
			VdmAgnosticLog.e("vDM", "-VdmRawConnection#receive: SocketTimeoutException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_TIMEOUT);
		}
		catch (IOException e) {
			VdmAgnosticLog.e("vDM", "-VdmRawConnection#receive: IOException: " + e.getMessage());
			throw new VdmCommException(VdmCommError.COMMS_SOCKET_ERROR);
		}
		VdmAgnosticLog.d("vDM", "-VdmRawConnection#receive, dataLen = " + dataLen);
		return dataLen;
	}

	@Override
	public void close() {
		VdmAgnosticLog.w("vDM", "+VdmRawConnection#close");
		try{
			if(_in != null) {
				_in.close();	
			}
			if(_out != null) {
				_out.close();
			}
			if(_conn != null) {
				_conn.close();
			}
		}
		catch(IOException e) {
			VdmAgnosticLog.e("vDM", "RawConnection#close: Caught IOException: " + e.getMessage());
			e.printStackTrace();
		}
		VdmAgnosticLog.w("vDM", "-VdmRawConnection#close");
	}
	
	public void  setConnectionTimeout(int seconds) {
		if(seconds > 0) {
			_timeout = seconds * 1000;
		}
		
		VdmAgnosticLog.w("vDM", "-VdmRawConnection#setConnectionTimeout timeout " + _timeout);
	}

 	public static void setCertificatePath(String path) {
		// Cert keystore path must not be set from outside!
		// Such operation could lead to NPE from WifiUpdateService side
		// if it still not binded to EngModeService
	}
 	 	
	public void setKeyManagerFactory(ClientAuthKeyManagersFactory keyManagerFactory) {
		Log.d("vDM", "setKeyManagerFactory: keyManagerFactory = " + keyManagerFactory);
		// It's not possible to change this.keyManagerFactoryImpl if it is already set
		if (this.keyManagerFactoryImpl == null) {
			if (keyManagerFactory != null) {
				this.keyManagerFactoryImpl = keyManagerFactory;
			} else {
				this.keyManagerFactoryImpl = new KeyManagerFactoryImpl(null);
			}
		}
		Log.d("vDM", "this.keyManagerFactoryImpl = " + this.keyManagerFactoryImpl);
	}
 	
 	private static void setSNI(SSLSocket s, String hostName) {
 		final int sdkVersion = Build.VERSION.SDK_INT;
 		if (sdkVersion < android.os.Build.VERSION_CODES.N) {
 			setSNIreflection(s, hostName);
 		} else {
 			setSNISslParameters(s, hostName);
 		}
 	}
 	
	private static void setSNIreflection(SSLSocket s, String hostName) {
		// Try setting SNI to the socket
		// This is done internaly by HttpsURLConnection
		// The concrete SSLSocket is openSslSocketClass but its hidden so we
		// need to use reflection to access it
		Class<?> openSslSocketClass;
		Method setUseSessionTickets;
		Method setHostname;
		try {
			try {
				openSslSocketClass = Class.forName("com.android.org.conscrypt.OpenSSLSocketImpl");
			} catch (ClassNotFoundException ignored) {
				// Older platform before being unbundled.
				openSslSocketClass = Class.forName("org.apache.harmony.xnet.provider.jsse.OpenSSLSocketImpl");
			}

			setUseSessionTickets = openSslSocketClass.getMethod("setUseSessionTickets", boolean.class);
			setHostname = openSslSocketClass.getMethod("setHostname", String.class);

			if (openSslSocketClass.isInstance(s)) {
				try {
					setUseSessionTickets.invoke(s, true);
					setHostname.invoke(s, hostName);
					VdmAgnosticLog.d("vDM", "VdmRawConnection#openHttps set SNI with setHostname");
				} catch (InvocationTargetException e) {
					throw new RuntimeException(e);
				} catch (IllegalAccessException e) {
					throw new AssertionError(e);
				}
			}

		} catch (ClassNotFoundException ignored) {
			// This isn't an Android runtime.
		} catch (NoSuchMethodException ignored) {
			// This isn't Android 2.3 or better.
		}
	}
	
	private static void setSNISslParameters(SSLSocket s, String hostName) {
		SSLParameters sslParameters = new SSLParameters();
		List sniHostNames = new ArrayList(1);
		sniHostNames.add(new SNIHostName(hostName));
		sslParameters.setServerNames(sniHostNames);
		s.setSSLParameters(sslParameters);
		VdmAgnosticLog.d("vDM", "VdmRawConnection#openHttps set SNI with SslParameters");
	}

    protected boolean _isSslMandatory = false;
	protected Socket _conn = null;
	protected int _timeout; 

    private String _proxy = null;
	private String _userAgent = null;
	private CommHttpAuth.Level _proxyAuthLevel = CommHttpAuth.Level.NONE;
	private String _proxyUsernamePassword = null;
	private DataInputStream _in = null;
	private DataOutputStream _out = null;
	
	private static final int DEAFULT_HTTP_PORT = 80;
	private static final int DEAFULT_HTTPS_PORT = 443;
	protected static final int SOCKET_TIMEOUT = 30;
	static private String _certPath = null;
	private ClientAuthKeyManagersFactory keyManagerFactoryImpl;
	private boolean isClientAuthEnabled = true;
}

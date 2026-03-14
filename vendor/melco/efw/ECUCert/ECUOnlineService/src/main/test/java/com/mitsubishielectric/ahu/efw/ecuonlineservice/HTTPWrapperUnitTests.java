/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.res.AssetManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLPeerUnverifiedException;
import org.json.JSONArray;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({HTTPWrapper.class, CertificateFactory.class, AssetManager.class})
@PowerMockIgnore({"javax.security.auth.x500.X500Principal"})
public class HTTPWrapperUnitTests {
    @Mock IServerUrlManager mIServerUrlManager;
    @Mock URL mURL;
    @Mock HttpsURLConnection mURLConnection;
    @Mock OutputStream mOutputStream;
    @Mock BufferedOutputStream mBufferedOutputStream;
    @Mock BufferedWriter mBufferedWriter;
    @Mock OutputStreamWriter mOutputStreamWriter;
    @Mock Context mContext;
    @Mock X509Certificate mRootCertificate;
    @Mock X509Certificate mL1Certificate;
    @Mock X509Certificate mL2Certificate;
    @Mock AssetManager mAssetManager;
    @Mock InputStream mInputStream;
    @Mock CertificateFactory mCertificateFactory;
    @Mock X509Certificate mL1ServerCertificate;
    @Mock InputStreamReader mInputStreamReader;
    @Mock BufferedReader mBufferedReader;
    @Mock StringBuilder mStringBuilder;
    @Mock JSONArray mJSONArray;
    @Mock ArrayList mArrayList;
    @Mock CertificateChain mCertificateChain;
    @Mock BigInteger mBigIntegerRoot;
    @Mock BigInteger mBigIntegerL1;
    @Mock BigInteger mBigIntegerL2;
    @Mock BigInteger mBigIntegerLocal;

    private HTTPWrapper mHTTPWrapper;

    @Before
    public void init() {
        mockStatic(CertificateFactory.class);
        mockStatic(AssetManager.class);
        mHTTPWrapper = new HTTPWrapper(mIServerUrlManager, mContext);
    }

    @Test
    public void getRequestGetDisconnectException() throws IOException {
        String serialNumber = "123";
        httpsConnectionOK(serialNumber);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestUrlNull() throws IOException {
        String serialNumber = "123";
        when(mIServerUrlManager.formGetRequestUrl(serialNumber)).thenReturn(null);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void postRequestUrlNull() throws IOException {
        String serialNumber = "123";
        String vin = "123";
        DetailErrorCode errorId = DetailErrorCode.INTERNAL_ERROR;
        when(mIServerUrlManager.formGetRequestUrl(serialNumber)).thenReturn(null);
        assertEquals(false, mHTTPWrapper.postRequest(serialNumber, errorId, vin));
    }

    @Test
    public void getRequestGetDisconnectHTTPResponse() throws IOException {
        String serialNumber = "123";
        when(mIServerUrlManager.formGetRequestUrl(serialNumber)).thenReturn(mURL);
        when((mURL.openConnection())).thenReturn(mURLConnection);
        int retCode = HttpsURLConnection.HTTP_NO_CONTENT;
        when(mURLConnection.getResponseCode()).thenReturn(retCode);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void postRequest() throws Exception {
        String serialNumber = "123";
        DetailErrorCode errorId = DetailErrorCode.INTERNAL_ERROR;
        String vin = "123";
        when(mIServerUrlManager.formPostRequestUrl(
                        serialNumber, DetailErrorCode.getErrorDescription(errorId).first))
                .thenReturn(mURL);
        when((mURL.openConnection())).thenReturn(mURLConnection);
        HttpsURLConnection mHttpsURLConnection = (HttpsURLConnection) mURL.openConnection();
        when(mHttpsURLConnection.getOutputStream()).thenReturn(mOutputStream);
        whenNew(BufferedOutputStream.class)
                .withArguments(mOutputStream)
                .thenReturn(mBufferedOutputStream);
        whenNew(OutputStreamWriter.class)
                .withArguments(mBufferedOutputStream, StandardCharsets.UTF_8)
                .thenReturn(mOutputStreamWriter);
        whenNew(BufferedWriter.class)
                .withArguments(mOutputStreamWriter)
                .thenReturn(mBufferedWriter);
        mHTTPWrapper.postRequest(serialNumber, errorId, vin);
    }

    @Test
    public void postRequestPostDisconnectException() throws IOException {
        String serialNumber = "123";
        DetailErrorCode errorId = DetailErrorCode.INTERNAL_ERROR;
        String vin = "123";
        when(mIServerUrlManager.formPostRequestUrl(
                        serialNumber, DetailErrorCode.getErrorDescription(errorId).first))
                .thenThrow(MalformedURLException.class);
        mHTTPWrapper.postRequest(serialNumber, errorId, vin);
    }

    @Test
    public void postRequestPostPostDisconnectException() throws IOException {
        String serialNumber = "123";
        DetailErrorCode errorId = DetailErrorCode.INTERNAL_ERROR;
        String vin = "123";
        when(mIServerUrlManager.formPostRequestUrl(
                        serialNumber, DetailErrorCode.getErrorDescription(errorId).first))
                .thenReturn(mURL);
        when((mURL.openConnection())).thenReturn(mURLConnection);
        HttpsURLConnection mHttpsURLConnection = (HttpsURLConnection) mURL.openConnection();
        doThrow(new ProtocolException()).when(mHttpsURLConnection).setRequestMethod("POST");
        mHTTPWrapper.postRequest(serialNumber, errorId, vin);
    }

    @Test
    public void postRequestPostPostDisconnectOutputStreamException() throws IOException {
        String serialNumber = "123";
        DetailErrorCode errorId = DetailErrorCode.INTERNAL_ERROR;
        String vin = "123";
        when(mIServerUrlManager.formPostRequestUrl(
                        serialNumber, DetailErrorCode.getErrorDescription(errorId).first))
                .thenReturn(mURL);
        when((mURL.openConnection())).thenReturn(mURLConnection);
        HttpsURLConnection mHttpsURLConnection = (HttpsURLConnection) mURL.openConnection();
        doThrow(new IOException()).when(mHttpsURLConnection).getOutputStream();
        mHTTPWrapper.postRequest(serialNumber, errorId, vin);
    }

    @Test
    public void getRequest() throws Exception {
        String serialNumber = "123";
        Certificate[] mCertificates = {mRootCertificate, mL1Certificate, mL2Certificate};
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        whenNew(InputStreamReader.class).withAnyArguments().thenReturn(mInputStreamReader);
        whenNew(BufferedReader.class).withAnyArguments().thenReturn(mBufferedReader);
        when(mBufferedReader.readLine()).thenReturn("test").thenReturn(null);
        whenNew(JSONArray.class).withAnyArguments().thenReturn(mJSONArray);
        whenNew(ArrayList.class).withAnyArguments().thenReturn(mArrayList);
        when(mJSONArray.length()).thenReturn(1);
        when(mJSONArray.getString(anyInt())).thenReturn("test");
        whenNew(CertificateChain.class).withAnyArguments().thenReturn(mCertificateChain);
        verifyServerCertificate(mCertificates);
        assertEquals(mCertificateChain, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestInputStreamException() throws Exception {
        Certificate[] mCertificates = {mRootCertificate, mL1Certificate, mL2Certificate};
        String serialNumber = "123";
        httpsConnectionOK(serialNumber);
        when(mURLConnection.getInputStream()).thenThrow(IOException.class);
        whenNew(CertificateChain.class).withAnyArguments().thenReturn(mCertificateChain);
        verifyServerCertificate(mCertificates);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestServerCertificateNotVerified() throws Exception {
        String serialNumber = "123";
        Certificate[] mCertificates = {mRootCertificate, mL1Certificate, mL2Certificate};
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        when(mBufferedReader.readLine()).thenReturn("test").thenReturn(null);
        verifyServerCertificate(mCertificates);
        when(mIServerUrlManager.isNaftaSxmServersUsageRequested()).thenReturn(true);
        when(mL1ServerCertificate.getSerialNumber()).thenReturn(mBigIntegerL1);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestServerCertificateChainInvalidLength() throws Exception {
        String serialNumber = "123";
        Certificate[] mCertificates = {mRootCertificate};
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        whenNew(CertificateChain.class).withAnyArguments().thenReturn(mCertificateChain);
        verifyServerCertificate(mCertificates);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestGetServerCertificatesException() throws Exception {
        String serialNumber = "123";
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        whenNew(CertificateChain.class).withAnyArguments().thenReturn(mCertificateChain);
        when(mURLConnection.getServerCertificates()).thenThrow(SSLPeerUnverifiedException.class);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestCertReadException() throws Exception {
        String serialNumber = "123";
        Certificate[] mCertificates = {mRootCertificate, mL1Certificate, mL2Certificate};
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        when(mURLConnection.getServerCertificates()).thenReturn(mCertificates);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenThrow(IOException.class);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestCertificateGenerateException() throws Exception {
        String serialNumber = "123";
        Certificate[] mCertificates = {mRootCertificate, mL1Certificate, mL2Certificate};
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        when(mURLConnection.getServerCertificates()).thenReturn(mCertificates);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(CertificateFactory.getInstance("X.509")).thenReturn(mCertificateFactory);
        when(mCertificateFactory.generateCertificate(mInputStream))
                .thenThrow(CertificateException.class);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestGetServerUrlException() throws IOException {
        String serialNumber = "123";
        when(mIServerUrlManager.formGetRequestUrl(serialNumber))
                .thenThrow(MalformedURLException.class);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    @Test
    public void getRequestIOException() throws Exception {
        String serialNumber = "123";
        Certificate[] mCertificates = {mRootCertificate, mL1Certificate, mL2Certificate};
        httpsConnectionOK(serialNumber);
        whenNew(StringBuilder.class).withAnyArguments().thenReturn(mStringBuilder);
        whenNew(InputStreamReader.class).withAnyArguments().thenReturn(mInputStreamReader);
        whenNew(BufferedReader.class).withAnyArguments().thenReturn(mBufferedReader);
        when(mBufferedReader.readLine()).thenReturn("test").thenThrow(IOException.class);
        verifyServerCertificate(mCertificates);
        assertEquals(null, mHTTPWrapper.getRequest(serialNumber));
    }

    public void verifyServerCertificate(Certificate[] mCertificates)
            throws IOException, CertificateException {
        when(mURLConnection.getServerCertificates()).thenReturn(mCertificates);
        when(mRootCertificate.getSerialNumber()).thenReturn(mBigIntegerRoot);
        when(mL1Certificate.getSerialNumber()).thenReturn(mBigIntegerL1);
        when(mL2Certificate.getSerialNumber()).thenReturn(mBigIntegerL2);
        when(mL1ServerCertificate.getSerialNumber()).thenReturn(mBigIntegerLocal);
        when(mBigIntegerL1.equals(mBigIntegerLocal)).thenReturn(true);
        when(mL1Certificate.equals(mL1ServerCertificate)).thenReturn(true);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(CertificateFactory.getInstance("X.509")).thenReturn(mCertificateFactory);
        when(mCertificateFactory.generateCertificate(mInputStream))
                .thenReturn(mL1ServerCertificate);
    }

    public void httpsConnectionOK(String serialNumber) throws IOException {
        when(mIServerUrlManager.formGetRequestUrl(serialNumber)).thenReturn(mURL);
        when(((HttpsURLConnection) mURL.openConnection())).thenReturn(mURLConnection);
        when(mURLConnection.getResponseCode()).thenReturn(HttpsURLConnection.HTTP_OK);
    }
}

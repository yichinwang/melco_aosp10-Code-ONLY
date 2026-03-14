/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CERTIFICATE_GENERATE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CERT_READ_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_DISCONNECT_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_SERVER_CERTIFICATES_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_SERVER_URL_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_URL;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.HTTP_RESPONSE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.INPUT_STREAM_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.OUTPUT_STREAM_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.POST_DISCONNECT_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.POST_ERROR_DESCRIPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.POST_SERVER_URL_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.POST_URL;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SERVER_CERTIFICATE_NOT_VERIFIED;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.URL_NULL;

import android.content.Context;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLPeerUnverifiedException;
import org.json.JSONArray;

final class HTTPWrapper implements IHTTPWrapper {

    private IServerUrlManager mServerUrlManager;
    private static int READ_TIMEOUT = 5000;
    private static int CONNECTION_TIMEOUT = 5000;
    private Context mContext;

    HTTPWrapper(IServerUrlManager serverUrlManager, Context context) {
        mServerUrlManager = serverUrlManager;
        mContext = context;
    }

    @Override
    public CertificateChain getRequest(String serialNumber) {
        CertificateChain retVal = null;
        try {
            URL url = mServerUrlManager.formGetRequestUrl(serialNumber);
            if (url != null) {
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_URL, url.toString());
                HttpsURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                urlConnection.setConnectTimeout(CONNECTION_TIMEOUT);
                urlConnection.setReadTimeout(READ_TIMEOUT);
                try (AutoCloseable autoCloseableConnection = () -> urlConnection.disconnect()) {
                    int responseCode = urlConnection.getResponseCode();
                    StringBuilder rawResponse = new StringBuilder();
                    if (responseCode == HttpsURLConnection.HTTP_OK) {
                        if (verifyServerCertificate(urlConnection) == true) {
                            String line;
                            try (InputStreamReader inputStreamReader =
                                            new InputStreamReader(
                                                    urlConnection.getInputStream(),
                                                    StandardCharsets.UTF_8);
                                    BufferedReader br = new BufferedReader(inputStreamReader)) {
                                while ((line = br.readLine()) != null) {
                                    rawResponse.append(line);
                                }
                                JSONArray jArray = new JSONArray(rawResponse.toString());
                                List<byte[]> certs = new ArrayList<>();

                                for (int i = 0; i < jArray.length(); i++) {
                                    String cert = jArray.getString(i);
                                    certs.add(cert.getBytes(StandardCharsets.UTF_8));
                                }
                                retVal = new CertificateChain(certs);
                            } catch (IOException e) {
                                MLog.w(
                                        ECU_ONLINE_SERVICE_FUNCTION_ID,
                                        INPUT_STREAM_EXCEPTION,
                                        e.toString());
                            }
                        } else {
                            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, SERVER_CERTIFICATE_NOT_VERIFIED);
                        }
                    } else {
                        MLog.w(
                                ECU_ONLINE_SERVICE_FUNCTION_ID,
                                HTTP_RESPONSE,
                                responseCode,
                                url.toString());
                    }
                    // Have to use the Exception here, as AutoCloseable close() throws it and
                    // HttpsURLConnection itself is not AutoCloseable
                } catch (Exception e) {
                    MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_DISCONNECT_EXCEPTION, e.toString());
                }
            } else {
                MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, URL_NULL);
            }
        } catch (IOException e) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_SERVER_URL_EXCEPTION, e.toString());
        }
        return retVal;
    }

    @Override
    public boolean postRequest(String serialNumber, DetailErrorCode errorId, String vin) {
        boolean retVal = false;
        try {
            URL url =
                    mServerUrlManager.formPostRequestUrl(
                            serialNumber, DetailErrorCode.getErrorDescription(errorId).first);
            if (url != null) {
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, POST_URL, url.toString());
                HttpsURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                urlConnection.setConnectTimeout(CONNECTION_TIMEOUT);
                urlConnection.setReadTimeout(READ_TIMEOUT);
                try (AutoCloseable autoCloseableConnection = () -> urlConnection.disconnect()) {
                    urlConnection.setRequestMethod("POST");
                    urlConnection.setRequestProperty("Content-Type", "application/json");
                    try (BufferedOutputStream requestBody =
                                    new BufferedOutputStream(urlConnection.getOutputStream());
                            BufferedWriter writer =
                                    new BufferedWriter(
                                            new OutputStreamWriter(
                                                    requestBody, StandardCharsets.UTF_8))) {
                        String errorDesc = DetailErrorCode.getErrorDescription(errorId).second;
                        MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, POST_ERROR_DESCRIPTION, errorDesc);
                        writer.write("{\"VIN\":\"");
                        writer.write(vin);
                        writer.write("\",\"errorDesc\":\"");
                        writer.write(errorDesc);
                        writer.write("\"}");
                        writer.flush();
                    } catch (IOException e) {
                        MLog.w(
                                ECU_ONLINE_SERVICE_FUNCTION_ID,
                                OUTPUT_STREAM_EXCEPTION,
                                e.toString());
                    }
                    int responseCode = urlConnection.getResponseCode();
                    MLog.d(
                            ECU_ONLINE_SERVICE_FUNCTION_ID,
                            HTTP_RESPONSE,
                            responseCode,
                            url.toString());
                    if (responseCode == HttpsURLConnection.HTTP_OK) {
                        retVal = true;
                    }
                    // Have to use the Exception here, as AutoCloseable close() throws it and
                    // HttpsURLConnection itself is not AutoCloseable
                } catch (Exception e) {
                    MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, POST_DISCONNECT_EXCEPTION, e.toString());
                }
            } else {
                MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, URL_NULL);
            }
        } catch (IOException e) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, POST_SERVER_URL_EXCEPTION, e.toString());
        }

        return retVal;
    }

    private X509Certificate readServerCert(String certName) {
        X509Certificate res = null;
        try (InputStream is = mContext.getAssets().open(certName)) {
            res = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(is);
        } catch (IOException e) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_READ_EXCEPTION, certName, e.toString());
        } catch (CertificateException e) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CERTIFICATE_GENERATE_EXCEPTION, e.toString());
        }
        return res;
    }

    private boolean verifyServerCertificate(HttpsURLConnection urlConnection) {
        boolean res = false;
        Certificate[] serverCertificates = new Certificate[0];
        try {
            serverCertificates = urlConnection.getServerCertificates();
        } catch (SSLPeerUnverifiedException e) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_SERVER_CERTIFICATES_EXCEPTION, e.toString());
        }
        String serverCertPath =
                ServerCertWrapper.getServerCertPath(
                        mServerUrlManager.isNaftaSxmServersUsageRequested());
        X509Certificate localServerCert = readServerCert(serverCertPath);
        if (localServerCert != null) {
            for (Certificate serverCertificate : serverCertificates) {
                if (((X509Certificate) serverCertificate)
                        .getSerialNumber()
                        .equals(localServerCert.getSerialNumber())) {
                    res = serverCertificate.equals(localServerCert);
                }
            }
        }
        return res;
    }
}

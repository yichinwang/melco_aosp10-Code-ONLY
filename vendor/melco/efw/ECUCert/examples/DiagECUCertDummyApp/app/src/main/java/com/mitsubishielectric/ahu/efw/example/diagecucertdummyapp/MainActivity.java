/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.example.diagecucertdummyapp;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.mitsubishielectric.ahu.efw.lib.ecucertdiagmgr.ECUCertDiagServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class MainActivity extends Activity {

    private static final String TAG = "TestECUCertDiagManager";
    private static final String PATH_TO_SERIAL_NUMBER =
            "/data/local/tmp/TestECUCertDiagManager/SN.txt";
    private static final String PATH_TO_DER_BASE64_CSR =
            "/data/local/tmp/TestECUCertDiagManager/ecucsr.csr.derbase64";
    private static final String PATH_TO_DER_CSR =
            "/data/local/tmp/TestECUCertDiagManager/ecucsr.csr.der";
    private static final String PATH_TO_PEM_CSR =
            "/data/local/tmp/TestECUCertDiagManager/ecucsr.csr.pem";
    private static final String PATH_TO_LEAF_CERT =
            "/data/local/tmp/TestECUCertDiagManager/ecucert.crt";
    private static final String PATH_TO_LEAF_CERT_EXPORTED =
            "/data/local/tmp/TestECUCertDiagManager/ecucert.exported.crt";

    private boolean mBound;
    private static VehicleConfigManager mVehicleConfigManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        Button readSerialNumber = new Button(this);
        readSerialNumber.setText("Read SerialNumber");
        readSerialNumber.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        try {
                            if (mBound) {
                                byte[] serialNumber = readDataFromFile(PATH_TO_SERIAL_NUMBER);
                                Log.d(TAG, "Serial Number: " + new String(serialNumber, "UTF8"));
                                int res = writeSerialNumber(serialNumber);
                                Log.d(TAG, "Serial Number result " + res);
                            } else {
                                Log.e(TAG, "VehicleConfig is not bound");
                            }
                        } catch (IOException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button exportCSRInDerBase64Format = new Button(this);
        exportCSRInDerBase64Format.setText("exportCSRInDerBase64Format");
        exportCSRInDerBase64Format.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertDiagServiceManager ecuCertDiagManager =
                                ECUCertDiagServiceManager.getInstance();
                        try {
                            Log.d(TAG, "exportCSR (der base64). start.");
                            long start = System.currentTimeMillis();
                            byte[] csr = ecuCertDiagManager.exportCSR(CSRType.DER_BASE64);
                            long end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "exportCSR (der base64). finish. result: "
                                            + (end - start)
                                            + " ms");
                            writeDataToFile(PATH_TO_DER_BASE64_CSR, csr);
                            end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "exportCSR (der base64) + writeToUsbStorage. result: "
                                            + (end - start)
                                            + " ms");
                            Log.d(TAG, "CSR DER BASE 64: " + new String(csr, "UTF8"));
                        } catch (RemoteException | IOException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button exportCSRInDerFormat = new Button(this);
        exportCSRInDerFormat.setText("exportCSRInDerFormat");
        exportCSRInDerFormat.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertDiagServiceManager ecuCertDiagManager =
                                ECUCertDiagServiceManager.getInstance();
                        try {
                            Log.d(TAG, "exportCSR (der). start.");
                            long start = System.currentTimeMillis();
                            byte[] csr = ecuCertDiagManager.exportCSR(CSRType.DER);
                            long end = System.currentTimeMillis();
                            Log.d(TAG, "exportCSR (der). finish. result: " + (end - start) + " ms");
                            writeDataToFile(PATH_TO_DER_CSR, csr);
                            end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "exportCSR (der) + writeToUsbStorage. result: "
                                            + (end - start)
                                            + " ms");
                            Log.d(TAG, "CSR DER: " + new String(csr, "UTF8"));
                        } catch (RemoteException | IOException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button exportCSRInPemFormat = new Button(this);
        exportCSRInPemFormat.setText("exportCSRInPemFormat");
        exportCSRInPemFormat.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertDiagServiceManager ecuCertDiagManager =
                                ECUCertDiagServiceManager.getInstance();
                        try {
                            Log.d(TAG, "exportCSR (pem). start.");
                            long start = System.currentTimeMillis();
                            byte[] csr = ecuCertDiagManager.exportCSR(CSRType.PEM);
                            long end = System.currentTimeMillis();
                            Log.d(TAG, "exportCSR (pem). finish. result: " + (end - start) + " ms");
                            writeDataToFile(PATH_TO_PEM_CSR, csr);
                            end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "exportCSR (pem) + writeToUsbStorage. result: "
                                            + (end - start)
                                            + " ms");
                            Log.d(TAG, "CSR PEM: " + new String(csr, "UTF8"));
                        } catch (RemoteException | IOException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button importCertificate = new Button(this);
        importCertificate.setText("importCertificate");
        importCertificate.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {

                        ECUCertDiagServiceManager ecuCertDiagManager =
                                ECUCertDiagServiceManager.getInstance();
                        try {
                            byte[] cert = readDataFromFile(PATH_TO_LEAF_CERT);
                            Log.d(TAG, new String(cert, "UTF8"));
                            Log.d(TAG, "importCertificate. start.");
                            long start = System.currentTimeMillis();
                            DetailErrorCode errorCode = ecuCertDiagManager.importCertificate(cert);
                            long end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "importCertificate. finish. result: " + (end - start) + " ms");
                            Log.d(TAG, "ERROR CODE: " + errorCode);
                            Log.d(
                                    TAG,
                                    "ERROR CODE DESCRIPTION: "
                                            + DetailErrorCode.getErrorDescription(errorCode));
                        } catch (RemoteException | IOException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        Button exportCertificate = new Button(this);
        exportCertificate.setText("exportCertificate");
        exportCertificate.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        ECUCertDiagServiceManager ecuCertDiagManager =
                                ECUCertDiagServiceManager.getInstance();
                        try {
                            Log.d(TAG, "exportCertificate (DER). start.");
                            long start = System.currentTimeMillis();
                            byte[] cert = ecuCertDiagManager.exportCertificate();
                            long end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "exportCertificate (DER). finish. result: "
                                            + (end - start)
                                            + " ms");
                            writeDataToFile(PATH_TO_LEAF_CERT_EXPORTED, cert);
                            end = System.currentTimeMillis();
                            Log.d(
                                    TAG,
                                    "exportCertificate (DER) + writeToUsbStorage. result: "
                                            + (end - start)
                                            + " ms");
                            Log.d(TAG, "Certificat DER: " + new String(cert, "UTF8"));
                        } catch (RemoteException | IOException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        connectToEsm();

        layout.addView(readSerialNumber);
        layout.addView(exportCSRInDerBase64Format);
        layout.addView(exportCSRInDerFormat);
        layout.addView(exportCSRInPemFormat);
        layout.addView(importCertificate);
        layout.addView(exportCertificate);
        setContentView(layout);
    }

    private void connectToECUCertServiceManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertDiagServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to ECUCertService");
        }
    }

    private void connectToEsm() {
        ServiceConnection sConn =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        ;
                        if (binder == null) {
                            return;
                        }
                        Log.i(TAG, "Connected to ESM");
                        mBound = true;
                        ExtSrvManager.setBinder(binder);
                        IBinder writer =
                                ExtSrvManager.getInstance()
                                        .getService(VEHICLE_CONFIG_WRITER_SERVICE);
                        if (writer != null) {
                            VehicleConfigManager.setWriterBinder(writer);
                            mVehicleConfigManager = VehicleConfigManager.getInstance();
                        } else {
                            Log.i(TAG, "Writer is null");
                        }
                        connectToECUCertServiceManager();
                    }

                    public void onServiceDisconnected(ComponentName name) {
                        mBound = false;
                        Log.i(TAG, "Disconnected from ESM");
                    }
                };
        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        bindService(intent, sConn, BIND_AUTO_CREATE);
    }

    private void writeDataToFile(String fileName, byte[] data) throws IOException {
        FileOutputStream outputStream = new FileOutputStream(fileName);
        outputStream.write(data);
        outputStream.close();
    }

    private byte[] readDataFromFile(String fileName) throws IOException {
        return Files.readAllBytes(Paths.get(fileName));
    }

    private int writeSerialNumber(byte[] serialNumber) {
        String snstring = new String(serialNumber);
        return mVehicleConfigManager.setString("ECUSERIALNUMBER", snstring);
    }
}

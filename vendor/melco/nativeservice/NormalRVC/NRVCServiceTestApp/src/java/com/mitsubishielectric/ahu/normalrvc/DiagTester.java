package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import java.util.Arrays;

public class DiagTester extends TesterBase {

    private IDiag mDiag = null;

    // Diag requests:
    private static final byte[] showCameraPreviewRequest = { 0x2F, 0x51, 0x00, 0x03, 0x01 };
    private static final byte[] hideCameraPreviewRequest = { 0x2F, 0x51, 0x00, 0x00 };

    private static final byte[] startCameraSignalDetectionRequest = { 0x31, 0x01, 0x03, 0x12, 0x04 };
    private static final byte[] stopCameraSignalDetectionRequest = { 0x31, 0x02, 0x03, 0x12 };
    private static final byte[] getCameraSignalDetectionResultRequest = { 0x31, 0x03, 0x03, 0x12 };

    // Diag responses:
    private static final byte[] showCameraPreviewPosResponse = { 0x6F, 0x51, 0x00, 0x03, 0x01 };
    private static final byte[] hideCameraPreviewPosResponse = { 0x6F, 0x51, 0x00, 0x00 };
    private static final byte[] cameraPreviewNegResponse = { 0x7F, 0x2F, 0x22 };

    private static final byte[] startCameraSignalDetectionPosResponse = { 0x71, 0x01, 0x03, 0x12 };
    private static final byte[] stopCameraSignalDetectionPosResponse = { 0x71, 0x02, 0x03, 0x12 };
    private static final byte[] getCameraSignalDetectionResultPosResponse =
            { 0x71, 0x03, 0x03, 0x12, 0x01, 0x02, 0x02 };
    private static final byte[] getCameraSignalDetectionResultNegResponse =
            { 0x71, 0x03, 0x03, 0x12, 0x00, 0x02, 0x02 };
    private static final byte[] cameraSignalDetectionNegResponse = { 0x7F, 0x31, 0x22 };

    public DiagTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "DiagTester");
    }

//--------------------------------------------------------------------------------------------------

    private boolean checkDiagConnection(String methodName) {
        if(mDiag != null)
            return true;
        else {
            Log.d(TAG, methodName + ": mDiag is null\n");
            tryAppendLog(methodName, "mDiag is null");
            return false;
        }
    }

    private String byteArr2String (byte[] arr) {
        String output = "";
        for(int i = 0; i < arr.length; i++) {
            output += String.format("%02X", arr[i]);
            if(i != arr.length - 1)
                output += " ";
        }
        return output;
    }

    private void logCommand(String action, String commandName, byte[] command) {
        String commandString = byteArr2String(command);
        Log.d(TAG, action + " " + commandName + ": " + commandString + "\n");
        tryAppendLog(action + " " + commandName,  commandString);
    }

//--------------------------------------------------------------------------------------------------

    public void getDiag() {
        if(!checkBinder("getDiag"))
            return;
        if(mDiag != null) {
            Log.d(TAG, "getDiag: IDiag already received\n");
            tryAppendLog("getDiag", "IDiag already received");
            return;
        }

        try {
            mDiag = mNRVCDaemonBinder.getDiagnostic();
            if(mDiag == null) {
                Log.d(TAG, "getDiag: received IDiag is null\n");
                tryAppendLog("getDiag", "received IDiag is null");
            }
            else {
                Log.d(TAG, "getDiag: received a valid IDiag object\n");
                tryAppendLog("getDiag", "received a valid IDiag object");
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getDiag", "RemoteException caught: " + e.getMessage());
        }
    }

    // NOTE: the following methods test positive cases only (all request commands are valid).

    public void showCameraPreview() {
        if(!checkDiagConnection("showCameraPreview"))
            return;

        Log.d(TAG, "showCameraPreview: entry\n");
        tryAppendLog("showCameraPreview", "entry");

        try {
            byte[] response = mDiag.sendDiagCommand(showCameraPreviewRequest);
            logCommand("Sent request", "showCameraPreviewRequest",
                    showCameraPreviewRequest);

            if(Arrays.equals(response, showCameraPreviewPosResponse)) {
                logCommand("Received positive response to",
                        "showCameraPreviewRequest", response);
            }
            else if(Arrays.equals(response, cameraPreviewNegResponse)) {
                logCommand("Received negative response to",
                        "showCameraPreviewRequest", response);
            }
            else {
                logCommand("Received unexpected response to",
                        "showCameraPreviewRequest", response);
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("showCameraPreview", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void hideCameraPreview() {
        if(!checkDiagConnection("hideCameraPreview"))
            return;

        Log.d(TAG, "hideCameraPreview: entry\n");
        tryAppendLog("hideCameraPreview", "entry");

        try {
            byte[] response = mDiag.sendDiagCommand(hideCameraPreviewRequest);
            logCommand("Sent request", "hideCameraPreviewRequest",
                    hideCameraPreviewRequest);

            if(Arrays.equals(response, hideCameraPreviewPosResponse)) {
                logCommand("Received positive response to",
                        "hideCameraPreviewRequest", response);
            }
            else if(Arrays.equals(response, cameraPreviewNegResponse)) {
                logCommand("Received negative response to",
                        "hideCameraPreviewRequest", response);
            }
            else {
                logCommand("Received unexpected response to",
                        "hideCameraPreviewRequest", response);
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("hideCameraPreview", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void startCameraSignalDetection() {
        if(!checkDiagConnection("startCameraSignalDetection"))
            return;

        Log.d(TAG, "startCameraSignalDetection: entry\n");
        tryAppendLog("startCameraSignalDetection", "entry");

        try {
            byte[] response = mDiag.sendDiagCommand(startCameraSignalDetectionRequest);
            logCommand("Sent request", "startCameraSignalDetectionRequest",
                    startCameraSignalDetectionRequest);

            if(Arrays.equals(response, startCameraSignalDetectionPosResponse)) {
                logCommand("Received positive response to",
                        "startCameraSignalDetectionRequest", response);
            }
            else if(Arrays.equals(response, cameraSignalDetectionNegResponse)) {
                logCommand("Received negative response to",
                        "startCameraSignalDetectionRequest", response);
            }
            else {
                logCommand("Received unexpected response to",
                        "startCameraSignalDetectionRequest", response);
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("startCameraSignalDetection", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void stopCameraSignalDetection() {
        if(!checkDiagConnection("stopCameraSignalDetection"))
            return;

        Log.d(TAG, "stopCameraSignalDetection: entry\n");
        tryAppendLog("stopCameraSignalDetection", "entry");

        try {
            byte[] response = mDiag.sendDiagCommand(stopCameraSignalDetectionRequest);
            logCommand("Sent request", "stopCameraSignalDetectionRequest",
                    stopCameraSignalDetectionRequest);

            if(Arrays.equals(response, stopCameraSignalDetectionPosResponse)) {
                logCommand("Received positive response to",
                        "stopCameraSignalDetectionRequest", response);
            }
            else if(Arrays.equals(response, cameraSignalDetectionNegResponse)) {
                logCommand("Received negative response to",
                        "stopCameraSignalDetectionRequest", response);
            }
            else {
                logCommand("Received unexpected response to",
                        "stopCameraSignalDetectionRequest", response);
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("stopCameraSignalDetection", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void getCameraSignalDetectionResults() {
        if(!checkDiagConnection("getCameraSignalDetectionResults"))
            return;

        Log.d(TAG, "getCameraSignalDetectionResults: entry\n");
        tryAppendLog("getCameraSignalDetectionResults", "entry");

        try {
            byte[] response = mDiag.sendDiagCommand(getCameraSignalDetectionResultRequest);
            logCommand("Sent request", "getCameraSignalDetectionResultRequest",
                    getCameraSignalDetectionResultRequest);

            if(Arrays.equals(response, getCameraSignalDetectionResultPosResponse)) {
                logCommand("Received positive response to",
                        "getCameraSignalDetectionResultRequest", response);
            }
            else if(Arrays.equals(response, getCameraSignalDetectionResultNegResponse)) {
                logCommand("Received negative response to",
                        "getCameraSignalDetectionResultRequest", response);
            }
            else {
                logCommand("Received unexpected response to",
                        "getCameraSignalDetectionResultRequest", response);
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getCameraSignalDetectionResults", "RemoteException caught: " +
                    e.getMessage());
        }
    }
}

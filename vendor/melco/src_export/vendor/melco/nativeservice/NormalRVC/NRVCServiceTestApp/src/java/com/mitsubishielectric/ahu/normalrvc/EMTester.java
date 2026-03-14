package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

public class EMTester extends TesterBase {

    private IEngineeringMode mEngMode = null;
    private boolean mRemoteEMenabled = false;

    private IEMCameraConfig mCameraConfig = null;
    private IEMDisplayConfig mDisplayConfig = null;
    private IEMDisplayControl mDisplayControl = null;

    static final int BRIGHT_MAX = 100;
    static final int BRIGHT_MIN = 0;


    public EMTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "EMTester");
    }

//--------------------------------------------------------------------------------------------------

    public boolean enableEM() {
        Log.d(TAG, "enableEM: entry\n");

        if(!checkBinder("enableEM"))
            return false;

        try {
            mRemoteEMenabled = mNRVCDaemonBinder.enableEngineeringMode();

            Log.d(TAG, "enableEM: enableEngineeringMode returned " +
                    String.valueOf(mRemoteEMenabled) + "\n");
            tryAppendLog("enableEM", "enableEngineeringMode returned " +
                    String.valueOf(mRemoteEMenabled));
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("enableEM", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("enableEM", "Exception caught: " + e.getMessage());
        }

        return mRemoteEMenabled;
    }

    public boolean disableEM() {
        Log.d(TAG, "disableEM: entry\n");
        boolean res = false;

        if(!checkBinder("disableEM"))
            return res;

        try {
            res = mNRVCDaemonBinder.disableEngineeringMode();

            Log.d(TAG, "disableEM: disableEngineeringMode returned " +
                    String.valueOf(res) + "\n");
            tryAppendLog("disableEM", "disableEngineeringMode returned " +
                    String.valueOf(res));

            if(res)
                mRemoteEMenabled = false;
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("disableEM", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("disableEM", "Exception caught: " + e.getMessage());
        }

        mEngMode = null;
        mCameraConfig = null;
        mDisplayConfig = null;
        mDisplayControl = null;

        return res;
    }

    public void getEM() {
        Log.d(TAG, "getEM: entry\n");
        if (mEngMode != null) {
            Log.i(TAG, "getEM: IEngineeringMode already got");
            tryAppendLog("getEM", "IEngineeringMode already got");
            return;
        }

        try {
            mEngMode = mNRVCDaemonBinder.getEngineeringMode();
            if (mEngMode != null) {
                Log.i(TAG, "getEM: NRVCServices.getEngineeringMode() returned valid object");
                tryAppendLog("getEM", "NRVCServices.getEngineeringMode() returned valid object");
            } else {
                Log.w(TAG, "getEM: NRVCServices.getEngineeringMode() returned null");
                tryAppendLog("getEM", "NRVCServices.getEngineeringMode() returned null");
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getEM", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getEM", "Exception caught: " + e.getMessage());
        }
    }

    public void quickTestEM(int presetID) {
        Log.d(TAG, "quickTestEM: preset - " + presetID + "\n");

        if (!checkBinder("quickTestEM")) return;
        if (!mRemoteEMenabled) return;
        if (mEngMode == null) {
            Log.w(TAG, "quickTestEM: IEngineeringMode is null");
            tryAppendLog("quickTestEM", "IEngineeringMode is null");
            return;
        }

        try {
            // print configs before apply preset
            printCurrentConfigs();

            Map<String, Integer> preset = new HashMap<String, Integer>();
            switch (presetID) {
                case 1:
                    preset.put("brightness", 0);
                    preset.put("contrast", 0);
                    preset.put("hue", -180);
                    preset.put("saturation", -1);
                    preset.put("spX", 150);
                    preset.put("spY", 150);
                    preset.put("scaling", IEMDisplayControl.SCALING_DEFAULT);
                    preset.put("appear", IEMDisplayControl.APPEAR_DEFAULT);

                    printPreset(preset);
                    applyPreset(preset);
                    printCurrentConfigs();
                    break;
                case 2:
                    preset.put("brightness", 100);
                    preset.put("contrast", 100);
                    preset.put("hue", 180);
                    preset.put("saturation", 1);
                    preset.put("spX", 0);
                    preset.put("spY", 0);
                    preset.put("scaling", IEMDisplayControl.SCALING_UPSCALING);
                    preset.put("appear", IEMDisplayControl.APPEAR_FULLSCREEN);

                    printPreset(preset);
                    applyPreset(preset);
                    printCurrentConfigs();
                    break;
                case 3:
                    preset.put("brightness", 50);
                    preset.put("contrast", 50);
                    preset.put("hue", 0);
                    preset.put("saturation", 0);
                    preset.put("spX", 500);
                    preset.put("spY", 300);
                    preset.put("scaling", IEMDisplayControl.SCALING_DOWNSCALING);
                    preset.put("appear", IEMDisplayControl.APPEAR_DEFAULT);

                    printPreset(preset);
                    applyPreset(preset);
                    printCurrentConfigs();
                    break;
                default:
                    Log.e(TAG, "quickTestEM: preset undefined");
                    tryAppendLog("quickTestEM", "preset undefined");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("quickTestEM", "Exception caught: " + e.getMessage());
        }
    } // Test engineering mode process

    private void applyPreset(Map<String, Integer> pst) {
        tryAppendLog("applyPreset", "--------- apply new configs ---------");
        try {
            mDisplayControl.setBrightness( pst.get("brightness") );
            mDisplayControl.setContrast( pst.get("contrast") );
            mDisplayControl.setHue( pst.get("hue") );
            mDisplayControl.setSaturation( pst.get("saturation") );
            mDisplayControl.setStartPositionX( pst.get("spX") );
            mDisplayControl.setStartPositionY( pst.get("spY") );
            mDisplayControl.setScaling( pst.get("scaling") );
            mDisplayControl.setAppear( pst.get("appear") );
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("applyPreset", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("applyPreset", "Exception caught: " + e.getMessage());
        }
    }

    private void printPreset(Map<String, Integer> pst) {
        tryAppendLog("printPreset", "------->");
        for(Object key: pst.keySet())
            tryAppendLog("", key + " = " + pst.get(key));
    }

    public void getControlObjects() {
        Log.d(TAG, "getConfigs: entry\n");
        tryAppendLog("getConfigs", "entry");

        if (!checkBinder("getConfigs")) return;
        if (mEngMode == null) {
            Log.w(TAG, "getConfigs: IEngineeringMode is null");
            tryAppendLog("getConfigs", "IEngineeringMode is null");
            return;
        }

        try {
            IEMCameraConfigList cameraConfigList = mEngMode.getCameraConfigList(false);
            if (cameraConfigList == null) {
                Log.w(TAG, "getConfigs: IEMCameraConfigList is null");
                tryAppendLog("getConfigs",
                        "IEMCameraConfigList is null: cannot proceed further");
                return;
            }

            int size = cameraConfigList.getSize();
            if (size < 1) {
                tryAppendLog("getConfigs", "IEMCameraConfigList.getSize() = " + size +
                        ": cannot proceed further");
                return;
            }

            mCameraConfig = cameraConfigList.getItem(0);
            if (mCameraConfig == null) {
                Log.w(TAG, "getConfigs: IEMCameraConfig is null");
                tryAppendLog("getConfigs", "IEMCameraConfig is null: cannot proceed further");
                return;
            }
            Log.d(TAG, "getConfigs: IEMCameraConfig received");
            tryAppendLog("getConfigs","IEMCameraConfig received");

            IEMDisplayInfoList displayInfoList = mCameraConfig.select();
            if (displayInfoList == null) {
                Log.d(TAG, "getConfigs: IEMDisplayInfoList is null");
                tryAppendLog("getConfigs", "IEMDisplayInfoList is null: cannot proceed further");
                return;
            }

            size = displayInfoList.getSize();
            if (size < 1) {
                tryAppendLog("getConfigs", "IEMDisplayInfoList.getSize() = " + size +
                        ": cannot proceed further");
                return;
            }

            mDisplayConfig = displayInfoList.getItem(0);
            if(mDisplayConfig == null) {
                Log.d(TAG, "getConfigs: IEMDisplayConfig is null");
                tryAppendLog("getConfigs", "IEMDisplayConfig is null: cannot proceed further");
                return;
            }
            Log.d(TAG, "getConfigs: IEMDisplayConfig received");
            tryAppendLog("getConfigs","IEMDisplayConfig received");

            mDisplayControl = mDisplayConfig.select();
            if (mDisplayControl == null) {
                Log.d(TAG, "getConfigs: IEMDisplayControl is null");
                tryAppendLog("getConfigs", "IEMDisplayControl is null: cannot proceed further");
                return;
            }
            Log.d(TAG, "getConfigs: IEMDisplayControl received");
            tryAppendLog("getConfigs","IEMDisplayControl received");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getConfigs", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getConfigs", "Exception caught: " + e.getMessage());
        }
    }

    public void printCurrentConfigs() {
        Log.d(TAG, "printCurrentConfigs: entry\n");
        tryAppendLog("Actual configurations ", "------->");
        try {
            if (mCameraConfig == null) {
                tryAppendLog("printCurrentConfigs", "IEMCameraConfig is null");
            } else {
                tryAppendLog("", "IEMCameraConfig.getCameraResolutionWidth() = " +
                        String.valueOf(mCameraConfig.getCameraResolutionWidth()));
                tryAppendLog("", "IEMCameraConfig.getCameraResolutionHeight() = " +
                        String.valueOf(mCameraConfig.getCameraResolutionHeight()));
                tryAppendLog("", "IEMCameraConfig.getName() = " +
                        String.valueOf(mCameraConfig.getName()));
            }


            if (mDisplayConfig == null) {
                tryAppendLog("printCurrentConfigs", "IEMDisplayConfig is null");
            } else {
                tryAppendLog("", "IEMDisplayConfig.getDisplayResolutionWidth() = " +
                        String.valueOf(mDisplayConfig.getDisplayResolutionWidth()));
                tryAppendLog("", "IEMDisplayConfig.getDisplayResolutionHeight() = " +
                        String.valueOf(mDisplayConfig.getDisplayResolutionHeight()));
            }

            if (mDisplayConfig == null) {
                tryAppendLog("printCurrentConfigs", "IEMDisplayControl is null");
            } else {
                tryAppendLog("", "IEMDisplayControl.getStartPositionX() = " +
                        String.valueOf(mDisplayControl.getStartPositionX()));
                tryAppendLog("", "IEMDisplayControl.getStartPositionY() = " +
                        String.valueOf(mDisplayControl.getStartPositionY()));
                tryAppendLog("", "IEMDisplayControl.getTop() = " +
                        String.valueOf(mDisplayControl.getTop()));
                tryAppendLog("", "IEMDisplayControl.getDown() = " +
                        String.valueOf(mDisplayControl.getDown()));
                tryAppendLog("", "IEMDisplayControl.getLeft() = " +
                        String.valueOf(mDisplayControl.getLeft()));
                tryAppendLog("", "IEMDisplayControl.getRight() = " +
                        String.valueOf(mDisplayControl.getRight()));
                tryAppendLog("", "IEMDisplayControl.getBrightness() = " +
                        String.valueOf(mDisplayControl.getBrightness()));
                tryAppendLog("", "IEMDisplayControl.getContrast() = " +
                        String.valueOf(mDisplayControl.getContrast()));
                tryAppendLog("", "IEMDisplayControl.getHue() = " +
                        String.valueOf(mDisplayControl.getHue()));
                tryAppendLog("", "IEMDisplayControl.getSaturation() = " +
                        String.valueOf(mDisplayControl.getSaturation()));
                tryAppendLog("", "IEMDisplayControl.getAppear() = " +
                        String.valueOf(mDisplayControl.getAppear()));
                tryAppendLog("", "IEMDisplayControl.getScaling() = " +
                        String.valueOf(mDisplayControl.getScaling()));
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("printCurrentConfigs", "RemoteException caught: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("printCurrentConfigs", "Exception caught: " + e.getMessage());
        }
    }


    public int setBrightnessTest(int brightness) {
        if (mEngMode == null) {
            Log.w(TAG, "processEM: IEngineeringMode is null");
            tryAppendLog("processEM", "IEngineeringMode is null");
            return -1;
        }

        if(brightness > BRIGHT_MAX || brightness < BRIGHT_MIN) {
            return -1; // range of brightness must be from 0 to 100
        }

        try {
            IEMDisplayControl displayControl = mEngMode.getCameraConfigList(false).getItem(0).
                    select().getItem(0).select();
            displayControl.setBrightness(brightness);
            tryAppendLog("setBrightnessTest", "try set brightness = " + brightness);
        }         catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setBrightness", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setBrightness", "Exception caught: " + e.getMessage());
        }

        return brightness;
    }
}

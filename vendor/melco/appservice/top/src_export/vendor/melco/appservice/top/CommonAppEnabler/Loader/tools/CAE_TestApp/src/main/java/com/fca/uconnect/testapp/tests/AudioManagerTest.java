/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IAudioManager;
import com.fca.uconnect.managers.IAudioManager.AudioPlaybackInfo;
import com.fca.uconnect.managers.IAudioManager.AudioSettings;
import com.fca.uconnect.managers.IAudioManager.RadioDataSystem;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.ResponsePrinter;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.lang.reflect.Array;
import java.lang.reflect.Method;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;

import java.nio.charset.StandardCharsets;

public class AudioManagerTest extends ManagerTest {

    private static IResultObjectParsingFunction mConvertionFoo_getAudioPlaybackStatus =
            (obj_) -> {
        AudioPlaybackInfo input = (AudioPlaybackInfo) obj_;
        return convertAudioPlaybackInfo(input);
    };

    private static IResultObjectParsingFunction mConvertionFoo_getCurrentAudioSettings =
            (obj_) -> {
        return convertAudioSettings((AudioSettings) obj_);
    };

    private static IResultObjectParsingFunction mConvertionFoo_getCurrentRadioDataStation =
            (obj_) -> {
        return convertRadioDataSystem((RadioDataSystem) obj_);
    };

    private static IResultObjectParsingFunction mConvertionFoo_getCaptureSizeRange = (obj_) -> {
        return Arrays.toString((int[]) obj_);
    };

    private static IResultObjectParsingFunction mConvertionFoo_getConnectedAudioSources =
            (obj_) -> {
        return Arrays.toString((String[]) obj_);
    };

    private static String convertAudioPlaybackInfo(AudioPlaybackInfo audioPlaybackInfo) {
        JSONObject res = new JSONObject();

        try {
            res.put("AudioPlaybackStatus", audioPlaybackInfo.getAudioPlaybackStatus().name());
            res.put("AudioMetadata", audioPlaybackInfo.getAudioMetadata());
        } catch (PropertyNotSupported | JSONException e) {

        }

        return res.toString();
    }

    private static String convertAudioSettings(AudioSettings audioSettings) {
        JSONObject res = new JSONObject();

        try {
            //res.put("Tone", audioSettings.getTone());
            res.put("HighFreqEQSettings", audioSettings.getHighFreqEQSettings());
            res.put("MidFreqEQSettings", audioSettings.getMidFreqEQSettings());
            res.put("LowFreqEQSettings", audioSettings.getLowFreqEQSettings());
            res.put("BalanceSettings", audioSettings.getBalanceSettings());
            res.put("FaderSettings", audioSettings.getFaderSettings());
        } catch (PropertyNotSupported | JSONException e) {

        }

        return res.toString();
    }

    private static String convertRadioDataSystem(RadioDataSystem radioDataSystem) {
        JSONObject res = new JSONObject();

        try {
            res.put("RadioId", radioDataSystem.getRadioID());
            res.put("ProgramId", radioDataSystem.getProgramID());
            res.put("RequestedTime", radioDataSystem.getRequestTime());
            res.put("Timezone", radioDataSystem.getTimezone());
            res.put("GPSLatitude", radioDataSystem.getGPSLatitude());
            res.put("GPSLongitude", radioDataSystem.getGPSLongitude());
            res.put("AudioMetaData", radioDataSystem.getAudioMetadata());
        } catch (PropertyNotSupported | JSONException e) {

        }

        return res.toString();
    }

    private static final class AudioManagerCallback extends FcaCallback
            implements IAudioManager.FCAIDataCaptureCallback,
                    IAudioManager.FcaIAudioCallback {

        @Override
        public void onFftDataCaptureChange(byte[] fft, int samplingRate) {
            printCallbackResult("AudioManager:FCAIDataCaptureCallback:onFftDataCaptureChange."
                    + " fft = " + new String(fft, StandardCharsets.UTF_8)
                    + "; samplingRate = " + samplingRate + "\n");
        }

        @Override
        public void onRightAudioChanneldBLevelChange(double dbLevel) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onRightAudioChanneldBLevelChange."
                    + " dbLevel = " + dbLevel + "\n");
        }

        @Override
        public void onLeftAudioChanneldBlevelChange(double dbLevel) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onLeftAudioChanneldBlevelChange."
                    + " dbLevel = " + dbLevel + "\n");
        }

        @Override
        public void onAudioSourceChange(String currentAudioSourceName) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onAudioSourceChange."
                    + " currentAudioSourceName = " + currentAudioSourceName + "\n");
        }

        @Override
        public void onConnectedAudioSourcesChanged(String[] disconnectedAudioSources) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onConnectedAudioSourcesChanged."
                    + " disconnectedAudioSources = "
                    + Arrays.toString(disconnectedAudioSources) + "\n");
        }

        @Override
        public void onAudioPlaybackStatusChange(AudioPlaybackInfo audioPlaybackInfo) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onAudioPlaybackStatusChange."
                    + " audioPlaybackInfo = " + convertAudioPlaybackInfo(audioPlaybackInfo) + "\n");
        }

        @Override
        public void onAudioSettingsChange(AudioSettings audioSettings) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onAudioSettingsChange."
                    + " audioSettings = " + convertAudioSettings(audioSettings) + "\n");
        }

        @Override
        public void onRadioDataStationChange(RadioDataSystem rds) {
            printCallbackResult("AudioManager:FcaIAudioCallback:onRadioDataStationChange."
                    + " rds = " + convertRadioDataSystem(rds) + "\n");
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static AudioManagerCallback sCallback = new AudioManagerCallback();
    private boolean isFcaCallbackInteractedWith = false;

    @Override
    public IResultObjectParsingFunction getParsingFunctionByMethod(Method method) {
        IResultObjectParsingFunction res = null;

        switch (method.getName()) {
            case "getAudioPlaybackStatus":
                res = mConvertionFoo_getAudioPlaybackStatus;
                break;
            case "getCurrentAudioSettings":
                res = mConvertionFoo_getCurrentAudioSettings;
                break;
            case "getCurrentRadioDataStation":
                res = mConvertionFoo_getCurrentRadioDataStation;
                break;
            case "getCaptureSizeRange":
                res = mConvertionFoo_getCaptureSizeRange;
                break;
            case "getConnectedAudioSources":
                res = mConvertionFoo_getConnectedAudioSources;
                break;
            default :
                break;
        }

        return res;
    }

    @Override
    public FcaCallback getFcaCallback() {
        if (!isFcaCallbackInteractedWith) {
            return null;
        } else {
            return sCallback;
        }
    }

    // "null" is allowed to be passed as a value of the "jsonArguments" parameter
    // only if a value of the "isDefArgsRequested" parameter is "true".
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        isFcaCallbackInteractedWith = false;

        try {
            stopParsing:
            for (i = 0; i < method.getParameterCount(); ++i) {
                switch (paramsTypes[i].getSimpleName()) {
                    case "int":
                        if (isDefArgsRequested)
                            arguments.add(i, 0);
                        else
                            arguments.add(i, jsonArguments.getInt(i));
                        break;
                    case "String":
                        if (isDefArgsRequested)
                            arguments.add(i, "Dummy string");
                        else
                            arguments.add(i, jsonArguments.getString(i));
                        break;
                    case "FCAIDataCaptureCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "FcaIAudioCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "boolean":
                        if (isDefArgsRequested)
                            arguments.add(i, false);
                        else
                            arguments.add(i, jsonArguments.getBoolean(i));
                        break;
                    default:
                        mErrorMsg = "ManagerTest does not support arguments with " +
                                paramsTypes[i].getSimpleName() + " type.";
                        break stopParsing;
                }
            }
        }
        catch (NumberFormatException | JSONException e) {
            mErrorMsg = "The " + i + " parameter cannot be parsed. Expected type is " +
                    paramsTypes[i].getSimpleName() +
                    " Exception message: " + e.getMessage();
        }

        if (arguments.size() != method.getParameterCount()) {
            // some arguments have not been parsed and input is considered invalid
            return null;
        } else {
            return arguments.toArray();
        }
    }
}

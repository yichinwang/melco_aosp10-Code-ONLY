/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.CanConfig;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidErrorStatus;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidMatchCheckResult;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;


public final class LidDataProviderService extends Service {
    static {
        /** This invocation is ignored because this library is already loaded by
         *  the service that runs in the same process - FcaCarService. */
        System.loadLibrary("fca_car_service_jni");
    }

    // Max amount of time to wait for a valid value of LID (ms).
    private static final int MAX_WAIT_TIME = 30000;
    // Timeout between attempts to request a valid value of LID (ms).
    private static final int REQUEST_TIMEOUT = 300;

    private final ILidDataProvider.Stub mBinder = new ILidDataProvider.Stub() {
        @Override
        public LidValue getLidValue(@NonNull String lidName) {
            LidValue lidVal = LidDataProviderService.this.getLidValue(lidName);

            if (lidVal.getError() == LidErrorStatus.ERR_AGAIN) {
                lidVal = waitAndRepeatLidValueRequest(lidVal);
            }

            return lidVal;
        }

        @Override
        public List<LidValue> getLidValueList(@NonNull List<String> lidNames) {
            List<LidValue> res = new ArrayList<>();

            for (String lidName : lidNames) {
                res.add(getLidValue(lidName));
            }

            return res;
        }

        @Override
        public LidMatchCheckResult checkLidValue(@NonNull String lidName,
                @NonNull String expectedVal) {
            LidValue currentVal = LidDataProviderService.this.getLidValue(lidName);

            if (currentVal.isError()) {
                return new LidMatchCheckResult(lidName, currentVal.getError());
            } else {
                return compareLidValues(currentVal, expectedVal);
            }
        }

        @Override
        public List<LidMatchCheckResult> checkLidValueMap(@NonNull Map expectedLidValuesMapIn) {
            Map<String,String> expectedLidValuesMap = new HashMap<>();
            try {
                expectedLidValuesMap = (Map<String,String>) expectedLidValuesMapIn;
            } catch (ClassCastException e) {
                throw new IllegalArgumentException(
                        "The input parameter must correspond to the Map<String,String> type");
            }

            List<LidMatchCheckResult> res = new ArrayList<>();

            for (Map.Entry<String,String> entry : expectedLidValuesMap.entrySet()) {
                res.add(checkLidValue(entry.getKey(), entry.getValue()));
            }

            return res;
        }

        @Override
        @NonNull
        public CanConfig getCanConfig() {
            return LidDataProviderService.this.getCanConfig();
        }
    };

    private LidMatchCheckResult compareLidValues(@NonNull LidValue currentVal,
            @NonNull String expectedVal) {
        LidMatchCheckResult res = new LidMatchCheckResult(currentVal.getName(),
                LidErrorStatus.ERR_WRONG_NUMBER_FORMAT);

        Number convertedExpectedVal = convertStringToNumber(expectedVal, currentVal.getType());

        if (convertedExpectedVal != null && currentVal.getValue() != null) {
            boolean comparisonRes = checkNumbersEquality(currentVal.getValue(),
                    convertedExpectedVal, currentVal.getType());

            res = new LidMatchCheckResult(currentVal.getName(), comparisonRes);
        }

        return res;
    }

    private Number convertStringToNumber(@NonNull String strVal, @NonNull LidValue.Type type) {
        Number convertedVal = null;

        try {
            switch (type) {
                case VAL_INT:
                    // NumberFormatException will occur if strVal represents "long" value
                    convertedVal = Integer.valueOf(strVal);
                    break;
                case VAL_LONG:
                    convertedVal = Long.valueOf(strVal);
                    break;
                case VAL_FLOAT:
                    convertedVal = Float.valueOf(strVal);
                    break;
                default:
                    // it is considered as NumberFormatException
            }
        } catch (NumberFormatException e) {
            // return null
        }

        return convertedVal;
    }

    private boolean checkNumbersEquality(@NonNull Number num1, @NonNull Number num2,
            @NonNull LidValue.Type type) {
        switch (type) {
            case VAL_INT:
                return num1.intValue() == num2.intValue();
            case VAL_LONG:
                return num1.longValue() == num2.longValue();
            case VAL_FLOAT:
                return BigDecimal.valueOf(num1.floatValue())
                        .compareTo(BigDecimal.valueOf(num2.floatValue())) == 0;
            default:
                return false;
        }
    }

    // it is a blocking request to wait for the initialization
    private LidValue waitAndRepeatLidValueRequest(@NonNull final LidValue defLidVal) {
        LidValue res = defLidVal;
        final int attemptsNum = MAX_WAIT_TIME / REQUEST_TIMEOUT;

        for (int i = 0; i < attemptsNum; ++i) {
            try {
                Thread.sleep(REQUEST_TIMEOUT);
                res = LidDataProviderService.this.getLidValue(defLidVal.getName());

                if (res.getError() != LidErrorStatus.ERR_AGAIN) {
                    break;
                }
            } catch (InterruptedException e) {
                MLog.w(FcaCarServiceLog.FUNC_ID,
                        FcaCarServiceLog.LOG_ID_THREAD_INTERRUPTED);
                Thread.currentThread().interrupt();
                res = defLidVal;
                break;
            }
        }

        return res;
    }

    private native LidValue getLidValue(@NonNull String lidName);

    private native CanConfig getCanConfig();

    @Override
    public IBinder onBind(@NonNull Intent intent) {
        return mBinder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}

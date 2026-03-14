/**
 * @file        EngModeProxiDetailsActivity.java
 * @brief       This file hold the activit for showing the PROXI details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Navaneeth
 */

package com.mitsubishielectric.ahu.app.engmode;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class EngModeProxiDetailsActivity extends AppCompatActivity {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);

    private static final String TAG = "PROXI-DETAILS";

    private TextView mLogView;
    private TextView mTvHeadingVehicleModel;
    private TextView mTvHeadingProxiBrandConfiguration2;
    private TextView mTvHeadingProxiCountryCode;
    private TextView mTvVehicleModel;
    private TextView mTvProxiBrandConfiguration2;
    private TextView mTvProxiVehicleLineConfiguration;
    private TextView mTvProxiMarketArea;
    private TextView mTvProxiCountryCode;
    private TextView mTvProxiClusterDisplayType;
    private TextView mTvProxiBrowsingEnable;
    private TextView mTvProxiAudioRepetition;
    private TextView mTvProxiNavRepetition;
    private TextView mTvProxiPhoneRepetition;
    private TextView mTvProxiProjectionMode;
    private TextView mTvProxiProjectionModeSelection;
    private TextView mTvProxiNavPresence;
    private TextView mTvProxiGpsPresence;
    private ExtSrvManager mExtSrvManager = null;
    private boolean mIsWritePermission = false;
    private OutputStreamWriter mLogFileWriter;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * @brief Member variable for the instance of cpu com service connection.
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, final IBinder service) {

            log(TAG, "Extended Service" + " - " + service);
            ExtSrvManager.setBinder(service);
            mExtSrvManager = ExtSrvManager.getInstance();
            initVehicleConfig();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            log(TAG, "Service Disconnected");
            mExtSrvManager = null;
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mLogFileWriter != null) {
            try {
                mLogFileWriter.close();
            } catch (IOException e) {
                TraceLog.log(TAG, String.valueOf(e));
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_proxi_details);
        mLogView = findViewById(R.id.logtextview);
        mLogView.setMovementMethod(new ScrollingMovementMethod());

        mTvHeadingVehicleModel = findViewById(R.id.HEADING_VEHICLE_MODEL);
        mTvHeadingProxiBrandConfiguration2 =  findViewById(R.id.HEADING_PROXI_BRAND_CONFIGURATION_2);
        mTvHeadingProxiCountryCode =  findViewById(R.id.HEADING_PROXI_COUNTRY_CODE);
        mTvVehicleModel =  findViewById(R.id.VEHICLE_MODEL);
        mTvProxiBrandConfiguration2 =  findViewById(R.id.PROXI_BRAND_CONFIGURATION_2);
        mTvProxiVehicleLineConfiguration =  findViewById(R.id.PROXI_VEHICLE_LINE_CONFIGURATION);
        mTvProxiCountryCode =  findViewById(R.id.PROXI_COUNTRY_CODE);
        mTvProxiMarketArea =  findViewById(R.id.PROXI_MARKET_AREA);
        mTvProxiClusterDisplayType =  findViewById(R.id.PROXI_CLUSTER_DISPLAY_TYPE);
        mTvProxiBrowsingEnable =  findViewById(R.id.PROXI_BROWSING_ENABLE);
        mTvProxiAudioRepetition =  findViewById(R.id.PROXI_AUDIO_REPETITION);
        mTvProxiNavRepetition =  findViewById(R.id.PROXI_NAV_REPETITION);
        mTvProxiPhoneRepetition =  findViewById(R.id.PROXI_PHONE_REPETITION);
        mTvProxiProjectionMode =  findViewById(R.id.PROXI_PROJECTION_MODE);
        mTvProxiProjectionModeSelection =  findViewById(R.id.PROXI_PROJECTION_MODE_SELECTION);
        mTvProxiNavPresence =  findViewById(R.id.PROXI_NAV_PRESENCE);
        mTvProxiGpsPresence =  findViewById(R.id.PROXI_GPS_PRESENCE);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        Button btnExit = findViewById(R.id.btnExit);
        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                log(TAG, "Exit");
                finish();
            }
        });

        requestWritePermission();
        bindExtendedService();
    }


    /**
     * @brief This method binds to ExtendedServiceManager.
     */
    private void bindExtendedService() {
        log(TAG, "ExtendedServiceManager binding started");
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(
                    "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager",
                    "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService");
            extSrvMngIntent.putExtra("binderType", 0);

            if (bindService(extSrvMngIntent, mSyncConnection, Context.BIND_AUTO_CREATE)) {
                log(TAG, "ExtendedServiceManager binding successful");
            } else {
                log(TAG, "ExtendedServiceManager binding failed");
            }
        }
    }

    /**
     * @brief Initialize and get the current proxi details
     */
    public void initVehicleConfig() {

        IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        IBinder vehicleConfigWriterBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_WRITER_SERVICE);

        VehicleConfigManager.setReaderBinder(vehicleConfigReaderBinder);
        VehicleConfigManager.setWriterBinder(vehicleConfigWriterBinder);

        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        int ret = 0;

        VCString vehicleModel = new VCString();
        ret = vehicleConfigManager.getString("VEHICLE_MODEL", vehicleModel);
        if (ret == 0) {
            log(TAG, "VEHICLE_MODEL : " + vehicleModel.value);
            mTvHeadingVehicleModel.setText(vehicleModel.value + " - ");
            mTvVehicleModel.setText("VEHICLE_MODEL : " + vehicleModel.value);
        } else {
            log(TAG, "VEHICLE_MODEL request failed : " + ret);
            mTvHeadingVehicleModel.setText("VEHICLE_MODEL : FAILED");
            mTvVehicleModel.setText("VEHICLE_MODEL : FAILED");
        }

        VCByte proxiBrandConfiguration2 = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_BRAND_CONFIGURATION_2", proxiBrandConfiguration2);
        if (ret == 0) {

            String brand;
            switch (proxiBrandConfiguration2.value) {
                case 0:
                    brand = "Unbranded";
                    break;
                case 1:
                    brand = "Fiat";
                    break;
                case 2:
                    brand = "Lancia";
                    break;
                case 3:
                    brand = "Alfa Romeo";
                    break;
                case 4:
                    brand = "Fiat Professional";
                    break;
                case 5:
                    brand = "Abarth";
                    break;
                case 6:
                    brand = "Maserati";
                    break;
                case 7:
                    brand = "Ferrari";
                    break;
                case 8:
                    brand = "Chrysler";
                    break;
                case 9:
                    brand = "Dodge";
                    break;
                case 10:
                    brand = "Jeep";
                    break;
                case 11:
                    brand = "RAM";
                    break;
                case 12:
                    brand = "SRT";
                    break;
                case 13:
                    brand = "PSA (Citroen)";
                    break;
                case 14:
                    brand = "PSA (Peugeot)";
                    break;
                case 15:
                    brand = "Ford";
                    break;
                default:
                    brand = "UNBRANDED";
            }

            log(TAG, "PROXI_BRAND_CONFIGURATION_2 : " + brand);
            mTvHeadingProxiBrandConfiguration2.setText(brand + " - ");
            mTvProxiBrandConfiguration2.setText("PROXI_BRAND_CONFIGURATION_2 : " + brand
                    + " [ " + proxiBrandConfiguration2.value + " ] ");
        } else {
            log(TAG, "PROXI_BRAND_CONFIGURATION_2 request failed : " + ret);
            mTvHeadingProxiBrandConfiguration2.setText("PROXI_BRAND_CONFIGURATION_2 : FAILED");
            mTvProxiBrandConfiguration2.setText("PROXI_BRAND_CONFIGURATION_2 : FAILED");
        }

        VCByte proxiCountryCode = new VCByte();
        if (mUtil.isPnetArchSupport(vehicleModel.value)) {
            ret = vehicleConfigManager.getByte("PNET_PROXI_DESTINATION", proxiCountryCode);
        } else {
            ret = vehicleConfigManager.getByte("PROXI_COUNTRY_CODE", proxiCountryCode);
        }
        int countryCode = EngModeHmiConstants.DEFAULT_COUNTRY_CODE;
        if (ret == 0) {
            String country;
            countryCode = (proxiCountryCode.value & 0xFF);
            sLogerInstance.info(EngModeLogIds.ENG_MODE_COUNTRY_CODE, (int) countryCode);


            switch ((int) countryCode) {
                case 0:
                    country = "World";
                    break;
                case 2:
                    country = "United States of America";
                    break;
                case 4:
                    country = "Canada";
                    break;
                case 5:
                    country = "United Kingdom";
                    break;
                case 14:
                    country = "Mexico";
                    break;
                case 15:
                    country = "Brazil";
                    break;
                case 16:
                    country = "China Mainland";
                    break;
                case 21:
                    country = "Belgium";
                    break;
                case 45:
                    country = "Chile";
                    break;
                case 140:
                    country = "Netherlands";
                    break;
                case 211:
                    country = "Argentina";
                    break;
                case 153:
                    country = "Paraguai";
                    break;
                case 207:
                    country = "Uruguai";
                    break;
                default:
                    country = "World";
            }

            log(TAG, "PROXI_COUNTRY_CODE : " + (int) countryCode);
            sLogerInstance.info(EngModeLogIds.ENG_MODE_PROXY_COUNTRY_CODE, (int) countryCode);

            mTvHeadingProxiCountryCode.setText(" [ " + country + " ] ");
            mTvProxiCountryCode.setText("PROXI_COUNTRY_CODE : " + country + " [ " + (int) countryCode + " ] ");
        } else {
            log(TAG, "PROXI_COUNTRY_CODE request failed : " + ret);
            mTvHeadingProxiCountryCode.setText("PROXI_COUNTRY_CODE : FAILED");
            mTvProxiCountryCode.setText("PROXI_COUNTRY_CODE : FAILED");
        }


        VCByte proxiVehicleLineConfiguration = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_VEHICLE_LINE_CONFIGURATION", proxiVehicleLineConfiguration);
        if (ret == 0) {

            String vehicleLine;
            switch ((int) proxiVehicleLineConfiguration.value) {
                case 0:
                    vehicleLine = "Invalid";
                    break;
                case 51:
                    vehicleLine = "343 (33 Hex)";
                    break;
                case 52:
                    vehicleLine = "327FL (34 Hex)";
                    break;
                case 53:
                    vehicleLine = "226 (35 Hex)";
                    break;
                case 80:
                    vehicleLine = "PF (50 Hex)";
                    break;
                case 81:
                    vehicleLine = "KL (51 Hex)";
                    break;
                case 82:
                    vehicleLine = "UF (52 Hex)";
                    break;
                case 83:
                    vehicleLine = "UT (53 Hex)";
                    break;
                case 84:
                    vehicleLine = "334 (54 Hex)";
                    break;
                case 85:
                    vehicleLine = "520 (55 Hex)";
                    break;
                case 86:
                    vehicleLine = "551 (56 Hex)";
                    break;
                case 87:
                    vehicleLine = "338 (57 Hex)";
                    break;
                case 88:
                    vehicleLine = "521 (58 Hex)";
                    break;
                case 89:
                    vehicleLine = "636 VM (59 Hex)";
                    break;
                case 90:
                    vehicleLine = "356 (5A Hex)";
                    break;
                case 91:
                    vehicleLine = "952 (5B Hex)";
                    break;
                case 92:
                    vehicleLine = "341 (5C Hex)";
                    break;
                case 93:
                    vehicleLine = "552/MP (5D Hex)";
                    break;
                case 94:
                    vehicleLine = "949 (5E Hex)";
                    break;
                case 95:
                    vehicleLine = "523 (5F Hex)";
                    break;
                case 96:
                    vehicleLine = "358 (60 Hex)";
                    break;
                case 97:
                    vehicleLine = "359 (61 Hex)";
                    break;
                case 98:
                    vehicleLine = "553/M4 (62 Hex)";
                    break;
                case 99:
                    vehicleLine = "556/M6 (63 Hex)";
                    break;
                case 100:
                    vehicleLine = "K8 (64 Hex)";
                    break;
                default:
                    vehicleLine = "Invalid";
            }

            log(TAG, "PROXI_VEHICLE_LINE_CONFIGURATION : " + proxiVehicleLineConfiguration.value);
            mTvProxiVehicleLineConfiguration.setText("PROXI_VEHICLE_LINE_CONFIGURATION : "
                    + vehicleLine + " [ " + proxiVehicleLineConfiguration.value + " ] ");
        } else {
            log(TAG, "PROXI_VEHICLE_LINE_CONFIGURATION request failed : " + ret);
            mTvProxiVehicleLineConfiguration.setText("PROXI_VEHICLE_LINE_CONFIGURATION : FAILED");
        }

        VCByte proxiMarketArea = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_MARKET_AREA", proxiMarketArea);
        if (ret == 0) {
            String market;
            switch ((int) proxiMarketArea.value) {
                case 0:
                    market = "NAFTA";
                    break;
                case 1:
                    market = "EMEA ";
                    break;
                case 2:
                    market = "LATAM";
                    break;
                case 3:
                    market = "APAC ";
                    break;
                default:
                    market = "NAFTA";
            }
            log(TAG, "PROXI_MARKET_AREA : " + proxiMarketArea.value);
            mTvProxiMarketArea.setText("PROXI_MARKET_AREA : " + market + " [ " + proxiMarketArea.value + " ] ");
        } else {
            log(TAG, "PROXI_MARKET_AREA request failed : " + ret);
            mTvProxiMarketArea.setText("PROXI_MARKET_AREA : FAILED");
        }

        VCByte proxiClusterDisplayType = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_CLUSTER_DISPLAY_TYPE", proxiClusterDisplayType);
        if (ret == 0) {
            log(TAG, "PROXI_CLUSTER_DISPLAY_TYPE : " + proxiClusterDisplayType.value);
            mTvProxiClusterDisplayType.setText("PROXI_CLUSTER_DISPLAY_TYPE : "
                    + getPresence(proxiClusterDisplayType.value));
        } else {
            log(TAG, "PROXI_CLUSTER_DISPLAY_TYPE request failed : " + ret);
            mTvProxiClusterDisplayType.setText("PROXI_CLUSTER_DISPLAY_TYPE : FAILED");
        }


        VCByte proxiBrowsingEnable = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_BROWSING_ENABLE", proxiBrowsingEnable);
        if (ret == 0) {
            log(TAG, "PROXI_BROWSING_ENABLE : " + proxiBrowsingEnable.value);
            mTvProxiBrowsingEnable.setText("PROXI_BROWSING_ENABLE : " + getPresence(proxiBrowsingEnable.value));
        } else {
            log(TAG, "PROXI_BROWSING_ENABLE request failed : " + ret);
            mTvProxiBrowsingEnable.setText("PROXI_BROWSING_ENABLE : FAILED");
        }

        VCByte proxiNavRepetition = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_NAV_REPETITION", proxiNavRepetition);
        if (ret == 0) {
            log(TAG, "PROXI_NAV_REPETITION : " + proxiNavRepetition.value);
            mTvProxiNavRepetition.setText("PROXI_NAV_REPETITION : " + getPresence(proxiNavRepetition.value));
        } else {
            log(TAG, "PROXI_NAV_REPETITION request failed : " + ret);
            mTvProxiNavRepetition.setText("PROXI_NAV_REPETITION : FAILED");
        }


        VCByte proxiAudioRepetition = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_AUDIO_REPETITION", proxiAudioRepetition);
        if (ret == 0) {
            log(TAG, "PROXI_AUDIO_REPETITION : " + proxiAudioRepetition.value);
            mTvProxiAudioRepetition.setText("PROXI_AUDIO_REPETITION : " + getPresence(proxiAudioRepetition.value));
        } else {
            log(TAG, "PROXI_AUDIO_REPETITION request failed : " + ret);
            mTvProxiAudioRepetition.setText("PROXI_AUDIO_REPETITION : FAILED");
        }

        VCByte proxiPhoneRepetition = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_PHONE_REPETITION", proxiPhoneRepetition);
        if (ret == 0) {
            log(TAG, "PROXI_PHONE_REPETITION : " + proxiPhoneRepetition.value);
            mTvProxiPhoneRepetition.setText("PROXI_PHONE_REPETITION : " + getPresence(proxiPhoneRepetition.value));
        } else {
            log(TAG, "PROXI_PHONE_REPETITION request failed : " + ret);
            mTvProxiPhoneRepetition.setText("PROXI_PHONE_REPETITION : FAILED");
        }

        VCByte proxiProjectionMode = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_PROJECTION_MODE", proxiProjectionMode);
        if (ret == 0) {
            log(TAG, "PROXI_PROJECTION_MODE : " + proxiProjectionMode.value);
            mTvProxiProjectionMode.setText("PROXI_PROJECTION_MODE : " + getPresence(proxiProjectionMode.value));
        } else {
            log(TAG, "PROXI_PROJECTION_MODE request failed : " + ret);
            mTvProxiProjectionMode.setText("PROXI_PROJECTION_MODE : FAILED");
        }

        VCByte proxiProjectionModeSelection = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_PROJECTION_MODE_SELECTION", proxiProjectionModeSelection);
        if (ret == 0) {
            log(TAG, "PROXI_PROJECTION_MODE_SELECTION : " + proxiProjectionModeSelection.value);
            if (proxiProjectionModeSelection.value == 0x00) {
                mTvProxiProjectionModeSelection.setText("PROXI_PROJECTION_MODE_SELECTION : "
                        + "CarPlay + Android Auto" + " [ " + proxiProjectionModeSelection.value + " ] ");
            } else {
                mTvProxiProjectionModeSelection.setText("PROXI_PROJECTION_MODE_SELECTION : Not Used");
            }
        } else {
            log(TAG, "PROXI_PROJECTION_MODE_SELECTION request failed : " + ret);
            mTvProxiProjectionModeSelection.setText("PROXI_PROJECTION_MODE_SELECTION : FAILED");
        }

        VCByte proxiNavPresence = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_NAV_PRESENCE", proxiNavPresence);
        if (ret == 0) {
            log(TAG, "PROXI_NAV_PRESENCE : " + proxiNavPresence.value);
            mTvProxiNavPresence.setText("PROXI_NAV_PRESENCE : " + getPresence(proxiNavPresence.value));
        } else {
            log(TAG, "PROXI_NAV_PRESENCE request failed : " + ret);
            mTvProxiNavPresence.setText("PROXI_NAV_PRESENCE : FAILED");
        }


        VCByte proxiGpsPresence = new VCByte();
        ret = vehicleConfigManager.getByte("PROXI_GPS_PRESENCE", proxiGpsPresence);
        if (ret == 0) {
            log(TAG, "PROXI_GPS_PRESENCE : " + proxiGpsPresence.value);
            mTvProxiGpsPresence.setText("PROXI_GPS_PRESENCE : " + getPresence(proxiGpsPresence.value));
        } else {
            log(TAG, "PROXI_GPS_PRESENCE request failed : " + ret);
            mTvProxiGpsPresence.setText("PROXI_GPS_PRESENCE : FAILED");
        }
    }


    /**
     * @brief Method to return the presence string according tot he input
     * @param value : byte input
     * @return : String representation of input byte
     */
    private String getPresence(byte value) {
        String status;
        if (value == 0x01) {
            status = "Present";
        } else {
            status = "Absent";
        }
        return status;
    }

    /**
     * @brief Method show/write the logs
     * @param tag : String log tag
     * @param value : String log value
     */
    private void log(String tag, String value) {
        Log.d(TAG,  "Values " + value + " Value :" + tag);
        mLogView.append("\n" + value);

        if (mIsWritePermission) {
            try {
                if (mLogFileWriter != null) {
                    mLogFileWriter.write("\n" + value);
                } else {
                    Log.d(TAG, "logFileWriter NULL");
                }
            } catch (IOException e) {
                TraceLog.exceptionLog("File Writing exception", e);
            }
        }

        if (mLogView.getLayout() != null) {
            final int scrollAmount = mLogView.getLayout().getLineTop(mLogView.getLineCount()) - mLogView.getHeight();
            // if there is no need to scroll, scrollAmount will be <=0
            if (scrollAmount > 0) {
                mLogView.scrollTo(0, scrollAmount);
            } else {
                mLogView.scrollTo(0, 0);
            }
        }
    }

    /**
     * @brief Method to initialize the log writer
     */
    private void initLogWriter() {

        if (mIsWritePermission) {
            String filename = "IPC_Sample_App_log.txt";
            try {
                mLogFileWriter = new OutputStreamWriter(openFileOutput(filename, Context.MODE_APPEND));
            } catch (FileNotFoundException e) {
                TraceLog.log(TAG, String.valueOf(e));
            }

        }
    }

    /**
     * @brief Method to request write permission
     */
    private void requestWritePermission() {

        // Here, thisActivity is the current activity
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {

            // Permission is not granted
            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
            } else {
                // No explanation needed; request the permission
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);

                // MY_PERMISSIONS_REQUEST_WRITE_CONTACTS is an
                // app-defined int constant. The callback method gets the
                // result of the request.
            }

        } else {
            mIsWritePermission = true;
            initLogWriter();
            // Permission has already been granted
        }

    }

    /**
     * @brief Call back method when user grant/deny permission
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        if (requestCode == 1) {
            // If request is cancelled, the result arrays are empty.
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // permission was granted, yay! Do the
                // contacts-related task you need to do.
                mIsWritePermission = true;
                initLogWriter();
            } else {
                // permission denied, boo! Disable the
                // functionality that depends on this permission.
                mIsWritePermission = false;
            }
        }
    }
}
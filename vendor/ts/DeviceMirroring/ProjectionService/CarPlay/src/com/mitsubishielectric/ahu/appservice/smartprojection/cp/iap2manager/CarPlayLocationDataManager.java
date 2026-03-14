/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayLocationDataManager.java
/// @brief    CarPlayLocationDataManager.
/// @details  CarPlayLocationDataManager.
/// @version 1.0
/// @author  xiongalong
/// @date    2018-09-22
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-22               xiongalong         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;


import android.os.Handler;
import android.os.Message;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.content.Context;
import android.location.GpsStatus;
import android.location.Location;
import android.location.GpsSatellite;
import android.location.GpsStatus.NmeaListener;
import android.location.LocationManager;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;

import java.util.ArrayList;
import java.util.Iterator;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.TimeZone;
import java.util.Arrays;
import java.util.Date;
import java.math.BigDecimal;
import java.math.RoundingMode;



/**
 * CarPlayLocationDataManager module of CarPlay.
 */

public class CarPlayLocationDataManager {

    private static final String TAG = "CarPlayLocationDataManager";

    /*
     * Location info type,
     * when CarPlay connected, Apple will send Location start/stop req with the type to HU.
     */
    public static final int NMEA_SENTENCE_TYPE_NULL  =  0x00;
    public static final int NMEA_SENTENCE_TYPE_GPGGA =  0x01;
    public static final int NMEA_SENTENCE_TYPE_GPRMC =  0x02;
    public static final int NMEA_SENTENCE_TYPE_PASCD =  0x08;

    /*
     * NMEA_SENTENCE_TYPE_GPGGA_INDICATOR
     */
    public static final int NMEA_SENTENCE_TYPE_GPGGA_INDICATOR = 6;
    public static final int NMEA_SENTENCE_TYPE_PASCD_SLIP_DETECT = 0;
    public static final int NMEA_SENTENCE_TYPE_PASCD_SAMPLE_COUNT = 1;
    public static final String NMEA_SENTENCE_TYPE_PASCD_TIME_OFFST = "0.00";

    public static final int ONE_THOUSAND = 1000;
    public static final int ONE_HOUR_MINUTES = 3600;
    public static final int ONE_HUNDRED = 100;
    public static final int SIXTEEN = 16;
    public static final int NINE = 9;
    public static final int TEN = 10;
    public static final int DEGREES_MAX = 360;
    public static final double MILEPERSEC = 0.5144;
    private static final int DECIMAL_LENGTH = 14;
    private static final RoundingMode DECIMAL_MODE = RoundingMode.HALF_UP;

    /*
     * Location thread used to get location data from VehicleDataProvider periodic.
     * This is period.
     */
    private static final int LOCATION_DATA_RECV_THREAD_PERIOD = 1000; // 1s temporary.

    /*
     * Location send thread used to send location data to Apple device.
     * This is period.
     */
    private static final int LOCATION_DATA_SEND_THREAD_PERIOD = 1000; // 1s temporary.

    /*
     * Communication(OOB, send location) with Apple through this module.
     */
    private IapController mIapController = null;

    /*
     * Get Location and other vehicle data from system through this module.
     */
    private VehicleDataProvider mVehicleDataProvider = null;

    /*
     * Location send thread used to send location data to Apple device periodic.
     */
    private SendLocationDataThread mSendLocationDataThread = null;

    /*
     * Pascd Speed Thread.
     */
    private PascdSpeedThread mPascdSpeedThread = null;
    /*
     * CarPlayIap2Manager.
     */
    private CarPlayIap2Manager mCarPlayIap2Manager = CarPlayIap2Manager.getInstance();

    private String mCarPlayPascd = null;
    /*
     * GPGGA #9
     */
    private double mPrecision = 0.0;
    private double mAltitude = 0.0;

    /*
     * Global parameters.
     */
    private String strHour = null;
    private String strMinute = null;
    private String strSecond = null;
    private String strMillisecond = null;
    private String utcTime = null;
    private SimpleDateFormat hour = null;
    private SimpleDateFormat minute = null;
    private SimpleDateFormat second = null;
    private SimpleDateFormat millisecond = null;

    /**
     * The four value is for wired, wireless carplay and usb session in same device case.
     */
    private int mDataTypeMask1 = NMEA_SENTENCE_TYPE_NULL;
    private int mDeviceHandle1 = -1;

    private int mDataTypeMask2 = NMEA_SENTENCE_TYPE_NULL;
    private int mDeviceHandle2 = -1;

    private long mSendTime = 0;
    private long mSleepTime = 0;
    private long mGpsTime = 0;

    private String mLastAltitude = null;

    private Context mContext = null;

    /**
     * Construct of the class.
     */
    public CarPlayLocationDataManager(Context context) {
        mContext = context;
        mIapController = IapController.getInstance();

        /**
         * Initialize internal module.
         */
        mVehicleDataProvider = VehicleDataProvider.getInstance(context);
    }

    /**
     * When CarPlay Connected, this method will be called.
     */
    public void onSessionEstablished() {
        /*
         * Class internal process.
         */
        LogUtil.info(TAG, "CarPlayLocationDataManager onSessionEstablished");
        LocationManager locationManager =
            (LocationManager)mContext.getSystemService(Context.LOCATION_SERVICE);
        if ((locationManager != null)
            && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            LogUtil.info(TAG, "register NMEA listener");
            locationManager.addNmeaListener(mNmeaListener);
        }

        if (mSendLocationDataThread != null) {
            mSendLocationDataThread.stopThread();
        }
        if (mPascdSpeedThread != null) {
            mPascdSpeedThread.stopThread();
        }

        mSendTime = 0;
        mSleepTime = 0;
        mGpsTime = 0;
        mLastAltitude = null;

        mSendLocationDataThread = new SendLocationDataThread();
        mPascdSpeedThread = new PascdSpeedThread();

        mSendLocationDataThread.start();
        mPascdSpeedThread.start();
    }

    /**
     * When CarPlay Disconnected, this method will be called.
     */
    public void onSessionDestoryed() {
        /**
         * Class internal process.
         */
        LogUtil.info(TAG, "CarPlayLocationDataManager onSessionDestoryed");
        LocationManager locationManager =
            (LocationManager)mContext.getSystemService(Context.LOCATION_SERVICE);
        if ((locationManager != null)
            && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            LogUtil.info(TAG, "remove nmea listener");
            locationManager.removeNmeaListener(mNmeaListener);
        }

        if (mSendLocationDataThread != null) {
            mSendLocationDataThread.stopThread();
        }
        if (mPascdSpeedThread != null) {
            mPascdSpeedThread.stopThread();
        }
        mDataTypeMask1 = NMEA_SENTENCE_TYPE_NULL;
        mDataTypeMask2 = NMEA_SENTENCE_TYPE_NULL;

        mDeviceHandle1 = -1;
        mDeviceHandle2 = -1;

        mSendTime = 0;
        mSleepTime = 0;
        mGpsTime = 0;
        mLastAltitude = null;
    }

    /**
     * This method is used to process location event received from Apple device.
     * @param event notify type.
     * @param data notify detail.
     */
    public void locationEventHandle(int deviceHandle, int event, int data) {
        LogUtil.info(TAG, "location event handler deviceHandle: " + deviceHandle
            + "event: " + event
            + " data:" + data);

        if (event == IpodIapConst
            .IpodIapNotifyInfoType.IAP_INFO_TYPE_START_LOCATION_INFO) {
            mLastAltitude = null;

            // setting here for the calling before session established.
            if ((mDeviceHandle1 == -1) && (mDeviceHandle2 == -1)) {
                mDataTypeMask1 = data;
                mDeviceHandle1 = deviceHandle;
            }

            if (mSendLocationDataThread != null) {
                mSendLocationDataThread.setDataType(deviceHandle, data);
            }
        } else if (event == IpodIapConst
            .IpodIapNotifyInfoType.IAP_INFO_TYPE_STOP_LOCATION_INFO) {
            if (mSendLocationDataThread != null) {
                mSendLocationDataThread.clearDataType(deviceHandle, data);
            }
        } else if (event == IpodIapConst
            .IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS) {
            if (mDeviceHandle1 == deviceHandle) {
                mDataTypeMask1 = NMEA_SENTENCE_TYPE_NULL;
                mDeviceHandle1 = -1;
            } else if (mDeviceHandle2 == deviceHandle) {
                mDataTypeMask2 = NMEA_SENTENCE_TYPE_NULL;
                mDeviceHandle2 = -1;
            }
        }

    }

    // Send location data to IapController once a second.
    public class SendLocationDataThread extends Thread {
        private boolean runningFlag = true;

        public void stopThread() {
            runningFlag = false;
        }

        public boolean isRunning() {
            return runningFlag;
        }

        private void dumpData() {
            LogUtil.info(TAG, "setDataType end"
                + " mDeviceHandle1:" + mDeviceHandle1 + " mDataTypeMask1:" + mDataTypeMask1
                + " mDeviceHandle2:" + mDeviceHandle2 + " mDataTypeMask2:" + mDataTypeMask2);
        }


        /**
         * This method is used to update data type, according Apple's requires.
         * @param type apple's requirement.
         */
        public void setDataType(int deviceHandle, int type) {
            LogUtil.info(TAG, "setDataType deviceHandle:" + deviceHandle + " type:" + type);
            dumpData();

            if (mDeviceHandle1 == deviceHandle) {
                mDataTypeMask1 |= type;
                dumpData();
                return;
            }

            if (mDeviceHandle2 == deviceHandle) {
                mDataTypeMask2 |= type;
                dumpData();
                return;
            }

            if (mDeviceHandle1 == -1) {
                mDeviceHandle1 = deviceHandle;
                mDataTypeMask1 = type;
                dumpData();
                return;
            }

            if (mDeviceHandle2 == -1) {
                mDeviceHandle2 = deviceHandle;
                mDataTypeMask2 = type;
                dumpData();
                return;
            }
        }

        /**
         * This method is used to clear data type, according Apple's requires.
         *
         * @param type apple's requirement.
         */
        public void clearDataType(int deviceHandle, int type) {
            LogUtil.info(TAG, "clearDataType deviceHandle:" + deviceHandle + " type:" + type);
            dumpData();

            if (mDeviceHandle1 == deviceHandle) {
                mDataTypeMask1 = type;

                if (mDataTypeMask1 == NMEA_SENTENCE_TYPE_NULL) {
                    mDeviceHandle1 = -1;
                }
            }

            if (mDeviceHandle2 == deviceHandle) {
                mDataTypeMask2 = type;

                if (mDataTypeMask2 == NMEA_SENTENCE_TYPE_NULL) {
                    mDeviceHandle2 = -1;
                }
            }

            dumpData();
        }

        @Override
        public void run() {
            while (runningFlag && !Thread.currentThread().isInterrupted()) {

                if (mSendTime == 0) {
                    mSendTime = System.currentTimeMillis();
                }

                if (mSleepTime == 0) {
                    mSleepTime = SystemClock.uptimeMillis();
                }

                if (mDataTypeMask1 != NMEA_SENTENCE_TYPE_NULL) {
                    sendLocationData(mDeviceHandle1, mDataTypeMask1 ,mSendTime);
                }
                if (mDataTypeMask2 != NMEA_SENTENCE_TYPE_NULL) {
                    sendLocationData(mDeviceHandle2, mDataTypeMask2 ,mSendTime);
                }

                //get next send time
                if (mGpsTime != 0) {
                    mGpsTime += ONE_THOUSAND;
                }
                mSendTime += ONE_THOUSAND;
                mSleepTime += ONE_THOUSAND;

                try {
                    long current = SystemClock.uptimeMillis();
                    if (current < mSleepTime) {
                        SystemClock.sleep(mSleepTime - current);
                    }
                    //get system time and tickcount AGAIN
                    if (current > mSleepTime) {
                        mSendTime  = System.currentTimeMillis();
                        mSleepTime = SystemClock.uptimeMillis();
                    }
                } catch (Exception exception) {
                    LogUtil.verbose(TAG, "send location data to IapController InterruptedExcept:"
                        + exception.toString());
                }
            }
        }
    }


    /**
     * Send realtime location data to Apple device.
     */
    public void sendLocationData(int deviceHandle, int dataTypeMask, long  timeMills) {
        Location location = mVehicleDataProvider.getLastLocation();
        GpsStatus gpsStatus = mVehicleDataProvider.getVehicleGpsStatus();
        // LogUtil.info(TAG, "dataTypeMask = " + dataTypeMask);


        if (location == null) {
            LogUtil.info(TAG, "location is null");
        } else {
            if (mGpsTime == 0) {
                mGpsTime = location.getTime();
                LogUtil.info(TAG,"get time from location  mGpsTime : " + mGpsTime);
            }

            if ((dataTypeMask & NMEA_SENTENCE_TYPE_GPGGA) == NMEA_SENTENCE_TYPE_GPGGA) {

                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
                double accuracy = location.getAccuracy();

                // double altitude = location.getAltitude();

                CarPlayGpgga carPlayGpgga = CarPlayGpgga.getInstance();
                carPlayGpgga.setSentenceId("GPGGA");
                carPlayGpgga.setUtctime(getUtcTime(mGpsTime));
                double positiveLatitute = getPositiveNumber(latitude);
                carPlayGpgga.setLatitudeNumber(changeLatitudeNumber(positiveLatitute));
                carPlayGpgga.setLatitudePosition(judgeLatitudePosition(latitude));
                double positiveLongtitude = getPositiveNumber(longitude);
                carPlayGpgga.setLongitudeNumber(changeLongitudeNumber(positiveLongtitude));
                carPlayGpgga.setLongitudePosition(judgelongitudePosition(longitude));
                carPlayGpgga.setIndicator(NMEA_SENTENCE_TYPE_GPGGA_INDICATOR);
                carPlayGpgga.setHorizontalPrecision(mPrecision);
                carPlayGpgga.setSeaAltitude(changeAltitude(mAltitude));
                carPlayGpgga.setUnitsAltitude('M');
                carPlayGpgga.setUnitsGeoidalSeparation('M');
                String exclusiveorNumber = getExclusiveOrNumber(carPlayGpgga.toString());
                String gpgga = null;
                gpgga = "$" + carPlayGpgga.toString() + "*" + exclusiveorNumber;

                byte[] bys = gpgga.getBytes();
                int arrayLength = gpgga.length();
                byte[] bys2 = new byte[arrayLength + 1];
                for (int i = 0; i < arrayLength; i++) {
                    bys2[i] = bys[i];
                }
                bys2[arrayLength] = 0;
                int bys2ArrayLength = bys2.length;
                // LogUtil.info(TAG, "gpgga: " + gpgga);
                // LogUtil.info(TAG, "gpgga");
                mIapController.iap_setLocationInfo(deviceHandle, bys2, bys2ArrayLength);
            }

            if ((dataTypeMask & NMEA_SENTENCE_TYPE_GPRMC) == NMEA_SENTENCE_TYPE_GPRMC) {
                //send GPRMC data to IapController

                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
                double accuracy = location.getAccuracy();
                // double altitude = location.getAltitude();
                float degrees = location.getBearing();   //GPRMC 9
                // final float degrees = location.getExtras()
                //     .getFloat(com.mitsubishielectric.location.
                //        Location.EXTRA_VEHICLE_HEADING_DEGREES);
                // LogUtil.info(TAG, "degrees0312: " + degrees);
                if (degrees == DEGREES_MAX) {
                    degrees = 0;
                }
                // LogUtil.info(TAG, "degrees0312 2 :" + degrees);
                double transferSpeed = location.getSpeed();
                final double groundSpeedInKnots = transferSpeed / MILEPERSEC;         //GPRMC 8
                // LogUtil.info(TAG, "GPRMC 8th location.getSpeed() = " + groundSpeedInKnots);

                CarPlayGprmc carPlayGprmc = CarPlayGprmc.getInstance();
                carPlayGprmc.setSentenceId("GPRMC");
                carPlayGprmc.setUtcTime(getUtcTime(mGpsTime));
                carPlayGprmc.setDataStatus('A');
                double positiveLatitute = getPositiveNumber(latitude);
                carPlayGprmc.setLatitudeNumber(changeLatitudeNumber(positiveLatitute));
                carPlayGprmc.setLatitudePosition(judgeLatitudePosition(latitude));
                double positiveLongtitude = getPositiveNumber(longitude);
                carPlayGprmc.setLongitudeNumber(changeLongitudeNumber(positiveLongtitude));
                carPlayGprmc.setLongitudePosition(judgelongitudePosition(longitude));
                carPlayGprmc.setGroundSpeedInKnots(groundSpeedInKnots);
                carPlayGprmc.setTrackMadeGoodInDegreeTrue(degrees);
                carPlayGprmc.setUtcDate(getUtcDate(location.getTime()));

                String exclusiveorNumber = getExclusiveOrNumber(carPlayGprmc.toString());
                String gprmc = null;
                gprmc = "$" + carPlayGprmc.toString() + "*" + exclusiveorNumber;

                byte[] bys = gprmc.getBytes();
                int arrayLength = gprmc.length();
                byte[] bys2 = new byte[arrayLength + 1];
                for (int i = 0; i < arrayLength; i++) {
                    bys2[i] = bys[i];
                }
                bys2[arrayLength] = 0;
                int bys2ArrayLength = bys2.length;
                // LogUtil.info(TAG, "gprmc: " + gprmc);
                // LogUtil.info(TAG, "gprmc");
                mIapController.iap_setLocationInfo(deviceHandle, bys2, bys2ArrayLength);
            }
        }


        if ((dataTypeMask & NMEA_SENTENCE_TYPE_PASCD) == NMEA_SENTENCE_TYPE_PASCD) {
            // send PASCD data to IapController

            String carPlayPascd = "PASCD," + getCurrentSeconds(timeMills) + "," + "C,"
                + getTransmissionState() + "," + "0," + "10,";
            if (mCarPlayPascd == null) {
                // do not send pascd sentence.
            } else {
                carPlayPascd = carPlayPascd + mCarPlayPascd;

                String exclusiveorNumber = getExclusiveOrNumber(carPlayPascd);
                String pascd = "$" + carPlayPascd.toString() + "*" + exclusiveorNumber;
                byte[] bys = pascd.getBytes();
                int arrayLength = pascd.length();
                byte[] bys2 = new byte[arrayLength + 1];
                for (int i = 0; i < arrayLength; i++) {
                    bys2[i] = bys[i];
                }
                bys2[arrayLength] = 0;
                int bys2ArrayLength = bys2.length;
                // LogUtil.info(TAG, "pascd: " + pascd);
                // LogUtil.info(TAG, "pascd: ");
                mIapController.iap_setLocationInfo(deviceHandle, bys2, bys2ArrayLength);
            }
        }
    }

    public class PascdSpeedThread extends Thread {
        private boolean speedFlag = true;

        public void stopThread() {
            speedFlag = false;
        }

        @Override
        public void run() {
            while (speedFlag && !Thread.currentThread().isInterrupted()) {
                String carPlayPascdTemp = "0.00," + getSpeed() + ",";
                try {
                    Thread.sleep(ONE_HUNDRED);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                for (int i = 1; i < TEN; i++) {
                    carPlayPascdTemp = carPlayPascdTemp + "0." + i + "0,";
                    carPlayPascdTemp = carPlayPascdTemp + getSpeed() + ",";
                    try {
                        Thread.sleep(ONE_HUNDRED);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }

                carPlayPascdTemp = carPlayPascdTemp.substring(0,carPlayPascdTemp.length() - 1);
                mCarPlayPascd = carPlayPascdTemp;
                carPlayPascdTemp = null;
            }
        }
    }

    /**
     * Get the Speed info of the Vehicle.
     *
     * @return The Speed info of the Vehicle.
     */
    public synchronized String getSpeed() {
        //get speed of vehicle and then change it from km/h to m/s
        float speed = mVehicleDataProvider.getSpeed();
        // LogUtil.info(TAG, "speed from VehicleDataProvider = " + speed);
        //LogUtil.info(TAG, "vehicle speed[m/s] = " + speed);
        float speedSecondMeters = 0.0f;
        try {
            speedSecondMeters = new BigDecimal(Math.round(new BigDecimal(String.valueOf(speed))
                .multiply(new BigDecimal(String.valueOf(ONE_THOUSAND))).floatValue()))
                .divide(new BigDecimal(String.valueOf(ONE_THOUSAND)), DECIMAL_LENGTH, DECIMAL_MODE)
                .floatValue();
        } catch (NumberFormatException ex) {
            LogUtil.info(TAG, "getSpeed exception:" + ex);
        } catch (ArithmeticException ariEx) {
            LogUtil.info(TAG, "getSpeed exception:" + ariEx);
        }
        // LogUtil.info(TAG, "vehicel speed is " + speedSecondMeters + " m/s");
        String str = String.valueOf(speedSecondMeters);
        for (int i = 0; i < str.length(); i++) {
            if ('.' == str.charAt(i)) {
                int decimalNumber = str.length() - 1 - i;
                if (decimalNumber == 0) {
                    str = str + ".000";
                } else if (decimalNumber == 1) {
                    str = str + "00";
                } else if (decimalNumber == 2) {
                    str = str + "0";
                }
            }
        }
        // LogUtil.info(TAG, "PASCD speed we set = " + str);
        return str;
    }

    /**
     * Get the seconds between the early hours of the day and now.
     */
    public String getCurrentSeconds(long now) {
        float currentSeconds = 0;
        String seconds = new String();
        try {
            SimpleDateFormat sdfOne = new SimpleDateFormat("yyyy-MM-dd");

            // CACDF-59337, ignore HU timezero.
            sdfOne.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
            currentSeconds = (new BigDecimal(String.valueOf(now))
                    .subtract(new BigDecimal(String.valueOf(
                    sdfOne.parse(sdfOne.format(now)).getTime()))))
                .divide(new BigDecimal(String.valueOf(ONE_THOUSAND)), DECIMAL_LENGTH, DECIMAL_MODE)
                .floatValue();
            seconds = String.valueOf(currentSeconds);
            for (int i = 0; i < seconds.length(); i++) {
                if ('.' == seconds.charAt(i)) {
                    int decimalNumber = seconds.length() - 1 - i;
                    if (decimalNumber == 0) {
                        seconds = seconds + ".000";
                    } else if (decimalNumber == 1) {
                        seconds = seconds + "00";
                    } else if (decimalNumber == 2) {
                        seconds = seconds + "0";
                    }
                }
            }
        } catch (ParseException exception) {
            exception.printStackTrace();
        } catch (NumberFormatException ex) {
            LogUtil.info(TAG, "getCurrentSeconds exception:" + ex);
        } catch (ArithmeticException ariEx) {
            LogUtil.info(TAG, "getCurrentSeconds exception:" + ariEx);
        }
        return seconds;
    }

    /**
     * get transmissionState for PASCD.
     */
    public char getTransmissionState() {
        char state;
        state = mCarPlayIap2Manager.getTransmissionState();
        return state;
    }

    /**
     * get Exclusive or number for GPGGA GPRMC PASCD.
     */
    public String getExclusiveOrNumber(String pascd) {
        int number = 0;
        byte[] bys = pascd.getBytes();
        for (int i = 0; i < bys.length; i++) {
            number = bys[i] ^ number;
        }
        String str = decimalToHex(number);
        if (str.length() == 1) {
            str = "0" + str;
        } else if (str.length() == 0) {
            str = "00";
        }
        return str;
    }

    /**
     * get UTC time for CarPlayGpgga and CarPlayGprmc.
     */
    public String getUtcTime(long timeMills) {
        hour = new SimpleDateFormat("HH");
        minute = new SimpleDateFormat("mm");
        second = new SimpleDateFormat("ss");
        millisecond = new SimpleDateFormat("SS");
        strHour = getStrutcTime(timeMills, hour);
        strMinute = getStrutcTime(timeMills, minute);
        strSecond = getStrutcTime(timeMills, second);
        strMillisecond = getStrutcTime(timeMills, millisecond);
        utcTime = strHour + strMinute + strSecond + "." + strMillisecond;
        return utcTime;
    }

    /**
     * get Strutc time for CarPlayGpgga and CarPlayGprmc.
     */
    public static String getStrutcTime(long timeMills, SimpleDateFormat dateFormat) {
        Date date = new Date(timeMills);

        // CACDF-59337, ignore HU timezero.
        dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));

        String str = dateFormat.format(date);
        if (str.length() < 2) {
            str = "0" + str;
        } else if (str.length() > 2) {
            str = str.substring(0,2);
        }
        return str;
    }

    /**
     * get utc date for CarPlayGprmc.
     */
    public String getUtcDate(long timeMills) {
        SimpleDateFormat formatter = new SimpleDateFormat("ddMMyy");
        Date date = new Date(timeMills);

        // CACDF-59337, ignore HU timezero.
        formatter.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));

        String utcTime = formatter.format(date);
        return utcTime;
    }

    /**
     * Judge the position for latitude, south is 'S',north is 'N'.
     */
    public char judgeLatitudePosition(double latitude) {
        if (latitude < 0) {
            return 'S';
        } else {
            return 'N';
        }
    }

    /**
     * Judge the position for longitude,east is 'E', west is 'W'.
     */
    public char judgelongitudePosition(double longitude) {
        if (longitude < 0) {
            return 'W';
        } else {
            return 'E';
        }
    }

    /**
     * get positive number for Latitude and Longitude.
     */
    public double getPositiveNumber(double number) {
        if (number <= 0) {
            return -number;
        } else {
            return number;
        }


    }

    public String changeLatitudeNumber(double latitude) {
        int du = (new Double(latitude)).intValue();
        int fen = (new Double((latitude - du) * 60 * 1000000)).intValue();
        String strDu = (new Integer(du)).toString();
        if(strDu.length()==1){
            strDu = "0"+strDu;
        }
        String strFen = "";
        for(int i=0; i<8; i++) {
            strFen = toHexChar(fen%10) + strFen;
            fen = fen / 10;
            if(i==5) {
                strFen = "." + strFen;
            }
        }
        return strDu+strFen;
    }

    public String changeLongitudeNumber(double longitude) {
        int du = (new Double(longitude)).intValue();
        int fen = (new Double((longitude - du) * 60 * 1000000)).intValue();
        String strDu = (new Integer(du)).toString();
        if (strDu.length() == 1) {
            strDu = "00"+strDu;
        } else if (strDu.length() == 2) {
            strDu = "0"+strDu;
        }
        String strFen = "";
        for(int i=0; i<8; i++) {
            strFen = toHexChar(fen%10) + strFen;
            fen = fen / 10;
            if(i==5) {
                strFen = "." + strFen;
            }
        }
        // LogUtil.info(TAG, "strFen2: " + strFen);
        return strDu+strFen;
    }

    /**
     * change the decimal system to the hexadecimal.
     */
    public String decimalToHex(int decimal) {
        String hex = "";
        while (decimal != 0) {
            int hexValue = decimal % SIXTEEN;
            hex = toHexChar(hexValue) + hex;
            decimal = decimal / SIXTEEN;
        }
        return  hex;
    }

    /**
     * change the decimal system to the hexadecimal.
     */
    public char toHexChar(int hexValue) {
        if (hexValue <= NINE && hexValue >= 0) {
            return (char)(hexValue + '0');
        } else {
            return (char)(hexValue - TEN + 'A');
        }
    }

    public String changeAltitude(double altitude) {
        int alt = (new Double(altitude * 10)).intValue();
        String str = "";
        while(alt!=0) {
            str = toHexChar(alt%10) + str;
            alt = alt / 10;
            if(str.length()==1) {
                str = "." + str;
                if(alt==0) {
                    str = "0" + str;
                }
            }
        }
        if(str.length()==0) {
            str = "0.0";
        }
        // CACDF-31551.
        if (!str.matches("[0-9]+\\.[0-9]")) {
            LogUtil.info(TAG, "changeAltitude illegal format str = " + str);
            str = mLastAltitude;
            if (str == null) {
                str = "0.0";
            }
        }
        mLastAltitude = str;

        return str;
    }

    NmeaListener mNmeaListener = new NmeaListener() {
        @Override
        public void onNmeaReceived(long timestamp, String nmea) {
            // LogUtil.info(TAG, "onNmeaReceived timestamp = " + timestamp + " nmea = " + nmea);
            final int precisionPos = 8;
            final int altitudePos = 9;
            if (nmea.contains("GPGGA")) {
                String[] result = nmea.split(",");
                if (result != null && result.length >= 11) {
                    try {
                        mPrecision = Double.parseDouble(result[precisionPos]);
                        // LogUtil.info(TAG, "NmeaListener mPrecision = " + mPrecision);
                    } catch (Exception ex) {
                        mPrecision = 0.0;
                    }

                    try {
                        mAltitude = Double.parseDouble(result[altitudePos]);
                        // LogUtil.info(TAG, "NmeaListener mAltitude = " + mAltitude);
                    } catch (Exception ex) {
                        mAltitude = 0.0;
                    }
                }
            }
        }
    };

    /**
     * Get the last known location.
     *
     * @return The last known location, or null if not available
     */
    public synchronized Location getLastLocation() {
        Location location = null;
        LocationManager locationManager =
            (LocationManager)mContext.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager != null) {
            location = locationManager.getLastKnownLocation(LocationManager.FUSED_PROVIDER);
        }
        return location;
    }
}

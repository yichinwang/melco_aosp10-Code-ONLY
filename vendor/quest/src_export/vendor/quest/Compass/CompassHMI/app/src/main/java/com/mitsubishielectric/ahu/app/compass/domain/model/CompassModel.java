/**
 * @file       CompassModel.java
 * @brief      CompassModel class provides interface to connect with Compass service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.icu.text.DecimalFormatSymbols;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiConstant;
import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiLogIds;
import com.mitsubishielectric.ahu.app.compass.presentation.presenter.CompassPresenter;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


/**
 * @brief CompassModel class holds the parameters for compass. This class contains the
 *        definition of members which is the part of compass.
 */
public class CompassModel implements ICompassModel {

    /**
     * Instance of CompassServiceInterfaceManager.
     */
    private CompassServiceInterfaceManager mCompassServiceInterfaceManager
            = CompassServiceInterfaceManager.getInstance();

    /**
     * Instance of mCompassPresenter.
     */
    private CompassPresenter mCompassPresenter;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Handler instance for climate front model
     */
    private CompassModelHandler mHandler;

    /**
     * Context instance
     */
    private Context mContext;

    /**
     * Default Simple Date format
     */

    /**
     * Character instance used in formatter
     */
    private Character mSeparator;

    /**
     * Default format for date
     */
    private DateFormat mDateFormat = new SimpleDateFormat(CompassHmiConstant.DAY_NAME_FORMAT);

    /**
     * Default format for year
     */
    private DateFormat mYearFormat = new SimpleDateFormat(CompassHmiConstant.YEAR_NAME_FORMAT);

    /**
     * Variable to hold Current Locale
     */
    private Locale mCurrentLocale;

    /**
     * Constructor of CompassModel.
     */
    public CompassModel() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_HMI_FUNCTION_ID);
        mCompassServiceInterfaceManager.addMainModelNotifyListener(CompassModel.this);
    }

    /**
     * @brief Method to add Compass main presenter.
     * @param compassPresenter : CompassPresenter instance.
     */
    @Override
    public void addCompassPresenter(CompassPresenter compassPresenter) {
        entryLog();
        mHandler = new CompassModelHandler(compassPresenter);
        mCompassPresenter = compassPresenter;
        exitLog();
    }

    /**
     * @brief Method to update day and date.
     * @param day : Current day.
     * @param date : Current date.
     */
    @Override
    public void updateDate(String day, String date) {

        entryLog();

        if (day != null && !day.isEmpty() && date != null && !date.isEmpty()) {
            Bundle bundle = new Bundle();
            bundle.putString("day", day);
            bundle.putString("date", date);
            bundle.putInt("id", CompassHmiConstant.DATE_ID);
            Message msg = new Message();
            msg.setData(bundle);
            mLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_MODEL_UPDATE_DATE_DAY_AND_DATE,
                    day, date);
            if (mHandler != null) {
                mHandler.sendMessage(msg);
            } else {
                mLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_MODEL_UPDATE_DATE_NULL_HANDLER,
                        "updateDtae: Handler NULL.");
            }
        } else {
            mLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_MODEL_UPDATE_DATE_NULL_DATA,
                    "Service has returned null day or date.");
        }

        exitLog();
    }

    /**
     * @brief Method to notify status change of direction.
     * @param direction : Current direction in which vehicle is moving.
     * @param degree : Current degree of direction.
     * @param latitude : Current latitude.
     * @param longitude : Current longitude.
     */
    @Override
    public void notifyStatus(String direction, int degree, double latitude, double longitude) {

        entryLog();

        String lat = formatLatLong(latitude);
        String longitudeStr = formatLatLong(longitude);


        Bundle bundle = new Bundle();
        bundle.putString("direction", direction);
        bundle.putInt("degree", degree);
        bundle.putString("latitude", lat);
        bundle.putString("longitude", longitudeStr);
        bundle.putInt("id", CompassHmiConstant.DIRECTION_ID);

        Message msg = new Message();
        msg.setData(bundle);
        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_MODEL_NOTIFY_STATUS_NULL_HANDLER,
                    ">>> notifyStatus: Handler NULL");
        }

        exitLog();
    }

    /**
     * @brief Method to format lat long up to 6 digit.
     */
    private String formatLatLong(double valueToBeFormatted) {
        String formattedValInString = "";
        if (valueToBeFormatted == 0.0) {
            formattedValInString = CompassHmiConstant.COMPASS_DEFAULT_VALUE;
        } else {
            String value = String.valueOf(valueToBeFormatted);
            value = value.replace(mSeparator, '.');
            double formattedValue = Double.parseDouble(value);
            formattedValue = (long) (formattedValue * 1000000D) / 1000000D;

            formattedValInString = Double.toString(formattedValue);
            formattedValInString = formattedValInString.replace('.', mSeparator);
        }

        return formattedValInString;

    }

    /**
     * @brief Method to unbind service.
     * @param context : Context.
     */
    @Override
    public void unbindService(Context context) {
        mCompassServiceInterfaceManager.unbindService(context);
    }

    /**
     * @brief Method to update date and direction.
     */
    @Override
    public void onCompassServiceConnected() {
        CompassDetailsItem compassDetailsItem = mCompassServiceInterfaceManager.getCompassDetails();
        if (compassDetailsItem != null) {
            log(Log.INFO, CompassHmiConstant.TAG,
                    "Updating the details to hmi" + compassDetailsItem.getLatitude());
            mLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_MODEL_ON_COMPASS_DAY_DATE,
                    compassDetailsItem.getDay(), compassDetailsItem.getDate());
            mLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_MODEL_ON_COMPASS_LAT_LONG,
                    String.valueOf(compassDetailsItem.getLatitude()),
                    String.valueOf(compassDetailsItem.getLongitude()));
            mCompassPresenter.updateDate(compassDetailsItem.getDay(), compassDetailsItem.getDate());

            String latitude = formatLatLong(compassDetailsItem.getLatitude());
            String longitude = formatLatLong(compassDetailsItem.getLongitude());

            mCompassPresenter.updateDirectionChange(compassDetailsItem.getDirection(),
                    compassDetailsItem.getDegree(),
                    latitude, longitude);
        }
    }

    /**
     * @brief Method to update locale change.
     */
    @Override
    public void onLocaleChanged() {
        mCompassPresenter.reSetView();
        initLatLongFormatter();
    }

    /**
     * @brief Method to bind service.
     * @param context : Context.
     */
    @Override
    public void bindService(Context context) {
        mContext = context;
        initLatLongFormatter();
        mCompassServiceInterfaceManager.bindService(context);

    }

    /**
     * @brief This Class provides implementation details of CompassModelHandler class.
     */
    private static class CompassModelHandler extends Handler {

        /**
         * Weak reference object
         */
        private CompassPresenter mPresenterInstance;

        /**
         * @param presenter : Object of CompassPresenter class.
         * @brief Parameterized constructor for CompassModelHandler.
         */
        public CompassModelHandler(CompassPresenter presenter) {
            mPresenterInstance = presenter;
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {

            entryLog();

            Bundle bundle = msg.getData();
            int id = bundle.getInt("id");
            if (mPresenterInstance != null) {
                if (id == CompassHmiConstant.DATE_ID) {
                    String day = bundle.getString("day");
                    String date = bundle.getString("date");
                    mPresenterInstance.updateDate(day, date);
                }

                if (id == CompassHmiConstant.DIRECTION_ID) {
                    String direction = bundle.getString("direction");
                    int degree = bundle.getInt("degree");
                    String latitude = bundle.getString("latitude");
                    String longitude = bundle.getString("longitude");
                    mPresenterInstance.updateDirectionChange(direction, degree, latitude, longitude);
                }
            }

            exitLog();

        }
    }

    /**
     * @brief Initializing latitude longitude formatter
     */
    private void initLatLongFormatter() {
        Locale currentLocale = mContext.getResources().getConfiguration().getLocales().get(0);
        DecimalFormatSymbols decimalFormatSymbols = DecimalFormatSymbols.getInstance(currentLocale);
        mSeparator = decimalFormatSymbols.getDecimalSeparator();

    }

    /**
     * @brief Method to update Day change.
     */
    @Override
    public void onDayChange() {

        entryLog();

        entryLog();
        Calendar calendar = Calendar.getInstance();
        Date date = calendar.getTime();
        mCurrentLocale = mContext.getResources().getConfiguration().getLocales().get(0);

        String weekdayName = new SimpleDateFormat(CompassHmiConstant.WEEKDAY_NAME_FORMAT,
                mCurrentLocale).format(date);
        String currentMonth = new SimpleDateFormat(CompassHmiConstant.MONTH_NAME_FORMAT,
                mCurrentLocale).format(date);

        String mLatestDay = weekdayName + ", " + mDateFormat.format(date);
        String mLatestDate = currentMonth + " " + mYearFormat.format(date);

        updateDate(mLatestDay, mLatestDate);
        exitLog();
    }
}

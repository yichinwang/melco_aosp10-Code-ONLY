/**
 * @file TimeSelector.java
 * @brief This class creates a time selection view
 * @copyright : COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *      ALL RIGHTS RESERVED
 * @author shanooj p p
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view.timeselector;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.text.format.DateFormat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.TouchInterceptorLayout;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;



public class TimeSelector  extends TouchInterceptorLayout {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Max limit of hour in 12 hour format
     */
    private static final int HOUR_MAX_LIMIT_12 = 12;

    /**
     * Max limit of hour in 24 hour format
     */
    private static final int HOUR_MAX_LIMIT_24 = 23;

    /**
     * value zero
     */
    private static final int INDEX_ZERO = 0;

    /**
     * index of AM
     */
    private static final int AM = 0;

    /**
     * Index of PM
     */
    private static final int PM = 1;

    /**
     * Max limit of minute
     */
    private static final int MINUTE_MAX_LIMIT = 60;

    /**
     * Minimum limit of minute
     */
    private static final int MINUTE_MINIMUM_LIMIT = 0;

    /**
     * Minimum limit of hour 12
     */
    private static final int HOURS_MINIMUM_LIMIT_12 = 1;

    /**
     * Minimum limit of hour
     */
    private static final int HOURS_MINIMUM_LIMIT_24 = 0;

    /**
     * To identify the long press.
     */
    private boolean mTouched;

    /**
     * To hold the time when touch detected.
     */
    private long mTouchTime;

    /**
     * To identify the long press.
     */
    private int mTouchedId;

    /**
     * To store runnable action.
     */
    private Runnable mMinuteDecreaseAction;

    private Runnable mMinuteIncreaseAction;

    private Runnable mHourDecreaseAction;

    private Runnable mHourIncreaseAction;

    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * View to store the main layout
     */
    private View mView;
    /**
     * Instance to store the context
     */
    private Context mContext;

    /**
     * Instance to store hour
     */
    private int mHour;

    /**
     * Instance to store Minute
     */
    private int mMinute;

    /**
     * Instance to store am / pm
     */
    private String mAmOrPm;

    /**
     * Instance to store Time
     */
    private String mTime;

    /**
     * Decimal formatter to format integer to 2 decimal value
     */
    private DecimalFormat mDecimalFormatter;

    /**
     * Time selection change listener Instance
     */
    private OnTimeSelectedListener mOnTimeSelectedListener;

    /**
     * item visible in hour recycle view
     */
    private int mFirstVisibleInListViewHour;

    /**
     * item visible in minutes recycle view
     */
    private int mFirstVisibleInListViewMinute;

    /**
     * recycle view visible position of hour
     */
    private int mPositionHour;

    /**
     * recycle view visible position of minute
     */
    private int mPosMinute;

    /**
     * recycle view visible position of Am/Pm
     */
    private int mPosAmPm;

    /**
     * instance to identify the scroll up for hour
     */
    private boolean mHourScrollUp;

    /**
     * instance to identify the scroll down for hour
     */
    private boolean mHourScrollDown;

    /**
     * instance to identify the scroll up for minute
     */
    private boolean mMinuteScrollUp;

    /**
     * instance to identify the scroll down for minute
     */
    private boolean mMinuteScrollDown;

    /**
     * TextView for minute separator
     */
    private TextView mTextViewMinuteSeparator;

    /**
     * RecyclerView for hour
     */
    private RecyclerView mRecyclerViewHour;

    /**
     * RecyclerView for minute
     */
    private RecyclerView mRecyclerViewMinute;

    /**
     * RecyclerView for AM/PM
     */
    private RecyclerView mRecyclerViewAmPm;

    /**
     * ArrayList of Am and Pm
     */
    private ArrayList<String> mArrayListAmPm;

    /**
     * ArrayList o store minutes values
     */
    private ArrayList<String> mArrayListMinute;

    /**
     * ArrayList o store hour values
     */
    private ArrayList<String> mArrayListHour;

    /**
     * Instance to identify time format
     */
    private boolean mIs24HourFormat;

    /**
     * Constructor
     */
    public TimeSelector(Context context) {
        super(context);
        initialize(context);
    }

    /**
     * Constructor
     */
    public TimeSelector(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    /**
     * Constructor
     */
    public TimeSelector(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize(context);
    }

    /**
     * Constructor
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public TimeSelector(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initialize(context);
    }

    /**
     * @brief Method to set time change listener
     */
    public void setTimeSelectedListener(OnTimeSelectedListener timeSelectedListener) {
        this.mOnTimeSelectedListener = timeSelectedListener;
        // passing the current time
        setSelectedTime();
    }

    /**
     * @param context : context
     * @brief Method to initialize views
     */
    private void initialize(Context context) {
        mContext = context;
        LayoutInflater mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mView = mInflater.inflate(R.layout.time_selector, null);
        mIs24HourFormat = DateFormat.is24HourFormat(mContext);
        mDecimalFormatter = new DecimalFormat("00");
        mArrayListAmPm = new ArrayList<>();
        mTextViewMinuteSeparator = mView.findViewById(R.id.tv_min_separator);
        mRecyclerViewHour = mView.findViewById(R.id.rv_hour);
        mRecyclerViewMinute = mView.findViewById(R.id.rv_minute);
        mRecyclerViewAmPm = mView.findViewById(R.id.rv_ampm);

        mTextViewMinuteSeparator.setText(FotaHmiConstants.TIME_SELECTOR_SEPARATOR);
        loadTimeValues();


        final LinearLayoutManager layoutManagerHour = new LinearLayoutManager(
                mContext,
                LinearLayoutManager.VERTICAL,
                false);

        final LinearLayoutManager layoutManagerMinute = new LinearLayoutManager(
                mContext,
                LinearLayoutManager.VERTICAL,
                false);
        final LinearLayoutManager layoutManagerAmPm = new LinearLayoutManager(
                mContext,
                LinearLayoutManager.VERTICAL,
                false);


        final LinearSnapHelper snapHelperHour = new LinearSnapHelper();
        final LinearSnapHelper snapHelperMinute = new LinearSnapHelper();
        final LinearSnapHelper snapHelperAmPm = new LinearSnapHelper();

        // Attaching SnapHelper to recyclerView.
        snapHelperHour.attachToRecyclerView(mRecyclerViewHour);
        snapHelperMinute.attachToRecyclerView(mRecyclerViewMinute);
        snapHelperAmPm.attachToRecyclerView(mRecyclerViewAmPm);

        // Setting layout manager to recyclerView.
        mRecyclerViewHour.setLayoutManager(layoutManagerHour);
        mRecyclerViewMinute.setLayoutManager(layoutManagerMinute);
        mRecyclerViewAmPm.setLayoutManager(layoutManagerAmPm);


        mRecyclerViewHour.setOnFlingListener(snapHelperHour);
        mRecyclerViewMinute.setOnFlingListener(snapHelperMinute);
        mRecyclerViewAmPm.setOnFlingListener(snapHelperAmPm);

        TimeSelectorRecycleViewAdapter adapterHour = new TimeSelectorRecycleViewAdapter(mContext, mArrayListHour);
        TimeSelectorRecycleViewAdapter adapterMinute = new TimeSelectorRecycleViewAdapter(mContext, mArrayListMinute);
        TimeSelectorRecycleViewAdapter adapterAmPm = new TimeSelectorRecycleViewAdapter(mContext, mArrayListAmPm);


        // Setting adapter to recyclerView.
        mRecyclerViewHour.setAdapter(adapterHour);
        mRecyclerViewMinute.setAdapter(adapterMinute);
        mRecyclerViewAmPm.setAdapter(adapterAmPm);

        mRecyclerViewAmPm.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_IDLE) {
                    View centerView = snapHelperAmPm.findSnapView(layoutManagerAmPm);

                    mPosAmPm = layoutManagerAmPm.getPosition(centerView);
                    mAmOrPm = mArrayListAmPm.get(mPosAmPm);
                    setSelectedTime();
                }
            }
        });

        mFirstVisibleInListViewMinute = layoutManagerMinute.findFirstVisibleItemPosition();
        mRecyclerViewMinute.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_IDLE) {
                    View centerView = snapHelperMinute.findSnapView(layoutManagerMinute);
                    // Getting position of the center/snapped item.
                    int currentFirstVisible = layoutManagerMinute.findFirstVisibleItemPosition();
                    if (currentFirstVisible > mFirstVisibleInListViewMinute) {
                        mMinuteScrollUp = true;
                        mMinuteScrollDown = false;
                    } else {
                        mMinuteScrollDown = true;
                        mMinuteScrollUp = false;
                    }
                    mFirstVisibleInListViewMinute = currentFirstVisible;
                    mPosMinute = layoutManagerMinute.getPosition(centerView);
                    scrollToMinute(mPosMinute);
                }
            }
        });


        mFirstVisibleInListViewHour = layoutManagerHour.findFirstVisibleItemPosition();
        // Listening to scroll events on RecyclerView.
        mRecyclerViewHour.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == AbsListView.OnScrollListener.SCROLL_STATE_IDLE) {
                    View centerView = snapHelperHour.findSnapView(layoutManagerHour);

                    // Getting position of the center/snapped item.
                    int currentFirstVisible = layoutManagerHour.findFirstVisibleItemPosition();
                    if (currentFirstVisible > mFirstVisibleInListViewHour) {
                        mHourScrollUp = true;
                        mHourScrollDown = false;
                    } else {
                        mHourScrollDown = true;
                        mHourScrollUp = false;
                    }
                    mFirstVisibleInListViewHour = currentFirstVisible;
                    mPositionHour = layoutManagerHour.getPosition(centerView);
                    scrollToHour(mPositionHour);

                }
            }
        });

        setDefaultTime();

        ImageView ivChangeAmPmPlus = mView.findViewById(R.id.iv_increase_am_pm);
        ImageView ivChangeAmPmMinus = mView.findViewById(R.id.iv_decrease_am_pm);
        View qvTopAmpm = mView.findViewById(R.id.qv_increase_am_pm_view);
        View qvSepAmpm = mView.findViewById(R.id.qv_ampm_sep_qview);
        View qvAmpmView = mView.findViewById(R.id.ampm_vw_lft);
        View qvSepBtmAmpm = mView.findViewById(R.id.ampm_btmsep_qview);
        View qvBtmAmpm = mView.findViewById(R.id.qv_decrease_am_pm);

        RelativeLayout rAmpmTop = mView.findViewById(R.id.am_pm_top);
        RelativeLayout rAmpmBtm = mView.findViewById(R.id.am_pm_btm);


        ivChangeAmPmMinus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                TraceLog.entryLog();
                sLogUtility.info(FotaHmiLogIds.FOTA_TIMESELECTOR_CHANGE_AM_PM_MINUS,
                        "mPosAmPm: " + mAmOrPm + ", mAmOrPm: " + mAmOrPm);
                if (mAmOrPm.equals("AM")) {
                    mPosAmPm = 1;
                    mAmOrPm = mArrayListAmPm.get(mPosAmPm);
                } else {
                    mPosAmPm = 0;
                    mAmOrPm = mArrayListAmPm.get(mPosAmPm);
                }
                mRecyclerViewAmPm.scrollToPosition(mPosAmPm);
                setSelectedTime();
                TraceLog.exitLog();
            }
        });

        ivChangeAmPmPlus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                TraceLog.entryLog();
                sLogUtility.info(FotaHmiLogIds.FOTA_TIMESELECTOR_CHANGE_AM_PM_PLUS,
                        "mPosAmPm: " + mAmOrPm + ", mAmOrPm: " + mAmOrPm);
                if (mAmOrPm.equals("PM")) {
                    mPosAmPm = 0;
                    mAmOrPm = mArrayListAmPm.get(mPosAmPm);
                } else {
                    mPosAmPm = 1;
                    mAmOrPm = mArrayListAmPm.get(mPosAmPm);
                }
                mRecyclerViewAmPm.scrollToPosition(mPosAmPm);
                setSelectedTime();
                TraceLog.entryLog();
            }
        });

        addHourIncreaseButtonHandler();
        addHourDecreaseButtonHandler();
        addMinuteIncreaseButtonHandler();
        addMinuteDecreaseButtonHandler();

        if (mIs24HourFormat) {
            mRecyclerViewAmPm.setVisibility(View.GONE);
            ivChangeAmPmMinus.setVisibility(View.GONE);
            ivChangeAmPmPlus.setVisibility(View.GONE);
            qvTopAmpm.setVisibility(View.GONE);
            qvSepAmpm.setVisibility(View.GONE);
            qvAmpmView.setVisibility(View.GONE);
            qvSepBtmAmpm.setVisibility(View.GONE);
            qvBtmAmpm.setVisibility(View.GONE);
            rAmpmTop.setVisibility(View.GONE);
            rAmpmBtm.setVisibility(View.GONE);
        }
        removeAllViews();
        addView(mView);

    }

    /**
     * @brief : Method to scroll to first or last position of recycle view
     * @param mPosMinute : recycle view position
     */
    private void scrollToMinute(int mPosMinute) {
        mMinute = Integer.parseInt(mArrayListMinute.get(mPosMinute));
        setSelectedTime();
    }

    /**
     * @brief : Method to scroll to first or last position of recycle view
     * @param mPositionHour : recycle view position
     */
    private void scrollToHour(int mPositionHour) {
        mHour = Integer.parseInt(mArrayListHour.get(mPositionHour));
        setSelectedTime();
    }

    /**
     * @brief : Method to update AM/PM
     */
    private void updateAmPm() {
        if (mIs24HourFormat && mPositionHour > (mArrayListHour.size() / 2) - 1) {
            mRecyclerViewAmPm.getLayoutManager().scrollToPosition(PM);
            mAmOrPm = mArrayListAmPm.get(PM);
        } else {
            mRecyclerViewAmPm.getLayoutManager().scrollToPosition(AM);
            mAmOrPm = mArrayListAmPm.get(AM);
        }
    }

    /**
     * @brief : Method to load the time values to array list
     */
    private void loadTimeValues() {

        int hourLimit;
        if (mIs24HourFormat) {
            hourLimit = HOUR_MAX_LIMIT_24;
        } else {
            hourLimit = HOUR_MAX_LIMIT_12;
        }

        mArrayListMinute = new ArrayList<>();
        for (int i = MINUTE_MINIMUM_LIMIT; i < MINUTE_MAX_LIMIT; i++) {
            mArrayListMinute.add(String.valueOf(mDecimalFormatter.format(i)));
        }

        mArrayListHour = new ArrayList<>();
        if (mIs24HourFormat) {
            for (int i = HOURS_MINIMUM_LIMIT_24; i < hourLimit + 1; i++) {
                mArrayListHour.add(String.valueOf(mDecimalFormatter.format(i)));
            }
        } else {
            for (int i = HOURS_MINIMUM_LIMIT_12; i < hourLimit + 1; i++) {
                mArrayListHour.add(String.valueOf(mDecimalFormatter.format(i)));
                mArrayListAmPm.add("AM");
                mArrayListAmPm.add("PM");
            }

        }
    }

    /**
     * @brief Method to the current system time
     */
    private void setDefaultTime() {
        final Calendar calendar = Calendar.getInstance();
        mHour = calendar.get(Calendar.HOUR);
        if (mIs24HourFormat) {
            mHour = calendar.get(Calendar.HOUR_OF_DAY);
        } else {
            mHour = calendar.get(Calendar.HOUR);
            if (mHour == INDEX_ZERO) {
                mHour = HOUR_MAX_LIMIT_12;
            }
        }
        TraceLog.log(Log.INFO, FotaHmiConstants.TAG, "Calendar Hour" + mHour);
        for (int i = INDEX_ZERO; i < mArrayListHour.size(); i++) {
            if (Integer.parseInt(mArrayListHour.get(i)) == mHour) {
                mPositionHour = i;
                mRecyclerViewHour.scrollToPosition(mPositionHour);
            }
        }
        mMinute = calendar.get(Calendar.MINUTE);
        for (int i = INDEX_ZERO; i < mArrayListMinute.size(); i++) {
            if (Integer.parseInt(mArrayListMinute.get(i)) == mMinute) {
                mPosMinute = i;
                mRecyclerViewMinute.scrollToPosition(mPosMinute);
            }
        }
        int amPm = calendar.get(Calendar.AM_PM);
        mAmOrPm = (amPm == Calendar.AM) ? "AM" : "PM";
        for (int i = INDEX_ZERO; i < mArrayListAmPm.size(); i++) {
            if (mArrayListAmPm.get(i) == mAmOrPm) {
                mPosAmPm = i;
                mRecyclerViewAmPm.scrollToPosition(mPosAmPm);
            }
        }

    }

    /**
     * @brief Method to handle the minute decrease button
     */
    @SuppressLint("ClickableViewAccessibility")
    private void addMinuteDecreaseButtonHandler() {
        ImageView imageView = mView.findViewById(R.id.iv_min_decrease);
        imageView.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (mMinuteDecreaseAction == null) {
                    mMinuteDecreaseAction = new Runnable() {
                        @Override
                        public void run() {
                            if (mPosMinute == MINUTE_MINIMUM_LIMIT) {
                                mPosMinute = mArrayListMinute.size() - 1;
                            } else {
                                mPosMinute--;
                            }
                            mRecyclerViewMinute.scrollToPosition(mPosMinute);
                            mMinute = Integer.parseInt(mArrayListMinute.get(mPosMinute));
                            setSelectedTime();
                            mHandlerInstance.postDelayed(this, 200);
                        }
                    };
                }
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mTouchedId = view.getId();
                        mTouchTime = System.currentTimeMillis();
                        mTouched = true;
                        mHandlerInstance.postDelayed(mMinuteDecreaseAction, 500);
                        view.setPressed(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        if (mTouched) {
                            long releaseTime = System.currentTimeMillis();
                            long duration = releaseTime - mTouchTime;
                            if (duration < 500) {
                                if (mPosMinute == MINUTE_MINIMUM_LIMIT) {
                                    mPosMinute = mArrayListMinute.size() - 1;
                                } else {
                                    mPosMinute--;
                                }
                                mRecyclerViewMinute.scrollToPosition(mPosMinute);
                                mMinute = Integer.parseInt(mArrayListMinute.get(mPosMinute));
                                setSelectedTime();
                            }
                        }
                        if (mHandlerInstance != null) {
                            mHandlerInstance.removeCallbacks(mMinuteDecreaseAction);
                        }
                        mTouched = false;
                        break;
                    default:
                        break;

                }
                return true;
            }
        });
    }

    /**
     * @brief Method to handle the minute increase button
     */
    @SuppressLint("ClickableViewAccessibility")
    private void addMinuteIncreaseButtonHandler() {
        ImageView imageView = mView.findViewById(R.id.iv_min_increase);
        imageView.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (mMinuteIncreaseAction == null) {
                    mMinuteIncreaseAction = new Runnable() {
                        @Override
                        public void run() {
                            if (mPosMinute == mArrayListMinute.size() - 1) {
                                mPosMinute = MINUTE_MINIMUM_LIMIT;
                            } else {
                                mPosMinute++;
                            }
                            mRecyclerViewMinute.scrollToPosition(mPosMinute);
                            mMinute = Integer.parseInt(mArrayListMinute.get(mPosMinute));
                            setSelectedTime();
                            mHandlerInstance.postDelayed(this, 200);
                        }
                    };
                }
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mTouchedId = view.getId();
                        mTouchTime = System.currentTimeMillis();
                        mTouched = true;
                        mHandlerInstance.postDelayed(mMinuteIncreaseAction, 500);
                        view.setPressed(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        if (mTouched) {
                            long releaseTime = System.currentTimeMillis();
                            long duration = releaseTime - mTouchTime;
                            if (duration < 500) {
                                if (mPosMinute == mArrayListMinute.size() - 1) {
                                    mPosMinute = MINUTE_MINIMUM_LIMIT;
                                } else {
                                    mPosMinute++;
                                }
                                mRecyclerViewMinute.scrollToPosition(mPosMinute);
                                mMinute = Integer.parseInt(mArrayListMinute.get(mPosMinute));
                                setSelectedTime();
                            }
                        }
                        if (mHandlerInstance != null) {
                            mHandlerInstance.removeCallbacks(mMinuteIncreaseAction);
                        }
                        mTouched = false;
                        break;
                    default:
                        break;

                }
                return true;
            }
        });
    }

    /**
     * @brief Method to set he selected time and notify the user
     */
    private void setSelectedTime() {
        SimpleDateFormat simpleDateFormat;
        Date date;
        TraceLog.log(Log.INFO, FotaHmiConstants.TAG + " Current time format ", " " + mIs24HourFormat);
        if (mIs24HourFormat) {
            simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.US);
            try {
                date = simpleDateFormat.parse(mHour + ":" + mMinute);
                mTime = simpleDateFormat.format(date);
                TraceLog.log(Log.INFO, FotaHmiConstants.TAG + " Current time after formatting to 24: ", " " + mTime);
            } catch (ParseException e) {
                TraceLog.log(FotaHmiConstants.TAG, e.toString());
            }
        } else {
            simpleDateFormat = new SimpleDateFormat("hh:mm aa", Locale.US);
            try {
                date = simpleDateFormat.parse(mHour + ":" + mMinute + " " + mAmOrPm);
                mTime = simpleDateFormat.format(date);
                TraceLog.log(Log.INFO, FotaHmiConstants.TAG + " Current time after formatting to 12: ", " " + mTime);
            } catch (ParseException e) {
                TraceLog.log(FotaHmiConstants.TAG, e.toString());
            }
        }
        if (mOnTimeSelectedListener != null) {
            mOnTimeSelectedListener.onTimeSelected(mTime);
        }
    }


    /**
     * @brief Method to handle the hour decrease button
     */
    @SuppressLint("ClickableViewAccessibility")
    private void addHourDecreaseButtonHandler() {
        ImageView imageView = mView.findViewById(R.id.iv_hour_decrease);
        imageView.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (mHourDecreaseAction == null) {
                    mHourDecreaseAction = new Runnable() {
                        @Override
                        public void run() {
                            if (mPositionHour == MINUTE_MINIMUM_LIMIT) {
                                mPositionHour = mArrayListHour.size() - 1;
                            } else {
                                mPositionHour--;
                            }
                            mRecyclerViewHour.scrollToPosition(mPositionHour);
                            mHour = Integer.parseInt(mArrayListHour.get(mPositionHour));
                            setSelectedTime();
                            mHandlerInstance.postDelayed(this, 200);
                        }
                    };
                }
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mTouchedId = view.getId();
                        mTouchTime = System.currentTimeMillis();
                        mTouched = true;
                        mHandlerInstance.postDelayed(mHourDecreaseAction, 500);
                        view.setPressed(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        if (mTouched) {
                            long releaseTime = System.currentTimeMillis();
                            long duration = releaseTime - mTouchTime;
                            if (duration < 500) {
                                if (mPositionHour == MINUTE_MINIMUM_LIMIT) {
                                    mPositionHour = mArrayListHour.size() - 1;
                                } else {
                                    mPositionHour--;
                                }
                                mRecyclerViewHour.scrollToPosition(mPositionHour);
                                mHour = Integer.parseInt(mArrayListHour.get(mPositionHour));
                                setSelectedTime();
                            }
                        }
                        if (mHandlerInstance != null) {
                            mHandlerInstance.removeCallbacks(mHourDecreaseAction);
                        }
                        mTouched = false;
                        break;
                    default:
                        break;
                }
                return true;
            }
        });
    }

    /**
     * @brief Method to handle the hour increase button
     */
    @SuppressLint("ClickableViewAccessibility")
    private void addHourIncreaseButtonHandler() {
        ImageView imageView = mView.findViewById(R.id.iv_hour_increase);
        imageView.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (mHourIncreaseAction == null) {
                    mHourIncreaseAction = new Runnable() {
                        @Override
                        public void run() {
                            if (mPositionHour == mArrayListHour.size() - 1) {
                                mPositionHour = MINUTE_MINIMUM_LIMIT;
                            } else {
                                mPositionHour++;
                            }
                            mRecyclerViewHour.scrollToPosition(mPositionHour);
                            mHour = Integer.parseInt(mArrayListHour.get(mPositionHour));
                            setSelectedTime();
                            mHandlerInstance.postDelayed(this, 200);
                        }
                    };
                }
                switch (motionEvent.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        mTouchedId = view.getId();
                        mTouchTime = System.currentTimeMillis();
                        mTouched = true;
                        mHandlerInstance.postDelayed(mHourIncreaseAction, 500);
                        view.setPressed(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        if (mTouched) {
                            long releaseTime = System.currentTimeMillis();
                            long duration = releaseTime - mTouchTime;
                            if (duration < 500) {
                                if (mPositionHour == mArrayListHour.size() - 1) {
                                    mPositionHour = MINUTE_MINIMUM_LIMIT;
                                } else {
                                    mPositionHour++;
                                }
                                mRecyclerViewHour.scrollToPosition(mPositionHour);
                                mHour = Integer.parseInt(mArrayListHour.get(mPositionHour));
                                setSelectedTime();
                            }
                        }
                        if (mHandlerInstance != null) {
                            mHandlerInstance.removeCallbacks(mHourIncreaseAction);
                        }
                        mTouched = false;
                        break;
                    default:
                        break;
                }
                return true;
            }
        });
    }

    /**
     * @brief : Interface to communicate time selection change
     */
    public interface OnTimeSelectedListener {

        /**
         * This interface method is used to save time values in
         * {@link com.mitsubishielectric.ahu.app.fotahmi.presentation.view.TimePickerActivity}
         * @param time -> Hours selected in Time Picker
         */

        void onTimeSelected(String time);

        //void setTimeDetails(int hour, int minute, String amOrPm);
    }
}
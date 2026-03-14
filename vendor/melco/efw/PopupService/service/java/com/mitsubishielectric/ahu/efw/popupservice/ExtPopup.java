/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.popupservice;

import android.graphics.Color;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.ProgressBar;
import android.widget.RemoteViews;
import android.widget.SeekBar;
import android.widget.TextView;
import android.graphics.Rect;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupSeekBar;
import com.mitsubishielectric.ahu.efw.popupservice.utils.Logger;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;

import java.lang.RuntimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Ext popup.
 */
public class ExtPopup {

    /**
     * TAG for debug message.
     */
    private static final String TAG = Configuration.IS_SAME_TAG ? Configuration.TAG : "ExtPopup";

    /**
     * This popup's Remote view.
     */
    protected View mPopupRemoteView;

    /**
     * This popup's view.
     */
    protected View mView;

    /**
     * This popup's listener.
     */
    protected PopupListener mPopupListener;

    /**
     * Popup listener interface.
     */
    protected interface PopupListener {

        void onTimeout(int receiptNumber);

        void onMinDispTimeout();

        void onLayout(int x, int y, int width, int height);

        void onTotalLayout(int x, int y, int width, int height);

        void setWindowBackground(int windowBackground);

        void onTouchOutside();
    }

    /**
     * Context.
     */
    protected Context mContext;

    protected boolean mUserOperation;

    private int[] mOperationEnabledParts;

    private boolean mIsUserOperation;

    private int mReceiptNumber;

    private Rect prevRect = null;

    private IPopupNotificationListener mListener;

    private boolean mUpdateRequest;

    private int mWindowBackground = PopupConstants.WINDOW_BACKGROUND_NONE;

    class PopupListAdapter extends ArrayAdapter<Object> {

        public PopupListAdapter(int resourceId, List<Object> list) {
            super(mContext, resourceId, list);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (mListener != null) {
                try {
                    PopupListItemViewInfo ret = mListener.onListViewGetView(position, mReceiptNumber, parent.getId());
                    if (ret != null) {
                        View view = ret.getView().apply(mContext, null);
                        if (view != null) {
                            setListViewItemEnabled(view, parent.isEnabled());
                            return view;
                        }
                    }
                } catch (RemoteException | RemoteViews.ActionException e) {
                    e.printStackTrace();
                }
            }
            return super.getView(position, convertView, parent);
        }
    }

    /**
     * Constructor.
     *
     * @param context Context.
     * @throws NullPointerException If context is null.
     */
    public ExtPopup(Context context) {
        if (context == null) {
            throw new NullPointerException();
        }
        mContext = context;
    }

    /**
     * Get view.
     *
     * @return Popup's view.
     */
    public View getView() {
        return mView;
    }

    public void setPopupListener(PopupListener popupListener) {
        mPopupListener = popupListener;
    }

    /**
     * Build popup.
     *
     * @param reqInfo       reqInfo
     * @param receiptNumber receiptNumber
     * @param listener      listener
     */
    public void build(ExtPopupReqInfo reqInfo, int receiptNumber,
                      IPopupNotificationListener listener) throws RuntimeException {
        if (reqInfo == null) {
            return;
        }
        if (reqInfo.getContent() == null) {
            return;
        }
        mPopupRemoteView = reqInfo.getContent().apply(mContext, null);
        if (mPopupRemoteView == null) {
            return;
        }
        if (reqInfo.getConsumeOutsideTouches()) {
            mView = View.inflate(mContext, R.layout.popup_layout, null);
            RelativeLayout relParentView = mView.findViewById(R.id.relParentView);
            if (reqInfo.getShade()) {
                mWindowBackground = PopupConstants.WINDOW_BACKGROUND_SHADE;
            } else {
                relParentView.setBackgroundColor(mContext.getResources().getColor(
                        R.color.popup_background_transparent));
                mWindowBackground = PopupConstants.WINDOW_BACKGROUND_TRANSPARENT;
            }
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            Point position = reqInfo.getDisplayPosition();
            if (position != null) {
                params.leftMargin = position.x;
                params.topMargin = position.y;
            } else
                params.addRule(RelativeLayout.CENTER_IN_PARENT, RelativeLayout.TRUE);

            relParentView.addView(mPopupRemoteView, params);
        } else {
            mView = mPopupRemoteView;
            mWindowBackground = PopupConstants.WINDOW_BACKGROUND_NONE;
        }

        prevRect = null;
        //Additional Logs
        try {
            // logdogCyclic start
            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_PS_PADDING_APPLY)
                            .put(mView.getPaddingLeft())
                            .put(mView.getPaddingTop())
                            .put(mView.getPaddingRight())
                            .put(mView.getPaddingBottom())
                            .put(receiptNumber)
                            .make(), LogdogConstants.LOG_LEVEL_INFO);
            // logdogCyclic end
            ViewGroup.MarginLayoutParams lp1 = (ViewGroup.MarginLayoutParams) mView.getLayoutParams();
            if (lp1 != null) {
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_MARGIN_APPLY)
                                .put(lp1.leftMargin)
                                .put(lp1.topMargin)
                                .put(lp1.rightMargin)
                                .put(lp1.bottomMargin)
                                .put(receiptNumber)
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
            } else {
                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_PS_MARGIN_APPLY)
                                .put(999999)
                                .put(999999)
                                .put(999999)
                                .put(999999)
                                .put(receiptNumber)
                                .make(), LogdogConstants.LOG_LEVEL_INFO);
            }
        }
        catch (Exception e){
            Logger.d(TAG, "build got exception "+e.toString());
        }
        //Additional Logs end here
        mReceiptNumber = receiptNumber;
        mListener = listener;

        setupListView(reqInfo.getListInfo());
        setupSeekBar(reqInfo.getSeekBarInfo());

        setUserOperation(reqInfo.getUserOperation());
        setupLayoutListener();

        setDisplayStrings(reqInfo.getDisplayStrings());
        setDisplayImages(reqInfo.getDisplayImages());
        setDisplayBackgroundImages(reqInfo.getDisplayBackgroundImages());
        setProgress(reqInfo.getProgress());
        setTextColors(reqInfo.getTextColor());
        setVisibilityInfos(reqInfo.getVisibility());

        mOperationEnabledParts = reqInfo.getOperationEnabledParts();
        if (reqInfo.isSetOperationEnabled()) {
            setOperationEnabled(reqInfo.getOperationEnabled());
        }
        if (reqInfo.getCanceledOnTouchOutside()) {
            mView.setEnabled(true);
        }

        if (reqInfo.getConsumeOutsideTouches()) {
            if (reqInfo.getCanceledOnTouchOutside()) {
                mView.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        Logger.d(TAG, "touch background region");
                        if (mPopupListener != null) {
                            mPopupListener.onTouchOutside();
                        }
                        return true;
                    }
                });
                mPopupRemoteView.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        return true;
                    }
                });
            }
        } else {
            mView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getActionMasked() == MotionEvent.ACTION_OUTSIDE) {
                        Logger.d(TAG, "touch outside");
                        if (mPopupListener != null) {
                            mPopupListener.onTouchOutside();
                        }
                    }
                    return true;
                }
            });
        }
    }

    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener =
            new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (mView != null && mPopupListener != null) {
                        int[] location = new int[2];
                        int[] remoteViewLocation = new int[2];
                        mView.getLocationOnScreen(location);
                        final int receiptNumber = mReceiptNumber;
                        //Additional Logs
                        try {
                                    Rect currRect = new Rect(location[0], location[1],  location[0] +  mView.getWidth(), location[1] + mView.getHeight());
                                    if((prevRect == null) || (!prevRect.equals(currRect))) {
                                        // logdogCyclic start
                                        LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                                new LogdogCyclicData(LogConstants.LOGID_PS_PADDING_ONLAYOUT)
                                                        .put(mView.getPaddingLeft())
                                                        .put(mView.getPaddingTop())
                                                        .put(mView.getPaddingRight())
                                                        .put(mView.getPaddingBottom())
                                                        .put(receiptNumber)
                                                        .make(), LogdogConstants.LOG_LEVEL_INFO);
                                        // logdogCyclic end
                                        try {
                                            ViewGroup.MarginLayoutParams lp1 = (ViewGroup.MarginLayoutParams) mView.getLayoutParams();
                                            if (lp1 != null) {
                                                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                                        new LogdogCyclicData(LogConstants.LOGID_PS_MARGIN_ONLAYOUT)
                                                                .put(lp1.leftMargin)
                                                                .put(lp1.topMargin)
                                                                .put(lp1.rightMargin)
                                                                .put(lp1.bottomMargin)
                                                                .put(receiptNumber)
                                                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                                            } else {
                                                LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                                        new LogdogCyclicData(LogConstants.LOGID_PS_MARGIN_ONLAYOUT)
                                                                .put(999999)
                                                                .put(999999)
                                                                .put(999999)
                                                                .put(999999)
                                                                .put(receiptNumber)
                                                                .make(), LogdogConstants.LOG_LEVEL_INFO);
                                            }
                                        } catch (Exception e) {
                                            LogdogCyclic.getInstance(LogConstants.POPS_FID).write(
                                                    new LogdogCyclicData(LogConstants.LOGID_PS_MARGIN_ONLAYOUT)
                                                            .put(999999)
                                                            .put(999999)
                                                            .put(999999)
                                                            .put(999999)
                                                            .put(receiptNumber)
                                                            .make(), LogdogConstants.LOG_LEVEL_INFO);
                                        }
                                    }
                                    prevRect = currRect;
                         }
                        catch (Exception e){
                               Logger.d(TAG, "OnGlobalLayout got exception "+e.toString());
                        }
                        //Additional Logs end here
                        mPopupRemoteView.getLocationOnScreen(remoteViewLocation);
                        mPopupListener.setWindowBackground(mWindowBackground);
                        mPopupListener.onTotalLayout(location[0], location[1],
                                mView.getWidth(), mView.getHeight());
                        mPopupListener.onLayout(remoteViewLocation[0], remoteViewLocation[1],
                                mPopupRemoteView.getWidth(), mPopupRemoteView.getHeight());
                    }
                }
            };

    public void setupLayoutListener() {
        if (mView != null) {
            mView.getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);
        }
    }

    // DisplayTime handler
    final Handler mHandler = new Handler();
    final Runnable mRunnable = () -> {
        synchronized (ExtPopup.this) {
            Logger.d(TAG, "tiemout");
            mIsTimerWorking = false;
            if (mPopupListener != null) {
                mPopupListener.onTimeout(mReceiptNumber);
            }
        }
    };

    private boolean mIsTimerWorking;

    /**
     * Timer start.
     *
     * @param msec Timeout time. (msec)
     */
    public synchronized void startTimer(int msec) {
        Logger.d(TAG, "startTimer msec:" + msec);
        mHandler.postDelayed(mRunnable, msec);
        mIsTimerWorking = true;
    }

    /**
     * Timer stop.
     */
    public synchronized void stopTimer() {
        Logger.d(TAG, "stopTimer");
        if (mIsTimerWorking) {
            mHandler.removeCallbacks(mRunnable);
        }
    }

    // MinimumDisplayTime handler
    final Handler mMinDispTimeHandler = new Handler();
    final Runnable mMinDispTimeRunnable = () -> {
        synchronized (ExtPopup.this) {
            Logger.d(TAG, "Minimum display timer tiemout");
            mIsMinDispTimerWorking = false;
            if (mPopupListener != null) {
                mPopupListener.onMinDispTimeout();
            }
        }
    };

    private boolean mIsMinDispTimerWorking;

    /**
     * Minimum Display Timer start.
     *
     * @param msec Timeout time. (msec)
     */
    public synchronized void startMinDispTimer(int msec) {
        Logger.d(TAG, "startMinDispTimer msec:" + msec);
        mMinDispTimeHandler.postDelayed(mMinDispTimeRunnable, msec);
        mIsMinDispTimerWorking = true;
    }

    /**
     * Minimuｍ Display Timer stop.
     */
    public synchronized void stopMinDispTimer() {
        Logger.d(TAG, "stopMinDispTimer");
        if (mIsMinDispTimerWorking) {
            mMinDispTimeHandler.removeCallbacks(mMinDispTimeRunnable);
        }
    }

    private void setupListView(Bundle listInfo) {
        if (listInfo == null) {
            return; // ListView none
        }
        Set<String> keys = listInfo.keySet();
        if ((keys != null) && (!keys.isEmpty())) {
            String key = keys.iterator().next();
            int resourceId = Integer.parseInt(key);
            int listCount = listInfo.getInt(key);
            ArrayList data = new ArrayList<>();
            for (int i = 0; i < listCount; i++) {
                data.add("");   //dummy
            }
            PopupListAdapter listAdapter = new PopupListAdapter(R.layout.list, data);
            ListView listView = (ListView)mView.findViewById(resourceId);
            listView.setAdapter(listAdapter);
        }
    }

    private void setupSeekBar(int[] resourceId) {
        if (resourceId == null) {
            return; // SeekBar none
        }
        if (resourceId.length == 0) {
            return; // SeekBar none
        }
        for (int id : resourceId) {
            PopupSeekBar seekBar = (PopupSeekBar)mView.findViewById(id);
            seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                        int progress, boolean fromUser) {
                        if (mListener != null) {
                            try {
                                mListener.onSeekBarProgressChanged(progress, mReceiptNumber, seekBar.getId());
                            } catch (RemoteException e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                        // Do nothing
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        // Do nothing
                    }
                }
            );
        }
    }

    /**
     * Update popup.
     *
     * @param reqInfo reqInfo
     */
    public void update(ExtPopupReqInfo reqInfo) {
        mUpdateRequest = true;
        setDisplayStrings(reqInfo.getDisplayStrings());
        setDisplayImages(reqInfo.getDisplayImages());
        setDisplayBackgroundImages(reqInfo.getDisplayBackgroundImages());
        setProgress(reqInfo.getProgress());
        setTextColors(reqInfo.getTextColor());
        setVisibilityInfos(reqInfo.getVisibility());

        mOperationEnabledParts = reqInfo.getOperationEnabledParts();
        if (reqInfo.isSetOperationEnabled()) {
            setOperationEnabled(reqInfo.getOperationEnabled());
        }
        if (reqInfo.getCanceledOnTouchOutside()) {
            mView.setEnabled(true);
        }

        mUpdateRequest = false;
    }

    /**
     * Checked.
     *
     * @param resourceId id
     * @return checked.
     */
    public boolean isChecked(int resourceId) {
        boolean isChecked = false;
        if (mView != null) {
            View target = mView.findViewById(resourceId);
            if (target instanceof CompoundButton) {
                return ((CompoundButton)target).isChecked();
            }
        }
        return isChecked;
    }

    private void setDisplayStrings(Bundle displayStrings) {
        if (displayStrings == null || mView == null) {
            return;
        }

        for (final String key : displayStrings.keySet()) {
            View parts = mView.findViewById(Integer.parseInt(key));
            if (parts instanceof TextView) {
                TextView text = (TextView)parts;
                final String str = (String)displayStrings.get(key);
                text.setText(str);
            }
        }
    }

    private void setDisplayImages(Bundle displayImages) {
        if (displayImages == null || mView == null) {
            return;
        }

        for (final String key : displayImages.keySet()) {
            View parts = mView.findViewById(Integer.parseInt(key));
            final Bitmap bitmap = (Bitmap)displayImages.getParcelable(key);
            if (parts instanceof ImageView) {
                ImageView image = (ImageView)parts;
                image.setImageBitmap(bitmap);
            } else if (parts instanceof ViewGroup) {
                parts.setBackground(new BitmapDrawable(bitmap));
            }
        }
    }

    private void setDisplayBackgroundImages(Bundle displayBackgroundImages) {
        if (displayBackgroundImages == null || mView == null) {
            return;
        }

        for (final String key : displayBackgroundImages.keySet()) {
            View parts = mView.findViewById(Integer.parseInt(key));
            final Bitmap bitmap = (Bitmap)displayBackgroundImages.getParcelable(key);
            if (parts instanceof View) {
                parts.setBackground(new BitmapDrawable(bitmap));
            }
        }
    }

    private void setProgress(Bundle progresses) {
        if (progresses == null || mView == null) {
            return;
        }

        for (final String key : progresses.keySet()) {
            View parts = mView.findViewById(Integer.parseInt(key));
            if (parts instanceof ProgressBar) {
                ProgressBar progressBar = (ProgressBar)parts;
                progressBar.setProgress(progresses.getInt(key), true);
            }
        }
    }

    private void setTextColors(Bundle textColors) {
        if (textColors == null || mView == null) {
            return;
        }

        for (final String key : textColors.keySet()) {
            View parts = mView.findViewById(Integer.parseInt(key));
            if (parts instanceof TextView) {
                TextView textView = (TextView)parts;
                textView.setTextColor(textColors.getInt(key));
            }
        }
    }

    private void setVisibilityInfos(Bundle visibilityInfos) {
        if (visibilityInfos == null || mView == null) {
            return;
        }

        for (final String key : visibilityInfos.keySet()) {
            if (key != null) {
                View parts = mView.findViewById(Integer.parseInt(key));
                if (parts instanceof View) {
                    parts.setVisibility(visibilityInfos.getInt(key));
                }
            }
        }
    }

    public void setOperationEnabled(boolean operationEnabled) {
        Logger.d(TAG, "setOperationEnabled operationEnabled : " + operationEnabled);
        if (mOperationEnabledParts == null) {
            // all
            setEnabledView(mView, operationEnabled);
        } else {
            for (int id : mOperationEnabledParts) {
                View view = mView.findViewById(id);
                if (view != null) {
                    view.setEnabled(operationEnabled);
                    if ((mUpdateRequest) && (view instanceof ListView)) {
                        setListViewEnabled((ListView)view, operationEnabled);
                    }
                }
            }
        }
    }

    private void setUserOperation(boolean userOperation) {
        mIsUserOperation = userOperation;
    }

    public boolean isUserOperation() {
        return mIsUserOperation;
    }

    private void setEnabledView(View view, boolean enabled) {
        if (view == null) {
            return;
        }
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setEnabledView(group.getChildAt(i), enabled);
            }
        }
        if ((mUpdateRequest) && (view instanceof ListView)) {
            setListViewEnabled((ListView)view, enabled);
        }
    }

    private void setListViewEnabled(ListView listView, boolean enabled) {
        final int firstListItemPosition = listView.getFirstVisiblePosition();
        final int lastListItemPosition = firstListItemPosition + listView.getChildCount() - 1;

        for (int i = 0; i < listView.getAdapter().getCount(); i++) {
            View view;
            if (i < firstListItemPosition || i > lastListItemPosition) {
                view = listView.getAdapter().getView(i, null, listView);
            } else {
                final int childIndex = i - firstListItemPosition;
                view = listView.getChildAt(childIndex);
            }
            setListViewItemEnabled(view, enabled);
        }
    }

    private void setListViewItemEnabled(View view, boolean enabled) {
        if (view == null) {
            return;
        }
        boolean defaultEnabled;
        if (view.getTag() == null) {
            defaultEnabled = view.isEnabled();
            view.setTag((Boolean)defaultEnabled);
        } else {
            defaultEnabled = (Boolean)view.getTag();
        }
        if (!(!defaultEnabled && enabled)) {
            view.setEnabled(enabled);
            view.setClickable(enabled);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setListViewItemEnabled(group.getChildAt(i), enabled);
            }
        }
    }
}

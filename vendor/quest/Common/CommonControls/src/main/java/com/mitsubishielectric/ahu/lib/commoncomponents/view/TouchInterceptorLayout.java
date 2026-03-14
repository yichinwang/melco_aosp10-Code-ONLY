package com.mitsubishielectric.ahu.lib.commoncomponents.view;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.RemoteViews;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



@RemoteViews.RemoteView
public class TouchInterceptorLayout extends LinearLayout {
    private Context mContext;
    private String mIntentAction = "com.mitsubishielectric.ahu.lib.commoncomponents.view.ACTION_USER_INTERACTION";
    private String mBundleName = "Message";
    private String mBundleValue = "onInterceptTouchEvent";

    public TouchInterceptorLayout(Context context) {
        super(context);
        init(context);
    }

    public TouchInterceptorLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TouchInterceptorLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public TouchInterceptorLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    public void init(Context context) {
        mContext = context;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            try {
                Intent intent = new Intent(mIntentAction);
                intent.setPackage(mContext.getPackageName());
                intent.putExtra(mBundleName, mBundleValue);
                mContext.sendBroadcast(intent);
            } catch (NullPointerException exc) {
                TraceLog.log(Log.WARN, "TouchInterceptorLayout", "Send broadcast exception "
                        + exc.getMessage());
            }
        }
        return false;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }
}

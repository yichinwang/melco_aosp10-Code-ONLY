/**
 * @file       VerticalTextProgress.java
 * @brief      VerticalTextProgress class to provide the progress view.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the vertical progress bar*/
public class VerticalTextProgress extends VerticalProgress {

    /**
     * Instance of paint.
     */
    private Paint mTextPaint;

    /**
     * Instance of zone.
     */
    private int mTempZone;

    /**
     * @breif Default constructor*/
    public VerticalTextProgress(Context context) {
        super(context);
    }

    /**
     * @breif Default constructor*/
    public VerticalTextProgress(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @breif Default constructor*/
    public VerticalTextProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * @breif Default constructor*/
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public VerticalTextProgress(Context context, @Nullable AttributeSet attrs,
                                int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    /**
     * @breif Method to update the zone.
     * @param zone int temp zone.
     */
    public void setTempZone(int zone) {
        this.mTempZone = zone;
    }

    /**
     * @breif Method to update the default thumb given by user.
     * @param bitmap Current thumb bitmap.
     * @param canvas Current canvas.
     */
    @Override
    protected void drawThumb(Bitmap bitmap, Canvas canvas) {
        super.drawThumb(bitmap, canvas);
        int width = bitmap.getWidth() / DEFAULT_DIVIDER;
        double thumbTextX = mCenterWidth / DEFAULT_DIVIDER;
        double thumbTextY =  mThumbPosition.getY() + width;
        drawThumbText(canvas, thumbTextX, thumbTextY);
    }

    /**
     * @breif : Method to draw text in the thumb.
     * @param canvas Current canvas object.
     * @param x Text x position.
     * @param y Text Y position.
     */
    private void drawThumbText(Canvas canvas, double x, double y) {
        float mTextSize = getContext().getResources()
                .getDimension(R.dimen.wl_widget_thumb_text_size);
        if (mTextPaint == null) {
            mTextPaint = new Paint();
            mTextPaint.setColor(Util.getColorResource(getContext(),
                    ResourceConstants.COLOR_DEFAULT));
            mTextPaint.setStyle(Paint.Style.FILL);
            mTextPaint.setTextSize(mTextSize);
        }
        x = x - (mTextSize / DEFAULT_TEXT_DIVIDER);
        String tempText = getRealtedText();

        if (tempText.contains(".")) {
            int txtHalfLength = tempText.length() / DEFAULT_TEXT_DIVIDER;
            x = x - txtHalfLength;
        }

        float drawTextX = (float) x;
        float drawTextY = (float) y;

        canvas.drawText("" + tempText, drawTextX, drawTextY, mTextPaint);
    }

    /**
     * @breif Method to get the related temprecture string.
     * @return Temp value.
     */
    private String getRealtedText() {
        String temperature;
        try {
            temperature = Util.getInstance().getRelatedTemp(mTempZone, mProgress);
            if (temperature.equalsIgnoreCase(ResourceConstants.TEMP_HI)
                    || temperature.equalsIgnoreCase(ResourceConstants.TEMP_LOW)) {
                temperature = Util.getStringResource(getContext(), temperature);
            } else {
                temperature = temperature + Constants.SPACE + Constants.DEGREE_SYMBOL;
            }
        } catch (OutOfRangeException e) {
            temperature = "";
            TraceLog.log(Log.DEBUG, Constants.TAG, e.getMessage());
        }
        return temperature;
    }
}

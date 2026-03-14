/**
 * @file      DirectionBitMaps.java
 * @brief     DirectionBitMaps Contains All Directions BitMap values.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.constants;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.appservice.compassservice.R;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @brief DirectionBitMaps.java: Contains All Directions BitMap values.
 */
public class DirectionBitMaps {

    /**
     * Instance of DirectionBitMaps
     */
    private static DirectionBitMaps sDirectionBitMaps;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of DirectionBitMap HashMap values
     */
    private Map<String, Bitmap> mDirectionBitMap = new LinkedHashMap<>();


    /**
     * Constructor.
     * @param context : Context.
     */
    private DirectionBitMaps(Context context) {
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get DirectionBitMaps instance.
     * @param context : Context.
     * @return Instance of DirectionBitMaps
     */
    public static DirectionBitMaps getInstance(Context context) {

        if (sDirectionBitMaps == null) {
            sDirectionBitMaps = new DirectionBitMaps(context);
        }
        return sDirectionBitMaps;
    }

    /**
     * @brief Method to get Bitmap for respective direction .
     * @param direction : Direction.
     * @return Bitmap
     */
    public Bitmap getBitMap(String direction) {
        entryLog();
        if (!mDirectionBitMap.containsKey(direction)) {
            addAllDirection();
        }
        exitLog();
        return mDirectionBitMap.get(direction);
    }

    /**
     * @brief Method to add all direction bitmaps to HashMap.
     */
    private void addAllDirection() {
        entryLog();

        String key = CompassServiceConstants.DEFAULT_DIR_VAL;
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources
                .R.string.compass_textview_acquiring_signal);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_north);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_north_east);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_east);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_south_east);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_south);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_south_west);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_west);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));

        key = stringFromResourceHandler(hmi.common.resources.R.string.compass_textview_north_west);
        mDirectionBitMap.put(key, getColorBasedBitmap(key));
        exitLog();
    }

    /**
     * @brief Interface to get String from Resource Handler.
     * @param value : Key to get string
     * @return String : Name of the constant
     */
    public String stringFromResourceHandler(int value) {
        entryLog();
        String requestedString = "";
        if (mContext != null) {
            requestedString = mContext.getResources().getString(value);
            if (requestedString == null) {
                requestedString = CompassServiceConstants.DEFAULT_DIR_VAL;
            } else {
                mLogUtility.warn(CompassServiceLogIds.COMPASS_DIRECTION_STRING_RESOURCE_RETURN_VALUE_NULL,
                        "Return String is null for the value " + value);
            }
        } else {
            requestedString = CompassServiceConstants.DEFAULT_DIR_VAL;
        }
        exitLog();
        return requestedString;
    }

    /**
     * @brief Method to get a drawable from Resource Handler.
     * @param resourceImage : Key to get the drawable.
     * @return requestedDrwable : drawable to be returned.
     */
    public Drawable drawableFromResourceHandler(int resourceImage) {
        entryLog();
        Drawable requestedDarwable = null;
        try {
            if (mContext != null) {
                requestedDarwable = mContext.getResources().getDrawable(resourceImage, null);
                mLogUtility.warn(CompassServiceLogIds.COMPASS_DIRECTION_DRAWABLE_RESOURCE_RETURN_VALUE,
                        "requstedDrawable : " + resourceImage);

            }
        } catch (RuntimeException e) {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_DIRECTION_DRAWABLE_RESOURCE_RUNTIME_EXCEPTION,
                    "Runtime exception in drawableFromResourceHandler: " + e);
        }
        exitLog();
        return requestedDarwable;
    }

    /**
     * @brief Method to get bitmap of color based direction
     * @param text : direction value
     * @return Bitmap : bitmap of color based direction
     */
    public Bitmap getColorBasedBitmap(String text) {
        TraceLog.entryLog();
        Bitmap colorBitmap = null;
        try {
            colorBitmap = Bitmap.createBitmap((int) mContext.getResources()
                            .getDimension(R.dimen.bitmap_width),
                    (int) mContext.getResources().getDimension(R.dimen.bitmap_height),
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(colorBitmap);
            Drawable drawable = drawableFromResourceHandler(
                    hmi.common.resources.R.drawable.ic_compass_direction_overlay_statusbar_icon_56);
            drawable.setBounds(0, 0, (int) mContext.getResources()
                            .getDimension(R.dimen.bitmap_width),
                    (int) mContext.getResources().getDimension(R.dimen.bitmap_height));
            drawable.draw(canvas);
            Paint textPaint = new Paint();
            textPaint.setAntiAlias(true);
            textPaint.setTextSize((int) mContext.getResources().getDimension(
                    R.dimen.bitmap_text_size));
            Typeface typeface = mContext.getResources().getFont(hmi.common.resources.R.font.base_bk);
            Typeface bold = Typeface.create(typeface, Typeface.BOLD);
            textPaint.setTypeface(bold);
            textPaint.setColor(mContext.getResources().getColor(
                    hmi.common.resources.R.color.color_status_bar_bt_fg_text_color_1, mContext.getTheme()));
            float measuredTextWidth = textPaint.measureText(text);
            double xOffset = (((double) canvas.getWidth() - measuredTextWidth) / 2);
            double yOffset = (((double) canvas.getHeight() / 2) - (((double) textPaint.descent()
                    + (double) textPaint.ascent()) + ((double) CompassServiceConstants.HEIGHT_ADJUST / 2)));
            canvas.drawText(text, (float) xOffset, (float) yOffset, textPaint);

        } catch (RuntimeException ex) {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_DIRECTION_DRAWABLE_RESOURCE_EXCEPTION,
                    "Exception in getColorBasedBitmap: " + ex);
        }
        TraceLog.exitLog();
        return colorBitmap;
    }

    /**
     * @brief Method to get bitmap of color based direction
     * @param direction : direction value
     * @return Bitmap : bitmap of color based direction
     */
    public Bitmap getExtendedBitMap(String direction) {
        TraceLog.entryLog();
        Bitmap colorBitmap = null;
        try {
            colorBitmap = Bitmap.createBitmap((int) mContext.getResources()
                            .getDimension(R.dimen.bitmap_width),
                    (int) mContext.getResources().getDimension(R.dimen.bitmap_height),
                    Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(colorBitmap);
            Drawable drawable = drawableFromResourceHandler(
                    hmi.common.resources.R.drawable.ic_compass_direction_overlay_56);
            drawable.setBounds(0, 0, (int) mContext.getResources()
                            .getDimension(R.dimen.bitmap_width),
                    (int) mContext.getResources().getDimension(R.dimen.bitmap_height));
            drawable.draw(canvas);
            Paint textPaint = new Paint();
            textPaint.setAntiAlias(true);
            textPaint.setTextSize((int) mContext.getResources().getDimension(
                    R.dimen.bitmap_text_size));
            Typeface typeface = mContext.getResources().getFont(hmi.common.resources.R.font.base_bk);
            Typeface bold = Typeface.create(typeface, Typeface.BOLD);
            textPaint.setTypeface(bold);
            textPaint.setColor(mContext.getResources().getColor(
                    hmi.common.resources.R.color.color_status_bar_app_shortcut_fg_text_color_1, mContext.getTheme()));
            float measuredTextWidth = textPaint.measureText(direction);
            double xOffset = (((double) canvas.getWidth() - measuredTextWidth) / 2);
            double yOffset = (((double) canvas.getHeight() / 2) - (((double) textPaint.descent()
                    + (double) textPaint.ascent()) + ((double) CompassServiceConstants.HEIGHT_ADJUST / 2)));
            canvas.drawText(direction, (float) xOffset, (float) yOffset, textPaint);
        } catch (RuntimeException ex) {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_DIRECTION_DRAWABLE_RESOURCE_EXCEPTION,
                    "Exception in getExtendedBitMap: " + ex);
        }
        TraceLog.exitLog();
        return colorBitmap;
    }

    /**
     * @brief Method to clear and add new directions to Map
     */
    public void clearAndAddNewDirections() {
        TraceLog.entryLog();

        Collection<Bitmap> directionsBitMap = mDirectionBitMap.values();
        for (Bitmap directions : directionsBitMap) {
            if (directions != null && !directions.isRecycled()) {
                directions = null;
            } else {
                mLogUtility.warn(CompassServiceLogIds.COMPASS_DIRECTION_BITMAPS_VALUE_NULL,
                        "Directions bitmap value is null");
            }
        }
        mDirectionBitMap.clear();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create bitmap for drawable
     * @param isAppSelected : status of app state
     * @return iconBitmap : bitmap of drawables
     */
    public Bitmap getBitMapOfDrawable(boolean isAppSelected) {
        Drawable drawable;
        Bitmap iconBitmap = null;
        try {
            String selectedDrawable = "ic_navigation_direction_menubar_icon_selected_";
            String activeDrawable = "ic_navigation_direction_";
            if (isAppSelected) {
                drawable = getDrawableResource(mContext,
                        selectedDrawable + mContext.getResources().getInteger(R.integer.size));
            } else {
                drawable = getDrawableResource(mContext,
                        activeDrawable + mContext.getResources().getInteger(R.integer.size));
            }

            if (drawable != null) {
                iconBitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                        drawable.getIntrinsicHeight() - mContext.getResources()
                                .getInteger(R.integer.height), Bitmap.Config.ARGB_8888);
                Canvas iconcanvas = new Canvas(iconBitmap);
                drawable.setBounds(-1, mContext.getResources().getInteger(R.integer.top_bound),
                        iconcanvas.getWidth(), iconcanvas.getHeight());

                drawable.draw(iconcanvas);
                mLogUtility.info(CompassServiceLogIds.COMPASS_DIRECTION_BITMAPS_OF_TEXT, "icon bitmap:"
                        + iconBitmap + "," + mContext.getResources().getInteger(R.integer.size)
                        + "," + drawable.getIntrinsicWidth() + "," + drawable.getIntrinsicHeight()
                        + "," + iconcanvas.getWidth() + "," + iconcanvas.getHeight());
            } else {
                iconBitmap = null;
            }
        } catch (RuntimeException ex) {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_DIRECTION_DRAWABLE_RESOURCE_EXCEPTION,
                    "Exception in getBitMapOfDrawable: " + ex);
        }

        return iconBitmap;
    }

    /**
     * @brief Method to get bitmap value of text
     * @param direction : direction value
     * @param isAppSelected : status of app state
     * @return textBitmap: bitmap of text
     */
    public Bitmap getBitMapOfString(String direction, boolean isAppSelected) {
        Bitmap textBitmap = null;
        try {
            Paint textPaint = new Paint();
            textPaint.setAntiAlias(true);
            textPaint.setTextSize((int) mContext.getResources().getDimension(
                    hmi.common.resources.R.dimen.text_size_nav_direction));
            textPaint.setTypeface(mContext.getResources().getFont(hmi.common.resources.R.font.base_dm));
            if (isAppSelected) {
                textPaint.setColor(mContext.getResources().getColor(
                        hmi.common.resources.R.color.color_svg_menu_bar_fg_selected, mContext.getTheme()));
            } else {
                textPaint.setColor(mContext.getResources().getColor(
                        hmi.common.resources.R.color.color_svg_default_fg_1_active, mContext.getTheme()));
            }
            float measuredTextWidth = textPaint.measureText(direction);
            textBitmap = Bitmap.createBitmap((int) mContext.getResources()
                            .getDimension(R.dimen.bitmap_dir_text_width),
                    (int) mContext.getResources().getDimension(R.dimen.bitmap_dir_text_height),
                    Bitmap.Config.ARGB_8888);
            Canvas textCanvas = new Canvas(textBitmap);
            double xOffset = (((double) textCanvas.getWidth() - measuredTextWidth) / 2);
            double yOffset = (((double) textCanvas.getHeight() / 2) - (((double) textPaint.descent()
                    + (double) textPaint.ascent()) + ((double) CompassServiceConstants.HEIGHT_ADJUST / 2)));
            textCanvas.drawText(direction, (float) xOffset, (float) yOffset, textPaint);
            mLogUtility.info(CompassServiceLogIds.COMPASS_DIRECTION_BITMAPS_OF_TEXT, "direction & bitmap:"
                    + direction + ", " + textBitmap);
        } catch (RuntimeException ex) {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_DIRECTION_DRAWABLE_RESOURCE_EXCEPTION,
                    "Exception in getBitMapOfString: " + ex);
        }
        return textBitmap;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param drawableName : string resource name
     * @return : String -string value
     */
    public static Drawable getDrawableResource(Context context, String drawableName) {

        Drawable drawableResource = null;
        try {
            if (drawableName != null) {
                int resourceId = context.getResources()
                        .getIdentifier(drawableName, CompassServiceConstants.RESOURSE_TYPE_DRAWABLE,
                                CompassServiceConstants.RES_MGR_PKG_NAME);
                if (resourceId != 0) {
                    drawableResource = context.getResources().getDrawable(resourceId, context.getTheme());
                }
            }
        } catch (RuntimeException ex) {
            TraceLog.log(CompassServiceConstants.TAG, "Exception in getDrawableResource: " + ex);
        }

        return drawableResource;
    }

}

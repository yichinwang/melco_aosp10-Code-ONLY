
package com.mitsubishielectric.ahu.app.engmode;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class EngModeDisplayScreen extends AppCompatActivity {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        setContentView(R.layout.engmode_display_screen);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        ImageView mImageDisplay = findViewById(R.id.image_display);

        int propertyId = getIntent().getIntExtra("propertyId", 0);

        switch (propertyId) {
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_WHITE_RASTER:
                mImageDisplay.setImageDrawable(ContextCompat.getDrawable(this,
                        R.drawable.white_raster));
                break;
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_BLACK_RASTER:
                mImageDisplay.setImageDrawable(ContextCompat.getDrawable(this,
                        R.drawable.black_raster));
                break;
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP:
                mImageDisplay.setImageDrawable(ContextCompat.getDrawable(this,
                        R.drawable.ten_step));
                break;
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_Y_RAMP:
                mImageDisplay.setImageDrawable(ContextCompat.getDrawable(this,
                        R.drawable.y_ramp));
                break;
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_ONE_DOT_OBLIQUE_LINE_AND_SQUARE_LINE:
                mImageDisplay.setImageDrawable(ContextCompat.getDrawable(this,
                        R.drawable.one_dot_oblique));
                break;
            default:
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_DISPLAY_SCREEN_UNKNOWN_PROPERTY_ID);
                break;
        }

        Handler mTimerToCloseScreen = new Handler();

        /**
         * @brief Timer to close the Screen after 5 seconds.
         */
        mTimerToCloseScreen.postDelayed(() -> finish(), EngModeHmiConstants.SCREEN_TEST_TIMEOUT);

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when focus gained in activity to update screen.
     * @param hasFocus : Whether activity has focus.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        TraceLog.entryLog();
        super.onWindowFocusChanged(hasFocus);
        String hasfocus = "Has focus =" + hasFocus;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DISPLAYSCREEN_HAS_FOCUS, hasfocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_DISPLAYSCREEN_NO_FOCUS);
        }
        TraceLog.exitLog();
    }
}

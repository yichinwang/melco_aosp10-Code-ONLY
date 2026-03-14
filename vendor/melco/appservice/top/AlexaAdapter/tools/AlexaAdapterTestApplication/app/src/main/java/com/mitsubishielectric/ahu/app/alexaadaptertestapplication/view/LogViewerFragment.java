/**
 * @file       LogViewerFragment.java
 * @brief      Fragment showing logs of API operations.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.logviewer.LogViewerManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.ILogViewerCallback;

public class LogViewerFragment extends Fragment implements ILogViewerCallback {

    private TextView mTextViewLogResult;
    private Button mClearButton;
    private Switch mAutoClearSwitch;
    private ImageView mCoverArtImage;
    private ImageView mMspLogoImage;
    private ImageView mMspLogoImageNight;
    private ScrollView mScrollView;

    public LogViewerFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view =  inflater.inflate(R.layout.fragment_log_viewer, container, false);
        mTextViewLogResult = view.findViewById(R.id.final_result);
        mTextViewLogResult.setMovementMethod(new ScrollingMovementMethod());
        mClearButton = view.findViewById(R.id.clear_result);
        mAutoClearSwitch = view.findViewById(R.id.switch_auto_clear);
        mCoverArtImage = view.findViewById(R.id.cover_art_image);
        mMspLogoImage = view.findViewById(R.id.msp_logo_image);
        mMspLogoImageNight = view.findViewById(R.id.msp_logo_image_night);
        mScrollView = view.findViewById(R.id.scroll_view);
        LogViewerManager.getInstance().registerLogViewerCallback(this);
        mClearButton.setOnClickListener((clickView) -> {
            clearResult();
        });
        mAutoClearSwitch.setOnCheckedChangeListener((buttonView, isChecked)
            -> LogViewerManager.getInstance().setAutoClearStatus(isChecked));
        LogViewerManager.getInstance().setAutoClearStatus(mAutoClearSwitch.isChecked());
        return view;
    }

    /**
     * @brief Method to show logs in UI.
     * @param message : Message to show.
     */
    @Override
    public void onShowMessage(String message) {
        mTextViewLogResult.post(() -> {
            mTextViewLogResult.setText(message);
            mScrollView.post(() -> {
                mScrollView.fullScroll(View.FOCUS_DOWN);
            });
        });
    }

    /**
     * @brief Method to notify any error messages
     * @param error : Message to show.
     */
    @Override
    public void onError(String error) {

    }

    /**
     * @brief Method to notify success message.
     * @param message : Message to show.
     */
    @Override
    public void onSuccess(String message) {

    }

    /**
     * @brief Method to notify clear logs from UI.
     */
    @Override
    public void onClearResult() {
        clearResult();
    }

    /**
     * @brief Method to set logo.
     * @param mspLogo : bitmap image.
     * @param mspLogoNight : msp logo night.
     */
    @Override
    public void setMspLogo(Bitmap mspLogo, Bitmap mspLogoNight) {
        mMspLogoImage.post(() -> mMspLogoImage.setImageBitmap(mspLogo));
        mMspLogoImageNight.post(() -> mMspLogoImageNight.setImageBitmap(mspLogoNight));
    }

    /**
     * @brief Method to set coverArt.
     * @param coverArt : bitmap image.
     */
    @Override
    public void setCoverArt(Bitmap coverArt) {
        mCoverArtImage.post(() -> mCoverArtImage.setImageBitmap(coverArt));
    }

    /**
     * @brief Method to clear all.
     */
    public void clearResult() {
        mTextViewLogResult.setText("");
        LogViewerManager.getInstance().clearLogs();
    }
}
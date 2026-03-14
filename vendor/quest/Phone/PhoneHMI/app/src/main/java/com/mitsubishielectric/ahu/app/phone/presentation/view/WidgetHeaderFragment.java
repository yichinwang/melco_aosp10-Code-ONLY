/**
 * @file      WidgetHeaderFragment.java
 * @brief     WidgetHeaderFragment extending MeaaFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.phone.R;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;




/**
 * Header fragment class for the Phone widget
 */
public class WidgetHeaderFragment extends MeaaFragment implements View.OnClickListener {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Ui components
     */
    private TextView mTextViewWidgetHeader;


    /**
     * Instance of IPhoneWidgetHeaderItemClickListener
     */
    private IPhoneWidgetHeaderItemClickListener mWidgetHeaderItemClickListener;


    /**
     * Default Constructor
     */
    public WidgetHeaderFragment() {
        // Required empty public constructor
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, WidgetHeaderFragment.class.getSimpleName());
    }

    /**
     * @brief Method to set Widget header click listener
     * @param widgetHeaderItemClickListener : instance of click listener
     */
    public void setWidgetHeaderItemClickListener(IPhoneWidgetHeaderItemClickListener widgetHeaderItemClickListener) {
        this.mWidgetHeaderItemClickListener = widgetHeaderItemClickListener;
    }


    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_widget_header, container, false);
        mTextViewWidgetHeader = view.findViewById(R.id.text_view_widget_title);
        ImageButton imageButtonNext = view.findViewById(R.id.image_button_widget_next);
        imageButtonNext.setOnClickListener(this);
        ImageButton imageButtonEdit = view.findViewById(R.id.image_button_edit_widget);
        imageButtonEdit.setOnClickListener(this);
        mTextViewWidgetHeader.setText(PhoneUtilities.getResourceString(getContext(),
                PhoneStringConstants.PhoneWidget.WIDGET_DUMMY_VALUE));
        mTextViewWidgetHeader.setOnClickListener(this);
        TraceLog.exitLog();

        return view;

    }


    /**
     * @brief Overridden method of view click listener.
     * @param view : Instance of view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();

        if (view.getId() == R.id.image_button_edit_widget) {
            //Edit widget
        } else if (view.getId() == R.id.image_button_widget_next) {
            if (mWidgetHeaderItemClickListener != null) {
                mWidgetHeaderItemClickListener.onNextArrowClicked();
            }
        } else if (view.getId() == R.id.text_view_widget_title) {
            mWidgetHeaderItemClickListener.onTitleClicked();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid button click");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set title for fragment.
     * @param title : Text to set as title
     */
    public void setTitle(String title) {
        TraceLog.entryLog();
        mTextViewWidgetHeader.setText(title);
        TraceLog.exitLog();

    }
}

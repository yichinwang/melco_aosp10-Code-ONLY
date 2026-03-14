/**
 * @file        TabItemView.java
 * @brief       This class creates a tab view to work with multipager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief This class is used create single tab item in tab view.
 */
public class TabItemView extends LinearLayout implements View.OnClickListener, View.OnTouchListener {

    /**
     * Variable to keep tab position.
     */
    private int mIndex = CommonControlConstants.INVALID_PAGE;

    /**
     * Variable to keep tab title.
     */
    private String mTabTitle = "";

    /**
     * TextView holding tab title.
     */
    private TextView mTabTextView;

    /**
     * ImageView representing active tab strip.
     */
    private ImageView mTabStrip;

    /**
     * Parent view containing tab item.
     */
    private TabView mParentView;

    /**
     * Default tab count
     */
    private int mDefaultTabCount = 4;

    /**
     * variable to know the status of the tab.Either tab is enabled or disabled
     * status -True if tab is enabled , False otherwise
     */
    private boolean mTabStatus = true;

    private Context mContext;

    /**
     * Tab indicator Default width
     */
    private int mTabWidthFor5Tab = (int) getResources().getDimension(R.dimen.multipager_tab_width_5_tab);

    /**
     * ScreenResolution instance to find screen resolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief Constructor for TabItemView.
     * @param context : application context.
     */
    public TabItemView(Context context) {
        this(context, null);
        mContext = context;
    }

    /**
     * @brief Constructor for TabItemView.
     * @param context : Application context.
     * @param attrs : Layout attributes.
     */
    public TabItemView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, null);
        mContext = context;
    }

    /**
     * @brief Constructor for TabItemView.
     * @param context : Application context.
     * @param attrs : Layout attributes.
     * @param tabTitle : Title for tab item.
     */
    public TabItemView(Context context, @Nullable AttributeSet attrs,
                       @Nullable String tabTitle) {
        this(context, attrs, null, tabTitle, -1);
        mContext = context;
    }

    /**
     * @brief Constructor for TabItemView.
     * @param context : Application context.
     * @param attrs : Layout attributes.
     * @param tabTitle : Title for tab item.
     * @param parentView : Parent View of TabItem
     * @param index : Index of tab item
     */
    public TabItemView(Context context, @Nullable AttributeSet attrs, TabView parentView,
                       String tabTitle, int index) {
        super(context, attrs);
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(mContext);
        TraceLog.entryLog();
        if (parentView != null) {
            mParentView = parentView;
        }
        setIndex(index);
        if (tabTitle != null) {
            setTabTitle(tabTitle);
        }
        LayoutInflater inflater =
                (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        inflater.inflate(R.layout.tab_item,
                this, true);
        if (mParentView.mPagerAdapter.getCount() > mDefaultTabCount
                && mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            ConstraintLayout constraintLayout = getChildAt(0)
                    .findViewById(R.id.constraint_layout_main);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) constraintLayout.getLayoutParams();
            params.width = mTabWidthFor5Tab;
            constraintLayout.setLayoutParams(params);
        }
        mTabTextView = getChildAt(0)
                      .findViewById(R.id.text_tab_item);
        mTabStrip = getChildAt(0)
                   .findViewById(R.id.image_tab_strip);
        if (mTabTextView != null) {
            mTabTextView.setText(mTabTitle);
        }
        if (mTabStrip != null) {
            mTabStrip.setVisibility(INVISIBLE);
            mTabStrip.invalidate();
        }
        setOnClickListener(this);
        setOnTouchListener(this);
        TraceLog.exitLog();
    }



    /**
     * @brief Function know whether a tab is enabled or disabled.
     * @return boolean : True tab if is enabled , False otherwise.
     */
    @Override
    public boolean isEnabled() {
        return mTabStatus;
    }

    /**
     * @brief Function for enabling/disabling the tab.
     * @param isEnabled : True to enable tab, False for disabling tab.
     */
    @Override
    public void setEnabled(boolean isEnabled) {
        this.mTabStatus = isEnabled;
        getChildAt(0)
                .findViewById(R.id.constraint_layout_main).setEnabled(isEnabled);
        TextView  textView = getChildAt(0)
                .findViewById(R.id.text_tab_item);
        if (isEnabled) {
            textView.setTextColor(mContext.getResources().getColor(hmi.common
                    .resources.R.color.color_tab_bt_fg_text_color_1));
        } else {
            textView.setTextColor(mContext.getResources().getColor(hmi.common
                    .resources.R.color.color_tab_bt_disabled_fg_text_color_1));
        }
    }

    /**
     * @brief Function for select/deselect the tab.
     * @param selected : True to select tab, False for deselect tab.
     */
    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        TextView  textView = getChildAt(0)
                .findViewById(R.id.text_tab_item);
        if (selected) {
            textView.setTextColor(mContext.getResources().getColor(hmi.common
                    .resources.R.color.color_tab_bt_selected_fg_text_color_1));
        } else {
            textView.setTextColor(mContext.getResources().getColor(hmi.common
                    .resources.R.color.color_tab_bt_active_fg_text_color_1));
        }
    }

    /**
     * @brief Function to get index of tab item.
     * @return int : index of tab item.
     */
    public int getIndex() {
        return mIndex;
    }

    /**
     * @brief Function to set index of tab item.
     * @param index : index of tab item.
     */
    public void setIndex(int index) {
        if (index >= CommonControlConstants.FIRST_PAGE) {
            mIndex = index;
        } else {
            mIndex = CommonControlConstants.INVALID_PAGE;
        }
    }

    /**
     * @brief Function to get Tab title.
     * @return String : tab title.
     */
    public String getTabTitle() {
        String tabTitle = CommonControlConstants.EMPTY_STRING;
        if (mTabTitle != null && !mTabTitle.isEmpty()) {
            tabTitle = mTabTitle;
        }
        return tabTitle;
    }

    /**
     * @brief Function to set Tab title.
     * @param tabTitle : Tab title to set.
     */
    public void setTabTitle(String tabTitle) {
        if (tabTitle != null && !tabTitle.isEmpty()) {
            mTabTitle = tabTitle;
        }
        if (mTabTextView != null) {
            mTabTextView.setText(mTabTitle);
        }
    }

    /**
     * @brief Function for getting tab selected status.
     * @return boolean : True if tab selected, False otherwise.
     */
    public boolean getSelectedStatus() {
        boolean selectedStatus = false;
        if (mTabStrip != null) {
            selectedStatus = mTabStrip.getVisibility() == VISIBLE;
        }
        return selectedStatus;
    }

    /**
     * @brief Function for setting tab status.
     * @param selectedStatus : True tab is selected, False otherwise.
     */
    public void setSelectedStatus(boolean selectedStatus) {
        if (mTabStrip != null) {
            mTabStrip.setVisibility(selectedStatus ? VISIBLE : INVISIBLE);
            mTabStrip.invalidate();
        }
    }

    /**
     * @brief OnClick event for TabItem.
     * @param tabItemView : View on which click action is triggered.
     */
    @Override
    public void onClick(View tabItemView) {
        if (mParentView != null) {
            mParentView.tabSelected(this);
            LogUtility.getLogInstance().info(CommonControlLoggerConstants.TAB_ITEM_VIEW_BUTTON_CLICK, mIndex);
        }
    }


    /**
     * @brief onTouch event for TabItem.
     * @param tabItemView : View on which motion event is triggered.
     */
    @Override
    public boolean onTouch(View tabItemView, MotionEvent me) {
        if (mParentView != null) {
            mParentView.tabTouched(this);
        }
        return false;
    }

    /**
     * Return the whether the tab is enabled or disabled
     * @return : Tab status. boolean : True if tab is enabled , False otherwise.
     */
    public boolean getTabStatus() {
        return this.mTabStatus;
    }

    /**
     * @brief Function for getting tab selected status.
     * @return boolean : True if tab selected, False otherwise.
     */
    public int getTitleRight() {
        int right = 0;
        if (mTabTextView != null) {
            right = mTabTextView.getRight();
        }
        return right;
    }

    /**
     * @brief Function to get left position of textView in TabItemView
     * @return int : Returns left position of textView in TabItemView
     */
    public int getTitleLeft() {
        int left = 0;
        if (mTabTextView != null) {
            left = mTabTextView.getLeft();
        }
        return left;
    }
}

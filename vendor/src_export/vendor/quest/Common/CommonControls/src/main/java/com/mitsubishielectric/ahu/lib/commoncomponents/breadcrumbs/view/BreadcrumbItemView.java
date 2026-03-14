/**
 * @file        BreadcrumbItemView.java
 * @brief       This class creates a breadcrumb item view to work with in BreadcrumbStrip
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.breadcrumbs.view;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;

/**
 * @brief This class creates a breadcrumb item view to work with in BreadcrumbStrip
 */
public class BreadcrumbItemView extends LinearLayout {

    /**
     * Minimum number of characters displayed when second last item is displayed
     */
    private static final int MINIMUM_STRING_LENGTH_ON_TRUNCATION = 10;

    /**
     * Beginning index of String
     */
    private static final int BEGIN_INDEX_STRING = 0;

    /**
     * String representing ellipsize
     */
    private static final String ELLIPSIZE_STRING = "...";

    /**
     * String representing next level indicator
     */
    private static final String NEXT_LEVEL_STRING = " > ";

    /**
     * Variable for storing parent breadcrumbs view
     */
    private BreadcrumbsView mBreadcrumbsView;

    /**
     * Variable for storing the text to be displayed in breadcrumb item.
     */
    private String mBreadcrumbText;

    /**
     * Text view for displaying breadcrumb title.
     */
    private TextView mBreadcrumbTextView;

    /**
     * Text view for displaying next level indicator.
     */
    private TextView mLevelIndicator;

    /**
     * Variable for displaying breadcrumb level
     */
    private int mBreadcrumbLevel;

    /**
     * @brief Constructor for creating breadcrumb item
     * @param context : Context of the item
     * @param parentView : Parent BreadcrumbsView of BreadcrumbItem
     * @param breadcrumbText : text to be displayed in breadcrumb item.
     * @param breadcrumbLevel : Breadcrumb level
     * @param isLastLevel : True if last breadcrumb item, False otherwise.
     */
    public BreadcrumbItemView(Context context, BreadcrumbsView parentView,
                              String breadcrumbText, int breadcrumbLevel, boolean isLastLevel) {
        super(context);
        super.setOrientation(LinearLayout.HORIZONTAL);

        mBreadcrumbsView = parentView;
        mBreadcrumbLevel = breadcrumbLevel;
        mBreadcrumbText = breadcrumbText;
        float breadcrumbsFontSize = getResources().getDimension(R.dimen.breadcrumbs_item_font_size);
        mBreadcrumbTextView = new TextView(getContext());
        mBreadcrumbTextView.setTextSize(breadcrumbsFontSize);
        mBreadcrumbTextView.setTag(mBreadcrumbLevel);
        mBreadcrumbTextView.setOnClickListener(mBreadcrumbsView);
        mBreadcrumbTextView.setSingleLine(true);
        mBreadcrumbTextView.setHorizontallyScrolling(false);
        mBreadcrumbTextView.setText(mBreadcrumbText);
        if (!isLastLevel) {
            mBreadcrumbTextView.setTextColor(Color.WHITE);
        } else {
            mBreadcrumbTextView.setTextColor(Color.CYAN);
        }
        addView(mBreadcrumbTextView);

        //if last item don't add next level indicator
        if (!isLastLevel) {
            mLevelIndicator = new TextView(getContext());
            mLevelIndicator.setTextSize(breadcrumbsFontSize);
            mLevelIndicator.setText(NEXT_LEVEL_STRING);
            mLevelIndicator.setTag(mBreadcrumbLevel);
            mLevelIndicator.setTextColor(Color.WHITE);
            addView(mLevelIndicator);
        }

    }

    /**
     * @brief Function truncates the text to size of view and ellipsize is given as indication.
     */
    public void setEllipsizeAtEnd() {
        mBreadcrumbTextView.setSingleLine(true);
        mBreadcrumbTextView.setEllipsize(TextUtils.TruncateAt.END);
        forceLayout();
        invalidate();
    }

    /**
     * @brief Function truncates displayed text to 10 characters
     */
    public void truncateText() {
        if (mBreadcrumbText.length() > MINIMUM_STRING_LENGTH_ON_TRUNCATION) {
            String displayedText = mBreadcrumbText.substring(BEGIN_INDEX_STRING,
                    MINIMUM_STRING_LENGTH_ON_TRUNCATION) + ELLIPSIZE_STRING;
            mBreadcrumbTextView.setText(displayedText);
        }
        forceLayout();
        invalidate();
    }

    /**
     * @brief Function sets the displayed text as '...'
     */
    public void setAsEllipsize() {
        mBreadcrumbTextView.setText(ELLIPSIZE_STRING);
        forceLayout();
        invalidate();
    }
}
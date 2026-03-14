/**
 * @file        BreadcrumbItemView.java
 * @brief       This class creates  BreadcrumbStrip view to accommodate breadcrumb item views
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.breadcrumbs.view;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.TAG;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class creates  BreadcrumbStrip view to accommodate breadcrumb item views
 */
public class BreadcrumbsStrip extends LinearLayout {

    /**
     * Breadcrumb displayed state without any truncation
     */
    private static final int MEASURE_STAGE_NOT_MODIFIED = 0;

    /**
     * Breadcrumb displayed state with replacing initial items with ellipsize.
     */
    private static final int MEASURE_STAGE_REPLACE_STARTING_ITEMS = 1;

    /**
     * Breadcrumb displayed state with ten character truncation rule
     */
    private static final int MEASURE_STAGE_TRUNCATE_SECOND_LAST_ITEM = 2;

    /**
     * Breadcrumb displayed state with truncating last Item at end
     */
    private static final int MEASURE_STAGE_TRUNCATE_LAST_ITEM = 3;

    /**
     * Breadcrumb item count zero
     */
    private static final int CHILD_COUNT_ZERO = 0;

    /**
     * Breadcrumb item count one
     */
    private static final int CHILD_COUNT_ONE = 1;

    /**
     * Breadcrumb item count two
     */
    private static final int CHILD_COUNT_TWO = 2;

    /**
     * Initial measured width of breadcrumb items
     */
    private static final int INITIAL_MEASURED_WIDTH_OF_CHILDREN = 0;

    /**
     * boolean variable to check whether to apply truncation to breadcrumb items
     */
    private boolean mNeedRearrangement = false;

    /**
     * Current state of breadcrumb display.
     */
    private int mBreadcrumbMeasureStage = MEASURE_STAGE_NOT_MODIFIED;

    /**
     * Boolean to check whether All items are added to breadcrumbs
     */
    private boolean mIsAddedAllItems = false;

    /**
     * Count of breadcrumb items removed as part truncation
     */
    private int mRemovedItemsCounter = 0;

    /**
     * @brief Simple constructor to use when creating a view from code.
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     */
    public BreadcrumbsStrip(Context context) {
        super(context);
    }

    /**
     * @brief Constructor that is called when inflating a view from XML.      *
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     */
    public BreadcrumbsStrip(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @brief Perform inflation from XML and apply a class-specific base style from a
     *        theme attribute. This constructor of View allows subclasses to use their
     *        own base style when they are inflating.
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     * @param defStyleAttr : An attribute in the current theme that contains a
     *        reference to a style resource that supplies default values for
     *        the view. Can be 0 to not look for defaults.
     */
    public BreadcrumbsStrip(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        int breadcrumbStripPadding =
                Math.round(getResources().getDimension(R.dimen.breadcrumbs_strip_padding));
        setPadding(getPaddingLeft() + breadcrumbStripPadding, getPaddingTop(),
                getPaddingRight() + breadcrumbStripPadding, getPaddingBottom());
    }

    /**
     * @brief Perform inflation from XML and apply a class-specific base style from a
     *        theme attribute or style resource.
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     * @param defStyleAttr : An attribute in the current theme that contains a
     *        reference to a style resource that supplies default values for
     *        the view. Can be 0 to not look for defaults.
     * @param defStyleRes : A resource identifier of a style resource that
     *        supplies default values for the view, used only if
     *        defStyleAttr is 0 or can not be found in the theme. Can be 0
     *        to not look for defaults.
     */
    public BreadcrumbsStrip(Context context, AttributeSet attrs,
                            int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    /**
     * @brief Function to notify all items are added in Breadcrumb view.
     */
    public void setAddedAllItems() {
        this.mIsAddedAllItems = true;
        this.mRemovedItemsCounter = CHILD_COUNT_ZERO;
        this.mBreadcrumbMeasureStage = MEASURE_STAGE_NOT_MODIFIED;
    }

    /**
     * @brief Function to remove all breadcrumb items from BreadcrumbStrip
     */
    public void removeAllViews() {
        super.removeAllViews();
        this.mIsAddedAllItems = false;
    }

    /**
     * @brief Function to perform breadcrumbs truncation.
     */
    private void populate() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, CommonControlConstants.TAG,
                "mNeedRearrangement: " + mNeedRearrangement
                + " mRemovedItemsCounter: " + mRemovedItemsCounter);
        int childCount = getChildCount();
        if (mNeedRearrangement) {
            switch (mBreadcrumbMeasureStage) {
                case MEASURE_STAGE_NOT_MODIFIED:
                    //replace breadcrumb items with '...' until remaining items are fully visible
                    if (childCount > CHILD_COUNT_TWO
                            && mRemovedItemsCounter < childCount - CHILD_COUNT_TWO) {
                        BreadcrumbItemView child =
                                (BreadcrumbItemView) getChildAt(mRemovedItemsCounter);
                        child.setAsEllipsize();
                        child.forceLayout();
                        if (mRemovedItemsCounter > CHILD_COUNT_ZERO) {
                            BreadcrumbItemView previousChild =
                                    (BreadcrumbItemView) getChildAt(mRemovedItemsCounter
                                            - CHILD_COUNT_ONE);
                            previousChild.setVisibility(GONE);
                            previousChild.forceLayout();
                        }
                        mRemovedItemsCounter++;
                    } else if (mRemovedItemsCounter == childCount - CHILD_COUNT_TWO) {
                        //we need display at least 3 levels of information
                        mBreadcrumbMeasureStage = MEASURE_STAGE_REPLACE_STARTING_ITEMS;
                    } else if (mRemovedItemsCounter == childCount - CHILD_COUNT_ONE) {
                        //truncate last item only
                        mBreadcrumbMeasureStage = MEASURE_STAGE_TRUNCATE_SECOND_LAST_ITEM;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "No item");
                    }
                    break;
                case MEASURE_STAGE_REPLACE_STARTING_ITEMS:
                    measureStageReplaceStartingItems(childCount);
                    break;
                case MEASURE_STAGE_TRUNCATE_SECOND_LAST_ITEM:
                    truncateLastItem(childCount);
                    break;
                default:
                    //do nothing
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to apply 10 digit truncation rule
     * @param childCount : widthMeasureSpec passed by parent layout
     */
    private void measureStageReplaceStartingItems(int childCount) {
        BreadcrumbItemView child =
                (BreadcrumbItemView) getChildAt(childCount - CHILD_COUNT_TWO);
        child.truncateText();
        child.forceLayout();
        mBreadcrumbMeasureStage = MEASURE_STAGE_TRUNCATE_SECOND_LAST_ITEM;
    }

    /**
     * @brief truncate last item at end.
     * @param childCount : widthMeasureSpec passed by parent layout
     */
    private void truncateLastItem(int childCount) {
        BreadcrumbItemView child =
                (BreadcrumbItemView) getChildAt(childCount - CHILD_COUNT_ONE);
        child.setEllipsizeAtEnd();
        child.forceLayout();
        mBreadcrumbMeasureStage = MEASURE_STAGE_TRUNCATE_LAST_ITEM;
    }

    /**
     * @brief Overriding onMeasure of LinearLayout to handle proper display of all breadcrumb items.
     * @param widthMeasureSpec : widthMeasureSpec passed by parent layout
     * @param heightMeasureSpec : heightMeasureSpec passed by parent layout
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        final int measuredWidth = getMeasuredWidth();
        // Children are just made to fill our space.
        int maximumWidthOfChildren = measuredWidth - getPaddingLeft() - getPaddingRight();
        int measuredTotalWidthOfChildren = INITIAL_MEASURED_WIDTH_OF_CHILDREN;
        int childCount = getChildCount();
        for (int childPosition = CHILD_COUNT_ZERO; childPosition < childCount; ++childPosition) {
            final View child = getChildAt(childPosition);
            if (child.getVisibility() != GONE) {
                int childWidth = child.getMeasuredWidth();
                measuredTotalWidthOfChildren += childWidth;
                //if total child width is equal to width of container
                mNeedRearrangement = measuredTotalWidthOfChildren == maximumWidthOfChildren;
                if (mNeedRearrangement) {
                    break;
                }
            }
        }
        if (mNeedRearrangement
                && mBreadcrumbMeasureStage != MEASURE_STAGE_TRUNCATE_LAST_ITEM
                && mIsAddedAllItems) {
            populate();
            measure(widthMeasureSpec, heightMeasureSpec);
        }
    }
}
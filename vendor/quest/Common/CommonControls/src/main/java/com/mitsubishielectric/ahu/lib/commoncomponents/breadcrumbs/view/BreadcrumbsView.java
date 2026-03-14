/**
 * @file        BreadcrumbsView.java
 * @brief       This class creates a BreadcrumbItem for using in BreadcrumbsView
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.breadcrumbs.view;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Stack;


/**
 * @brief Custom view class handling Breadcrumb including back button
 */
public class BreadcrumbsView extends FrameLayout implements View.OnClickListener {

    /**
     * Breadcrumb item count zero.
     */
    private static final int COUNT_ZERO = 0;

    /**
     * Breadcrumb item count one.
     */
    private static final int COUNT_ONE = 1;

    /**
     * Layout handling breadcrumbs display
     */
    private BreadcrumbsStrip mBreadcrumbsStrip;

    /**
     * Stack of all breadcrumbs items.
     */
    private Stack<BreadcrumbItem> mBreadcrumbItemsStack;

    /**
     * List of removed breadcrumb items on back button press or any breadcrumb item click
     */
    private ArrayList<BreadcrumbItem> mRemovedBreadcrumbList = new ArrayList<>();

    /**
     * Interface definition for callbacks for back button press or any breadcrumb item click
     */
    private IBreadcrumbListener mIBreadcrumbListener;

    /**
     * Listener implementing back button press behavior.
     */
    private BackButtonListener mBackButtonListener = new BackButtonListener();

    /**
     * @brief Simple constructor to use when creating a view from code.
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     */
    public BreadcrumbsView(@NonNull Context context) {
        super(context);
        init();
    }

    /**
     * @brief Constructor that is called when inflating a view from XML.      *
     * @param context : The Context the view is running in, through which it can
     *        access the current theme, resources, etc.
     * @param attrs : The attributes of the XML tag that is inflating the view.
     */
    public BreadcrumbsView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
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
    public BreadcrumbsView(@NonNull Context context, @Nullable AttributeSet attrs,
                           int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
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
    public BreadcrumbsView(@NonNull Context context, @Nullable AttributeSet attrs,
                           int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    /**
     * @brief Function for handling click event of breadcrumb item
     * @param view : View of breadcrumbs item received click event.
     */
    @Override
    public void onClick(View view) {
        int clickedItem = (int) view.getTag();
        int breadcrumbCount = mBreadcrumbItemsStack.size();

        // if clicked item is not last item, do following
        if (clickedItem + COUNT_ONE != breadcrumbCount) {
            BreadcrumbItem item = null;
            mRemovedBreadcrumbList.clear();
            while (clickedItem + COUNT_ONE < mBreadcrumbItemsStack.size()) {
                item = mBreadcrumbItemsStack.pop();
                mRemovedBreadcrumbList.add(item);
            }
            updateBreadcrumbs();
            if (mIBreadcrumbListener != null) {
                mIBreadcrumbListener.onBreadcrumbUpdate(mBreadcrumbItemsStack.peek(),
                        mRemovedBreadcrumbList);
            }
        }
    }

    /**
     * @brief Function for adding breadcrumb item
     * @param breadcrumbItem : Breadcrumb item to be added.
     */
    public void addItem(BreadcrumbItem breadcrumbItem) {
        TraceLog.exitLog();
        if (mBreadcrumbItemsStack != null) {
            mBreadcrumbItemsStack.push(breadcrumbItem);
            updateBreadcrumbs();
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "Breadcrumbs are not initialised");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function for setting breadcrumb listener
     * @param breadcrumbCallback : breadcrumb listener class for setting.
     */
    public void setBreadcrumbListener(IBreadcrumbListener breadcrumbCallback) {
        mIBreadcrumbListener = breadcrumbCallback;
    }

    /**
     * @brief Function to init breadcrumbs item.
     */
    private void init() {
        if (mBreadcrumbItemsStack == null) {
            mBreadcrumbItemsStack = new Stack<>();
        }
        inflate(getContext(), R.layout.layout_breadcrumbview, this);
        mBreadcrumbsStrip = findViewById(R.id.breadcrumb_strip);
        ImageView backButton = findViewById(R.id.image_button_back);
        backButton.setOnClickListener(mBackButtonListener);
    }

    /**
     * @brief Function for updating breadcrumbs item view
     */
    private void updateBreadcrumbs() {

        mBreadcrumbsStrip.removeAllViews();
        int breadcrumbStackSize = mBreadcrumbItemsStack.size();
        for (int breadcrumbLevel = COUNT_ZERO;
                breadcrumbLevel < breadcrumbStackSize;
                breadcrumbLevel++) {
            boolean isLastLevel = (breadcrumbLevel == breadcrumbStackSize - COUNT_ONE);
            String breadcrumbText = mBreadcrumbItemsStack.get(breadcrumbLevel).getName();
            BreadcrumbItemView breadcrumbItemView =
                    new BreadcrumbItemView(getContext(), this, breadcrumbText,
                            breadcrumbLevel, isLastLevel);
            mBreadcrumbsStrip.addView(breadcrumbItemView);
            if (isLastLevel) {
                mBreadcrumbsStrip.setAddedAllItems();
            }
        }
    }

    /**
     * @brief Interface for receiving callback events on back button or breadcrumb item press.
     */
    public interface IBreadcrumbListener {

        /**
         * @brief Function called when back button or breadcrumb item is clicked.
         * @param currentItem : Currently displayed items
         * @param removedItems : Removed breadcrumb items
         */
        void onBreadcrumbUpdate(BreadcrumbItem currentItem, ArrayList<BreadcrumbItem> removedItems);

        /**
         * @brief Function called when back button is clicked while there is single breadcrumb item
         */
        void onExitPressed();

    }

    /**
     * @brief Listener class implementing back button press behavior.
     */
    class BackButtonListener implements OnClickListener {
        /**
         * @brief Callback received when user clicks in any breadcrumb items.
         * @param breadcrumbItem : View of clicked breadcrumb item.
         */
        @Override
        public void onClick(View breadcrumbItem) {
            mRemovedBreadcrumbList.clear();
            if (mBreadcrumbItemsStack.size() > COUNT_ONE) {
                BreadcrumbItem removedItem = mBreadcrumbItemsStack.pop();
                mRemovedBreadcrumbList.add(removedItem);
                updateBreadcrumbs();
                if (mIBreadcrumbListener != null && !mBreadcrumbItemsStack.isEmpty()) {
                    mIBreadcrumbListener.onBreadcrumbUpdate(mBreadcrumbItemsStack.peek(),
                            mRemovedBreadcrumbList);
                }
            } else if (mBreadcrumbItemsStack.size() == COUNT_ONE) {
                mBreadcrumbItemsStack.pop();
                updateBreadcrumbs();
                if (mIBreadcrumbListener != null) {
                    mIBreadcrumbListener.onExitPressed();
                }
            } else {
                TraceLog.log(Log.INFO, CommonControlConstants.TAG,
                        "No breadcrumb items are present, No action is needed");
            }
        }
    }
}

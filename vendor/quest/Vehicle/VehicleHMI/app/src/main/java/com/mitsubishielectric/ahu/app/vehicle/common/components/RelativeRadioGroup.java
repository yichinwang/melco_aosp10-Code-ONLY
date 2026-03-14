/**
 * @file      RelativeRadioGroup.java
 * @brief     RelativeRadioGroup class provides relative layout for radio group.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;

/**
 * @brief RelativeRadioGroup class provides relative layout for radio group.
 */
public class RelativeRadioGroup extends RelativeLayout {


    /**
     * Variable that holds the checked id; the selection is empty by default
     */
    private int mCheckedId = VehicleHmiConstants.EMPTY_CHECK_ID;

    /**
     * Listener to tracks children radio buttons checked state
     */
    private CompoundButton.OnCheckedChangeListener mChildOnCheckedChangeListener;

    /**
     * Variable to protect from checked change when true, mOnCheckedChangeListener discards events
     */
    private boolean mProtectFromCheckedChange = false;

    /**
     * Listener for checked change Listener
     */
    private OnCheckedChangeListener mOnCheckedChangeListener;

    /**
     * Listener for hirarchy change listener
     */
    private PassThroughHierarchyChangeListener mPassThroughListener;

    /**
     * @brief Constructor for the RelativeRadioGroup class
     * @param context : context of the class
     */
    public RelativeRadioGroup(Context context) {
        super(context);
        init();
    }

    /**
     * @brief Constructor for the RelativeRadioGroup class
     * @param context : context of the class
     * @param attrs : attribute sets for the class
     */
    public RelativeRadioGroup(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /**
     * @brief initialization of the class
     */
    private void init() {
        mChildOnCheckedChangeListener = new CheckedStateTracker();
        mPassThroughListener = new PassThroughHierarchyChangeListener();
        super.setOnHierarchyChangeListener(mPassThroughListener);
    }

    /**
     * @brief Set on hirarchy change listener
     */
    @Override
    public void setOnHierarchyChangeListener(@NonNull OnHierarchyChangeListener listener) {
        // the user listener is delegated to our pass-through listener
        mPassThroughListener.mOnHierarchyChangeListener = listener;
    }

    /**
     * @brief Overiding the on finish inflate method
     */
    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        // checks the appropriate radio button as requested in the XML file
        if (mCheckedId != VehicleHmiConstants.EMPTY_CHECK_ID) {
            mProtectFromCheckedChange = true;
            setCheckedStateForView(mCheckedId, true);
            mProtectFromCheckedChange = false;
            setCheckedId(mCheckedId);
        }
    }

    /**
     * @brief Method to add the child view inside Radio Group
     * @param child : child view
     * @param index : mIndex of child view
     * @param params : layout parameter of view group
     */
    @Override
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        if (child instanceof RadioButton) {
            final RadioButton button = (RadioButton) child;
            if (button.isChecked()) {
                mProtectFromCheckedChange = true;
                if (mCheckedId != VehicleHmiConstants.EMPTY_CHECK_ID) {
                    setCheckedStateForView(mCheckedId, false);
                }
                mProtectFromCheckedChange = false;
                setCheckedId(button.getId());
            }
        }

        super.addView(child, index, params);
    }

    /**
     * @brief Method to set the checked Id
     * @param id : checked Id
     */
    private void setCheckedId(@IdRes int id) {
        mCheckedId = id;
        if (mOnCheckedChangeListener != null) {
            mOnCheckedChangeListener.onCheckedChanged(this, mCheckedId);
        }
    }

    /**
     * @brief Method to Check the state for view
     * @param viewId : view Id
     * @param checked : checked boolean
     */
    public void setCheckedStateForView(int viewId, boolean checked) {
        View checkedView = findViewById(viewId);
        if (checkedView != null && checkedView instanceof RadioButton) {
            ((RadioButton) checkedView).setChecked(checked);
        }
    }

    /**
     * @brief Register a callback to be invoked when the checked radio button changes in this group.
     * @param listener the callback to call on checked state change
     */
    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        mOnCheckedChangeListener = listener;
    }

    /**
     * @brief Method to generate the layout params
     * @return LayoutParams : layout parameters
     */
    @Override
    public LayoutParams generateLayoutParams(AttributeSet attrs) {
        return new RelativeRadioGroup.LayoutParams(getContext(), attrs);
    }

    /**
     * @brief Method to check the layout params
     * @return boolean : layout param given for radio group.
     */
    @Override
    protected boolean checkLayoutParams(ViewGroup.LayoutParams p) {
        return p instanceof RelativeRadioGroup.LayoutParams;
    }

    /**
     * @brief Method to generate the default layout params for relative layout
     * @return LayoutParams : parameters of the layout
     */
    @Override
    protected RelativeLayout.LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method to get the accessibility class name
     * @return CharSequence returns the class name for the radio group
     */
    @Override
    public CharSequence getAccessibilityClassName() {
        return RadioGroup.class.getName();
    }

    /**
     * @brief Interface definition for a callback to be invoked when the checked button changed in
     *        this group.
     */
    public interface OnCheckedChangeListener {
        /**
         * @brief Called when the checked radio button has changed. When the
         *        selection is cleared, checkedId is VehicleHmiConstants.EMPTY_CHECK_ID
         * @param group : the group in which the checked radio button has changed
         * @param checkedId : the unique identifier of the newly checked radio button
         */
        void onCheckedChanged(RelativeRadioGroup group, @IdRes int checkedId);
    }

    /**
     * @brief class to track the checked state
     */
    private class CheckedStateTracker implements CompoundButton.OnCheckedChangeListener {
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            // prevents from infinite recursion
            if (mProtectFromCheckedChange) {
                return;
            }

            mProtectFromCheckedChange = true;
            if (mCheckedId != VehicleHmiConstants.EMPTY_CHECK_ID) {
                setCheckedStateForView(mCheckedId, false);
            }
            mProtectFromCheckedChange = false;

            int id = buttonView.getId();
            setCheckedId(id);
        }
    }

    /**
     * @brief Class for a pass-through listener acts upon the events and dispatches them
     *        to another listener. This allows the table layout to set its own internal
     *        hierarchy change listener without preventing the user to setup his.
     */
    private class PassThroughHierarchyChangeListener implements
            ViewGroup.OnHierarchyChangeListener {
        private ViewGroup.OnHierarchyChangeListener mOnHierarchyChangeListener;

        /**
         * @brief Method when child view is added
         * @param child : child view
         * @param parent : parent view
         */
        public void onChildViewAdded(View parent, View child) {
            if (parent == RelativeRadioGroup.this && child instanceof RadioButton) {
                int id = child.getId();
                // generates an id if it's missing
                if (id == View.NO_ID) {
                    id = View.generateViewId();
                    child.setId(id);
                }
                ((RadioButton) child).setOnCheckedChangeListener(
                        mChildOnCheckedChangeListener);
            }

            if (mOnHierarchyChangeListener != null) {
                mOnHierarchyChangeListener.onChildViewAdded(parent, child);
            }
        }

        /**
         * @brief Method when child is removed
         * @param parent : parent view
         * @param child : child view
         */
        public void onChildViewRemoved(View parent, View child) {
            if (parent == RelativeRadioGroup.this && child instanceof RadioButton) {
                ((RadioButton) child).setOnCheckedChangeListener(null);
            }

            if (mOnHierarchyChangeListener != null) {
                mOnHierarchyChangeListener.onChildViewRemoved(parent, child);
            }
        }
    }
}
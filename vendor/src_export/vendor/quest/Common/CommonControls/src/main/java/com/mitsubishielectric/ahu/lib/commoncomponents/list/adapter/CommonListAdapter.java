/**
 * @file       CommonListAdapter.java
 * @brief      This file used to populate and show common list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.adapter;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.LENGTH_ZERO;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.lib.commoncomponents.NumericStepper;
import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.model.ListData;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.model.ReturnModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.model.ViewTypes;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;


/**
 * @brief This adapter class is used used to populate and show common list.
 */
public class CommonListAdapter extends
        RecyclerView.Adapter<CommonListAdapter.ViewHolder> {
    /**
     * Static final int to store Default View Type.
     */
    public static final int DEFAULT_VIEW_TYPE = 0;

    /**
     * Static final string to store name module.
     */
    private static final String TAG = CommonControlConstants.TAG;

    /**
     * Static final string to store null value of view.
     */
    private static final String VIEW_IS_NULL = CommonControlConstants.VIEW_IS_NULL;

    /**
     * Static final string to store null value of view.
     */
    private static final String CALLBACK_VALUE_CHANGED = CommonControlConstants.COMMON_LIST_ADAPTER_CALLBACK;

    /**
     * List objects to store Item's Data.
     */
    private List<ListData> mListData;

    /**
     * @brief Constructor
     * @param list : data to be displayed.
     */
    public CommonListAdapter(ArrayList<ListData> list) {
        this.mListData = (ArrayList<ListData>) list.clone();
    }

    /**
     * @brief Called when a new list item need to be created based on the view type.
     * @param parent : Parent view group.
     * @param viewType : view type of the new list.
     * @return ViewHolder : Returns a new ViewHolder.
     */
    @Override
    public CommonListAdapter.ViewHolder onCreateViewHolder(ViewGroup parent,
                                                           int viewType) {
        TraceLog.entryLog();
        int adapter = getAdapterForViewType(viewType);
        View view = LayoutInflater.from(parent.getContext()).inflate(adapter,
                parent, false);
        ViewHolder viewHolder = new ViewHolder(view);
        TraceLog.exitLog();
        return viewHolder;
    }

    /**
     * @brief Called to display value in the List item.
     * @param viewHolder : Instance of the ViewHolder for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(CommonListAdapter.ViewHolder viewHolder,
                                 int position) {
        TraceLog.entryLog();
        int viewType = getItemViewType(position);
        ListData listData = this.mListData.get(position);
        //this part can be a separate function.  createViewItems(int viewItemType)
        createViewItems(viewType, viewHolder, listData, position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create list item view.
     * @param viewItemType : item View type.
     * @param viewItemHolder : Item view holder.
     * @param itemListData : Item data.
     * @param itemPosition : Item position.
     */
    private void createViewItems(int viewItemType, ViewHolder viewItemHolder,
                                 ListData itemListData, int itemPosition) {

        showNextLevelIndicator(itemListData, viewItemHolder);

        if (null != itemListData.getLabels() && itemListData.getLabels().length > LENGTH_ZERO) {
            setViewItemLabels(itemListData.getLabels(), viewItemHolder);
        } else {
            TraceLog.log("Empty labels");
        }
        if (null != itemListData.getValues() && itemListData.getValues().length > LENGTH_ZERO) {
            setViewItemValues(viewItemType, itemListData.getValues(), viewItemHolder);
        } else {
            TraceLog.log("Empty values");
        }
        if (null != itemListData.getIcons() && itemListData.getIcons().length > LENGTH_ZERO) {
            setViewItemIcons(itemListData.getIcons(), viewItemHolder);
        } else {
            TraceLog.log("Empty Icons");
        }
        if (null != itemListData.getCallbacks()) {
            addViewItemEventCallbacks(viewItemHolder, itemListData, itemPosition);
        } else {
            TraceLog.log("Empty Callbacks");
        }
    }

    /**
     * @brief Method to set list item values.
     * @param viewItemType : List item view type.
     * @param values : Item values array.
     * @param viewItemHolder : List item view holder.
     */
    private void setViewItemValues(int viewItemType, Object[] values, ViewHolder viewItemHolder) {
        TraceLog.entryLog();
        for (int index = INDEX_ZERO; index < values.length; index++) {
            switch (viewItemType) {
                case ViewTypes.VIEW_TYPE_LABEL_2RADIO_WITH_STRING:
                case ViewTypes.VIEW_TYPE_LABEL_3RADIO_WITH_STRING:
                    //Set radio button values.
                    RadioButton radioButton = viewItemHolder.itemView
                            .findViewWithTag("radio_string_data_" + index);
                    if (null != radioButton) {
                        radioButton.setText((CharSequence) values[index]);
                    } else {
                        TraceLog.log(VIEW_IS_NULL);
                    }
                    break;
                case ViewTypes.VIEW_TYPE_LABEL_STEPPER_WITH_STRING:
                    //Set stepper default values
                    NumericStepper numericStepper = viewItemHolder.itemView
                            .findViewWithTag("stepper_" + index);
                    if (null != numericStepper) {
                        numericStepper.setInitialValue((Integer) values[index]);
                    } else {
                        TraceLog.log(VIEW_IS_NULL);
                    }
                    break;
                default:
                    break;
            }

            //Set label values
            TextView textView = viewItemHolder.itemView
                    .findViewWithTag("text_string_data_" + index);
            if (null != textView) {
                textView.setText((CharSequence) values[index]);
            } else {
                TraceLog.log(VIEW_IS_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set list item icon's.
     * @param iconsArray : Item icon's array.
     * @param viewItemHolder : List item view holder.
     */
    private void setViewItemIcons(int[] iconsArray, ViewHolder viewItemHolder) {
        for (int index = INDEX_ZERO; index < iconsArray.length; index++) {
            String tag = "icon_" + index;
            if (null != viewItemHolder.itemView.findViewWithTag(tag)) {
                ((ImageView) viewItemHolder.itemView.findViewWithTag(tag))
                        .setImageResource(iconsArray[index]);
            } else {
                TraceLog.log(VIEW_IS_NULL);
            }
        }
    }

    /**
     * @brief Method to set list item label's.
     * @param labelsArray : Item label's array.
     * @param viewItemHolder : List item view holder.
     */
    private void setViewItemLabels(String[] labelsArray, ViewHolder viewItemHolder) {
        for (int index = INDEX_ZERO; index < labelsArray.length; index++) {
            String tag = "text_label_" + index;
            if (null != viewItemHolder.itemView.findViewWithTag(tag)) {
                ((TextView) viewItemHolder.itemView.findViewWithTag(tag))
                        .setText(labelsArray[index]);
            } else {
                TraceLog.log(VIEW_IS_NULL);
            }
        }
    }

    /**
     * @brief Method to show/hide next level indicator.
     * @param itemListData : List item data.
     * @param viewItemHolder : List item view holder.
     */
    private void showNextLevelIndicator(ListData itemListData,
                                        ViewHolder viewItemHolder) {

        if (itemListData.hasNext()) {
            viewItemHolder.mImageNext.setVisibility(View.VISIBLE);
        } else {
            viewItemHolder.mImageNext.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to add item event callbacks.
     * @param viewItemHolder : List item view holder.
     * @param itemListData : List item data.
     * @param itemPosition : List item position.
     */
    private void addViewItemEventCallbacks(ViewHolder viewItemHolder,
                                           final ListData itemListData,
                                           final int itemPosition) {
        //View item click callback.
        if (null != viewItemHolder.mView) {
            viewItemHolder.mView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TraceLog.entryLog();
                    if (itemListData.getCallbacks()
                            .containsKey(ListData.CALLBACK_SINGLE_TAP)) {
                        Function function = itemListData.getCallbacks()
                                .get(ListData.CALLBACK_SINGLE_TAP);
                        function.apply(itemPosition);
                    } else {
                        TraceLog.log("Single tap callbacks not added");
                    }
                    TraceLog.exitLog();
                }
            });
        }

        //Icon click Callback.
        if (null != itemListData.getIcons()) {
            iconClickCallBack(viewItemHolder, itemListData, itemPosition);
        } else {
            TraceLog.log("Icon's array is empty");
        }

        if (null != itemListData.getValues()) {
            for (int index = INDEX_ZERO; index < itemListData.getValues()
                    .length; index++) {
                switch (itemListData.getViewType()) {
                    case ViewTypes.VIEW_TYPE_LABEL_2RADIO_WITH_STRING:
                    case ViewTypes.VIEW_TYPE_LABEL_3RADIO_WITH_STRING:
                        //Handle Radio Button click CallBacks
                        radioButtonCallBack(viewItemHolder, itemListData,
                                itemPosition, index);
                        break;
                    case ViewTypes.VIEW_TYPE_LABEL_SWITCH_WITH_STRING:
                    case ViewTypes.VIEW_TYPE_LABEL_2SWITCH_WITH_STRING:
                        //Handle Switch Button click CallBacks
                        switchCallBack(viewItemHolder, itemListData,
                                itemPosition, index);
                        break;
                    case ViewTypes.VIEW_TYPE_LABEL_STEPPER_WITH_STRING:
                        //Handle Numeric Stepper View click CallBacks
                        stepperCallBack(viewItemHolder, itemListData,
                                itemPosition, index);
                        break;
                    default:
                        break;
                }
            }
        } else {
            TraceLog.log("Value's array is empty");
        }
    }

    /**
     * @brief Method to handle stepper event callbacks.
     * @param viewItemHolder : List item view holder.
     * @param itemListData : List item data.
     * @param itemPosition : List item position.
     * @param index : Stepper index.
     */
    private void stepperCallBack(ViewHolder viewItemHolder,
                                 final ListData itemListData,
                                 final int itemPosition, final int index) {
        NumericStepper stepper = viewItemHolder.itemView
                .findViewWithTag("stepper_" + index);
        if (null != stepper) {
            stepper.setOnValueChangeListener(new NumericStepper
                    .OnValueChangeListener() {
                @Override
                public void onValueChange(int updatedValue) {
                    getCallBackValue(itemListData, updatedValue, itemPosition, index);
                }
            });
        } else {
            TraceLog.log(VIEW_IS_NULL);
        }
    }

    /**
     * @brief Method to handle switch event callbacks.
     * @param viewItemHolder : List item view holder.
     * @param itemListData : List item data.
     * @param itemPosition : List item position.
     * @param index : Switch button index.
     */
    private void switchCallBack(ViewHolder viewItemHolder,
                                final ListData itemListData,
                                final int itemPosition, final int index) {
        Switch switchButton = viewItemHolder.itemView
                .findViewWithTag("switch_" + index);
        if (null != switchButton) {
            switchButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    getCallBackValue(itemListData, isChecked, itemPosition, index);
                }
            });
        } else {
            TraceLog.log(VIEW_IS_NULL);
        }
    }

    /**
     * @brief Method to handle radio button callbacks.
     * @param viewItemHolder : List item view holder.
     * @param itemListData : List item data.
     * @param itemPosition : List item position.
     * @param index : Radio button index.
     */
    private void radioButtonCallBack(ViewHolder viewItemHolder,
                                     final ListData itemListData,
                                     final int itemPosition, final int index) {
        RadioButton radioButton = viewItemHolder.itemView
                .findViewWithTag("radio_string_data_" + index);
        if (null != radioButton) {
            radioButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        getCallBackValue(itemListData, CommonControlConstants.TRUE,
                                itemPosition, index);
                    }
                }
            });
        } else {
            TraceLog.log(VIEW_IS_NULL);
        }
    }

    /**
     * @brief Method to handle callbacks.
     * @param itemListData : List item data.
     * @param changedValue : Object to set change value.
     * @param itemPosition : List item position.
     * @param index : Component position
     */
    private void getCallBackValue(ListData itemListData, Object changedValue,
                                   int itemPosition, int index) {
        TraceLog.entryLog();
        if (itemListData.getCallbacks()
                .containsKey(ListData.CALLBACK_VALUE_CHANGED)) {
            ReturnModel returnModel = new ReturnModel();
            returnModel.setChangedValue(changedValue);
            returnModel.setListPosition(itemPosition);
            returnModel.setComponentPosition(index);

            Function function = itemListData.getCallbacks()
                    .get(ListData.CALLBACK_VALUE_CHANGED);
            function.apply(returnModel);
        } else {
            TraceLog.log(CALLBACK_VALUE_CHANGED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle item icon event callbacks.
     * @param viewItemHolder : List item view holder.
     * @param itemListData : List item data.
     * @param itemPosition : List item position.
     */
    private void iconClickCallBack(ViewHolder viewItemHolder,
                                   final ListData itemListData, final int itemPosition) {
        for (int index = INDEX_ZERO; index < itemListData.getIcons().length; index++) {
            String tag = "icon_" + index;
            if (null != viewItemHolder.itemView.findViewWithTag(tag)) {
                final int finalIndex = index;
                viewItemHolder.itemView.findViewWithTag(tag)
                        .setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                TraceLog.entryLog();
                                if (itemListData.getCallbacks()
                                        .containsKey(ListData.CALLBACK_VALUE_CHANGED)) {
                                    ReturnModel returnModel = new ReturnModel();
                                    returnModel.setChangedValue(CommonControlConstants.FALSE);
                                    returnModel.setListPosition(itemPosition);
                                    returnModel.setComponentPosition(finalIndex);

                                    Function function = itemListData.getCallbacks()
                                            .get(ListData.CALLBACK_VALUE_CHANGED);
                                    function.apply(returnModel);
                                } else {
                                    TraceLog.log("Single tap callbacks not added");
                                }
                                TraceLog.exitLog();
                            }
                        });
            } else {
                TraceLog.log(VIEW_IS_NULL);
            }
        }

    }

    /**
     * @brief Function which returns the total list item count
     * @return int : Returns the total list count
     */
    @Override
    public int getItemCount() {
        return mListData.size();
    }

    /**
     * @brief Function which returns View Type of the Item
     * @return int : Returns the View Type
     */
    @Override
    public int getItemViewType(int position) {
        return mListData.get(position).getViewType();
    }

    /**
     * @brief Function which returns View Type of the Item
     * @param viewType : View Type of the item.
     * @return int : Layout ID of the item to be displayed.
     */
    public int getAdapterForViewType(int viewType) {
        TraceLog.entryLog();
        int adapter;
        switch (viewType) {
            case ViewTypes.VIEW_TYPE_LABEL:
                adapter = R.layout.label_1_adapter;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_WITH_STRING:
                adapter = R.layout.label_2_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_IMAGE_BUTTON:
                adapter = R.layout.label_1_image_button_1_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_IMAGE_BUTTON_WITH_STRING:
                adapter = R.layout.label_2_image_button_1_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_STEPPER_WITH_STRING:
                adapter = R.layout.label_2_stepper_1_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_2RADIO_WITH_STRING:
                adapter = R.layout.label_3_radiobutton_2_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_3RADIO_WITH_STRING:
                adapter = R.layout.label_4_radiobutton_3_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_SWITCH_WITH_STRING:
                adapter = R.layout.label_1_switch_1_item;
                break;
            case ViewTypes.VIEW_TYPE_LABEL_2SWITCH_WITH_STRING:
                adapter = R.layout.label_3_switch_2_item;
                break;
            default:
                adapter = R.layout.label_1_adapter;
                break;

        }
        TraceLog.exitLog();
        return adapter;
    }


    /**
     * ViewHolder Class for list item.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private View mView;
        private ImageView mImageNext;

        /**
         * Constructor for ViewHolder
         * @param view : List item view
         */
        public ViewHolder(View view) {
            super(view);
            TraceLog.entryLog();
            this.mView = view;
            if (view.findViewById(R.id.image_next) != null) {
                mImageNext = (ImageView) view.findViewById(R.id.image_next);
            }
            TraceLog.exitLog();
        }
    }
}

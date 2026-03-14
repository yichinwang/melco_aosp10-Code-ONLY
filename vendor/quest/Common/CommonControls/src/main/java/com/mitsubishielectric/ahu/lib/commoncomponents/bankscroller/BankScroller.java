/**
 * @file BankScroller.java
 * @brief This class creates a BankScroller button for using  BankScroller
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *          ALL RIGHTS RESERVED
 * @author Sandhya V K
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * This class creates a BankScroller button for using  BankScroller
 */
public class BankScroller extends Fragment implements View.OnClickListener {

    /**
     * Integer instance to store Items per pages
     */
    private static int sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_BUTTON;

    /**
     * String instance to store BankScroller Selected State
     * */
    private static String sBankScrollSelectorDisabled = CommonControlConstants.BANK_SCROLLER_SELETOR_DISABLED;

    /**
     * Instance of LinearLayout
     */
    private LinearLayout mBtnContainer;

    /**
     * Instance of ArrayList to hold button text values
     */
    private ArrayList<String> mButtonArray;

    /**
     * Instance of ArrayList to hold icon values
     */
    private ArrayList<String> mIconArrays = null;

    /**
     * List of Filter Data
     */
    private ArrayList<FilterData> mFilterData;

    /**
     * Instance of hash map to store data
     */
    private HashMap<Integer, ArrayList<FilterData>> mPagesMap;

    /**
     * Instance of ItemClickListener
     */
    private ItemClickListener mOnItemClickListener;

    /**
     * Instance to store selected color
     */
    private String mButtonSelector;

    /**
     * Instance to store selected color
     */
    private String mUpButtonSelector;

    /**
     * Instance to store selected color
     */
    private String mDownButtonSelector;

    /**
     * Instance to store number of pages
     */
    private int mNumberOfPages;

    /**
     * Instance to store current page
     */
    private int mCurrentPage;

    /**
     * String instance to store clicked item
     */
    private String mClickedItem;

    /**
     * Boolean value to store the icon value is present or not
     */
    private boolean mIsButtonTextWithIcon = false;

    /**
     * Common control log instance
     */
    private LogUtility mLogDoginstance;

    /**
     * String value to define Regx used for splitting the view tag
     */
    private String mRegxSetTag = "-/-/-";

    /**
     * ScreenResolution instance to find screen resolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * Integer value to store the Index of the button
     * default value zero
     */
    private int mButtonIndex = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO;

    /**
     * Flag to know String ids are from csv
     */
    private boolean mIsStringId = true;

    /**
     * view instance to holed the root view
     */
    private View mBankScrollRootview;

    /**
     *Variable for BankScroller add  callback
     */
    private IBankScrollerAddListener mBankScrollAddCallback;

    /**
     *Variable to store pre selected button id in on create
     */
    private int mSelectedButtonId = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO;

    /**
     *Variable to store state if any button pre selected
     */
    private boolean mIfButtonPreSelected = false;

    private boolean mIsAutoSelected = false;

    private boolean mPageLoaded = false;

    /**
     *Variable to store Context
     */
    private Context mContext;

    /**
     * Constructor
     */
    public BankScroller() {
        mLogDoginstance = LogUtility.getLogInstance();
    }

    /**
     * @param buttonTitles  : array list of button titles
     * @param buttonSelector : button selector color
     * @return : fragment view
     * @brief Method to create instance of BankScroller
     */
    public static BankScroller getInstance(List<String> buttonTitles,
                                           String buttonSelector, String upButtonSelector, String downButtonSelector) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(CommonControlConstants.BANK_SCROLLER_BUTTON_TITLES, (ArrayList<String>) buttonTitles);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_BUTTON_SELECTOR, buttonSelector);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_UP_BUTTON_SELECTOR, upButtonSelector);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_DOWN_BUTTON_SELECTOR, downButtonSelector);
        BankScroller fragment = new BankScroller();
        fragment.setArguments(bundle);
        fragment.loadDataGlobally((ArrayList<String>) buttonTitles, null);
        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @param buttonTitles  : array list of button titles
     * @param buttonSelector      : defined color
     * @param upButtonSelector : button selector color
     * @param downButtonSelector       : array of icon list
     * @return : fragment view
     * @brief Method to create instance of BankScroller
     */

    public static BankScroller getInstance(List<String> buttonTitles,
                                           String buttonSelector, String upButtonSelector,
                                           String downButtonSelector,
                                           @Nullable int selectedbuttonId) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(CommonControlConstants.BANK_SCROLLER_BUTTON_TITLES, (ArrayList<String>) buttonTitles);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_BUTTON_SELECTOR, buttonSelector);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_UP_BUTTON_SELECTOR, upButtonSelector);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_DOWN_BUTTON_SELECTOR, downButtonSelector);
        bundle.putInt(CommonControlConstants.BANK_SCROLLER_SELECTED_BUTTON_ID, selectedbuttonId);
        BankScroller fragment = new BankScroller();
        fragment.setArguments(bundle);
        fragment.loadDataGlobally((ArrayList<String>) buttonTitles, null);
        TraceLog.exitLog();
        return fragment;
    }

    /**
     * @param buttonTitles  : array list of button titles
     * @param buttonIdsToDisable  : Represent the no of button in a screen
     *                      in 8.4 inch case
     * @return : fragment view
     * @brief Method to create instance of BankScroller
     */
    public static BankScroller getInstance(List<String> buttonTitles,
                                           String buttonSelector, String upButtonSelector,
                                           String downButtonSelector, List<Integer> buttonIdsToDisable) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(CommonControlConstants.BANK_SCROLLER_BUTTON_TITLES,
                (ArrayList<String>) buttonTitles);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_BUTTON_SELECTOR, buttonSelector);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_UP_BUTTON_SELECTOR, upButtonSelector);
        bundle.putString(CommonControlConstants.BANK_SCROLLER_DOWN_BUTTON_SELECTOR, downButtonSelector);
        bundle.putIntegerArrayList(CommonControlConstants.BANK_SCROLLER_BTN_IDS_TO_DISABLE,
                (ArrayList<Integer>) buttonIdsToDisable);
        BankScroller fragment = new BankScroller();
        fragment.setArguments(bundle);
        fragment.loadDataGlobally((ArrayList<String>) buttonTitles, null);
        TraceLog.exitLog();
        return fragment;
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mContext = context;
    }

    /**
     * @param listener : instance of ItemClick Listener
     * @brief Method to set item click listener
     */
    public void setClickListener(ItemClickListener listener) {
        mOnItemClickListener = listener;
    }

    /**
     * @brief Method to unRegister item click listener
     */
    public void unRegisterClickListener() {
        mOnItemClickListener = null;
    }

    /**
     * @param inflater           : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View Return the View for the fragment's UI, or null.
     * @brief Method invoked when fragment view is created.
     */

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mBankScrollRootview = inflater.inflate(R.layout.fragment_bank_scroll_button, container, false);
        // setting most used selector as default value to avoid crash while testing.
        mButtonSelector = "app_grp_vtl_arr_start_bt_bg";
        mUpButtonSelector = "app_grp_vtl_arr_start_bt_bg";
        mDownButtonSelector = "app_grp_vtl_arr_end_bt_bg";
        Bundle bundleArgs = getArguments();
        if (bundleArgs != null) {
            mButtonArray = bundleArgs.getStringArrayList(CommonControlConstants.BANK_SCROLLER_BUTTON_TITLES);
            mButtonSelector = (String) bundleArgs.get(CommonControlConstants.BANK_SCROLLER_BUTTON_SELECTOR);
            mUpButtonSelector = (String) bundleArgs.get(CommonControlConstants.BANK_SCROLLER_UP_BUTTON_SELECTOR);
            mDownButtonSelector = (String) bundleArgs.get(CommonControlConstants.BANK_SCROLLER_DOWN_BUTTON_SELECTOR);
            mSelectedButtonId  = bundleArgs.getInt(CommonControlConstants.BANK_SCROLLER_SELECTED_BUTTON_ID);
            loadDataGlobally(mButtonArray, null);
            if (mSelectedButtonId != CommonControlConstants.BANK_SCROLLER_INDEX_ZERO) {
                mIfButtonPreSelected = true;
            } else {
                mIfButtonPreSelected = false;
            }
            if (null != mIconArrays) {
                mIsButtonTextWithIcon = true;
                sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_IMG_BUTTON;
            }
            ArrayList<Integer> mButtonIdsToDisable = bundleArgs.getIntegerArrayList(CommonControlConstants
                    .BANK_SCROLLER_BTN_IDS_TO_DISABLE);
            if (mButtonIdsToDisable != null) {
                disableButtons(mButtonIdsToDisable);
            }
        }
        init(mBankScrollRootview);
        TraceLog.exitLog();
        return mBankScrollRootview;
    }

    /**
     * @brief Lifecycle method for Fragment
     * @param view - View
     * @param savedInstanceState Bundle
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (null != mBankScrollAddCallback) {
            mBankScrollAddCallback.onBankScrollerAdded();
        }
    }

    /**
     * @param view : View for the fragment's UI
     * @brief Method to use to init the view
     */
    private void init(View view) {
        TraceLog.entryLog();
        mBtnContainer = view.findViewById(R.id.button_container);
        mScreenResolution = ScreenResolution.getInstance(getActivity());
        setNoOfButtons();
        loadData();
        TraceLog.exitLog();
    }

    /**
     * @brief : Method for setting number of items per page based on screen re
     */
    private void setNoOfButtons() {
        TraceLog.entryLog();
        if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (mIsButtonTextWithIcon) {
                sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_IMG_BUTTON;
            } else {
                sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_EIGHT_POINT_FOUR_BUTTON;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the page with the current data
     */
    private void loadData() {
        TraceLog.entryLog();
        mPagesMap = getFilteredData();
        mCurrentPage = CommonControlConstants.BANK_SCROLLER_START;
        mNumberOfPages = mPagesMap.size();
        mLogDoginstance.info(CommonControlLoggerConstants.BANK_SCROLL_LOAD_DATA,
                new Integer[]{mCurrentPage, mNumberOfPages});
        if (mIfButtonPreSelected) {
            setBankButtonSelected(mSelectedButtonId);
        } else {
            loadPage(CommonControlConstants.BANK_SCROLLER_START);
        }
        TraceLog.exitLog();
    }

    /**
     * @param page : number of page
     * @brief Method to load the view as per the current data
     */
    private void loadPage(int page) {
        TraceLog.entryLog();
        mBtnContainer.removeAllViews();
        setUpButtonVisibility(page);
        View view;
        TextView buttonTitle;
        boolean autoClicked = false;
        View selector;
        ArrayList<FilterData> data = mPagesMap.get(page);
        if (data != null && isAdded()) {
            for (int index = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; index < data.size(); index++) {
                if (index < data.size()) {
                    mPageLoaded = true;
                    if (mIsButtonTextWithIcon) {
                        view = getView(R.layout.bank_scroll_button_with_image);
                    } else {
                        view = getView(R.layout.bank_scroll_button_with_text);
                    }
                    mLogDoginstance.info(CommonControlLoggerConstants.BANK_SCROLL_LOAD_PAGE_IS_BTN_TEXT_WITH_ICON,
                            mIsButtonTextWithIcon);
                    LinearLayout.LayoutParams params = new LinearLayout
                            .LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (int) getResources()
                            .getDimension(R.dimen.bank_scroll_txt_view_layout_height));
                    //removing margin top from 1st item in 1st page
                    if (page == CommonControlConstants.BANK_SCROLLER_START && index
                            == CommonControlConstants.BANK_SCROLLER_INDEX_ZERO) {
                        params.setMarginStart((int) getResources()
                                .getDimension(R.dimen.bank_scroll_layout_margin_start));
                    } else {
                        params.topMargin = (int) getResources()
                                .getDimension(R.dimen.bank_scroll_layout_margin_top);
                        params.setMarginStart((int) getResources()
                                .getDimension(R.dimen.bank_scroll_layout_margin_start));
                    }
                    view.setLayoutParams(params);
                    if (null == data.get(index)) {
                        view.setVisibility(View.INVISIBLE);
                    } else {
                        if (data.get(index).getTextViewHead() == null) {
                            view.setVisibility(View.INVISIBLE);
                        } else {
                            buttonTitle = view.findViewById(R.id.text_button);
                            if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                    || mScreenResolution.getScreenSize()
                                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                                selector = view.findViewById(R.id.rl_bank_scroll_button_container);
                                setBackground(mButtonSelector, selector);
                                if (mFilterData.get(data.get(index).getIndex()).getEnableButton()) {
                                    setBackground(mButtonSelector, selector);
                                    view.findViewById(R.id.text_button).setEnabled(true);
                                    view.setSoundEffectsEnabled(true);
                                } else {
                                    /**
                                     * edit to set enable disable button background
                                     * */
                                    setBackground(mButtonSelector + sBankScrollSelectorDisabled, selector);
                                    view.findViewById(R.id.text_button).setEnabled(false);
                                    view.setSoundEffectsEnabled(false);
                                }

                            } else {
                                setBackground(mButtonSelector, view);
                                if (mFilterData.get(data.get(index).getIndex()).getEnableButton()) {
                                    /**
                                     * edit to set enable disable button background
                                     * */
                                    setBackground(mButtonSelector, view);
                                    view.findViewById(R.id.text_button).setEnabled(true);
                                    view.setSoundEffectsEnabled(true);
                                } else {
                                    /**
                                     * edit to set enable disable button background
                                     * */
                                    setBackground(mButtonSelector + sBankScrollSelectorDisabled, view);
                                    view.findViewById(R.id.text_button).setEnabled(false);
                                    view.setSoundEffectsEnabled(false);
                                }

                            }

                            if (mIsStringId) {
                                buttonTitle.setText(Utils.getStringResource(getActivity().getApplicationContext(),
                                        data.get(index).getTextViewHead()));
                            } else {
                                buttonTitle.setText(data.get(index).getTextViewHead());
                            }

                            view.setTag(data.get(index).getTextViewHead() + mRegxSetTag + data.get(index).getIndex());
                            view.setOnClickListener(this);
                        }
                    }
                    mBtnContainer.addView(view);
                    if (!autoClicked && ((data.get(index) != null && data.get(index).getTextViewHead()
                            .equals(mClickedItem))
                            || (mClickedItem == null && page == CommonControlConstants.BANK_SCROLLER_START))) {
                        autoClicked = true;
                        if (mIfButtonPreSelected) {
                            if (mSelectedButtonId != 0) {
                                mIfButtonPreSelected = true;
                            }
                        } else {
                            String tag = (String) view.getTag();
                            String[] parts = tag.split(mRegxSetTag);
                            String textViewHead = parts[0];
                            mIsAutoSelected = true;
                            onClick(view);
                        }
                    } else {
                        /**
                         * Auto click not executed.
                         */
                    }
                }
            }
        } else {
            /**
             * Handle the case with no data here
             */
        }
        setDownButtonVisibility(page);
        TraceLog.exitLog();
    }

    /**
     * @param index : index of the button
     * @brief Method to use to set visibility of up button
     */
    private void setUpButtonVisibility(int index) {
        TraceLog.entryLog();
        mLogDoginstance.info(CommonControlLoggerConstants.BANK_SCROLL_SET_UP_BUTTON_VISIBILITY_INDEX,
                index);
        if (index > CommonControlConstants.BANK_SCROLLER_START && isAdded()) {
            addUpButton();
        }
        TraceLog.exitLog();
    }

    /**
     * @param index : index of the button
     * @brief Method to use to set visibility of dowm button
     */
    private void setDownButtonVisibility(int index) {
        TraceLog.entryLog();
        mLogDoginstance.info(CommonControlLoggerConstants.BANK_SCROLL_SET_DOWN_BUTTON_VISIBILITY_INDEX,
                index);
        if (index != mNumberOfPages && isAdded()) {
            addDownButton();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Register for BankScroller addListener
     * @param bankScrollerAddListener : BankScroller Add Listener
     */
    public void setBankScrollerAddListener(IBankScrollerAddListener bankScrollerAddListener) {
        mBankScrollAddCallback = bankScrollerAddListener;
    }

    /**
     * @brief : UnRegister for BankScroller addListener
     */
    public void unRegisterBankScrollerAddListener() {
        mBankScrollAddCallback = null;
    }

    /**
     * @brief Method to use to add the up button
     */
    private void addUpButton() {
        TraceLog.entryLog();
        View upBtn = getView(R.layout.bank_scroll_up_button_container);
        setBackground(mUpButtonSelector, upBtn);
        mBtnContainer.addView(upBtn);
        LinearLayout.LayoutParams params = new LinearLayout
                .LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                (int) getResources().getDimension(R.dimen.bank_scroll_txt_view_layout_height));
        params.setMarginStart((int) getResources().getDimension(R.dimen.bank_scroll_layout_margin_start));
        upBtn.setLayoutParams(params);
        upBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                --mCurrentPage;
                loadPage(mCurrentPage);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to use to add the down button
     */
    private void addDownButton() {
        TraceLog.entryLog();
        View downBtn = getView(R.layout.bank_scroll_down_button_container);
        setBackground(mDownButtonSelector, downBtn);
        mBtnContainer.addView(downBtn);
        LinearLayout.LayoutParams params = new LinearLayout
                .LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                (int) getResources().getDimension(R.dimen.bank_scroll_txt_view_layout_height));
        params.topMargin = (int) getResources().getDimension(R.dimen.bank_scroll_layout_margin_top);
        params.setMarginStart((int) getResources().getDimension(R.dimen.bank_scroll_layout_margin_start));
        downBtn.setLayoutParams(params);
        downBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ++mCurrentPage;
                loadPage(mCurrentPage);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @param id : Id of the current view
     * @return current view
     * @brief Method use to get current view
     */
    private View getView(int id) {
        TraceLog.entryLog();
        View view = LayoutInflater.from(mContext).inflate(
                id, null);

        TraceLog.exitLog();
        return view;
    }

    /**
     * @param selector : Color to be set
     * @param view  : current view
     * @brief Method to set the background color of the view
     */
    private void setBackground(String selector, View view) {
        TraceLog.entryLog();
        if (view != null) {
            view.setBackground(Utils.getDrawableResource(mContext, selector));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the selector color of a view
     */
    private void resetColor() {
        TraceLog.entryLog();
        View view;
        for (int i = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; i < mBtnContainer.getChildCount(); i++) {
            if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view = mBtnContainer.getChildAt(i).findViewById(R.id.rl_bank_scroll_button_container);
                splitTag(view, i);
            } else {
                view = mBtnContainer.getChildAt(i).findViewById(R.id.rl_bank_scroll_item_container);
                splitTag(view, i);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to split tag
     */
    private void splitTag(View view, int i) {
        if (view != null) {
            String tag = (String) mBtnContainer.getChildAt(i).getTag();
            if (tag != null) {
                String[] parts = tag.split(mRegxSetTag);
                int index = Integer.parseInt(parts[1]);
                if (mFilterData.get(index).getEnableButton()) {
                    view.setSelected(false);
                    setBackground(mButtonSelector, view);
                } else {
                    view.setSelected(false);
                    setBackground(mButtonSelector + sBankScrollSelectorDisabled, view);
                }
            }
        }
    }

    /**
     * @brief Method to mark a button selected
     * @param buttonIndex : index of the button to be marked
     */
    public void setBankButtonSelected(int buttonIndex) {
        TraceLog.entryLog();
        ArrayList<FilterData> data = null;
        if (mPagesMap != null) {
            for (int pageNumber = CommonControlConstants.BANK_SCROLLER_INDEX_ONE;
                 pageNumber <= mPagesMap.size(); pageNumber++) {
                data = mPagesMap.get(pageNumber);
                for (FilterData filterData : data) {
                    if (filterData != null && filterData.getIndex() == buttonIndex) {
                        if (mCurrentPage == pageNumber && mPageLoaded) {
                            performButtonClick(buttonIndex);
                        } else {
                            mCurrentPage = pageNumber;
                            loadPage(mCurrentPage);
                            performButtonClick(buttonIndex);
                        }
                        return;
                    }
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform click of a specific button
     * @param buttonIndex : index of the button for click
     */
    private void performButtonClick(int buttonIndex) {
        TraceLog.entryLog();
        View buttonViews;
        int selectedIndex = CommonControlConstants.BANK_SCROLLER_INDEX_RESET;
        for (int i = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; i < mBtnContainer.getChildCount(); i++) {
            buttonViews = mBtnContainer.getChildAt(i);
            if (buttonViews != null && buttonViews.getTag() != null) {

                String[] parts = ((String) buttonViews.getTag()).split(mRegxSetTag);
                selectedIndex = Integer.parseInt(parts[1]);
            }
            if (selectedIndex == buttonIndex) {
                mIsAutoSelected = true;
                onClick(buttonViews);
                return;
            }

        }
        TraceLog.exitLog();
    }


    /**
     * @param titles : button Titles list
     * @param icons  : Button Icons list
     * @brief Method to load FilterData fro the list.
     */
    private void loadDataGlobally(ArrayList<String> titles, ArrayList<String> icons) {
        TraceLog.entryLog();
        if (mFilterData == null) {
            mFilterData = new ArrayList<>();
        } else {
            mFilterData.clear();
        }
        for (int index = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; index < titles.size(); index++) {
            if (icons != null) {
                mFilterData.add(new FilterData(titles.get(index), icons.get(index), index));
            } else {
                mFilterData.add(new FilterData(titles.get(index), null, index));

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @return instance of hashmap
     * @brief Method to set the data to to the view
     */
    private HashMap<Integer, ArrayList<FilterData>> getFilteredData() {
        TraceLog.entryLog();
        mButtonIndex = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO;
        HashMap<Integer, ArrayList<FilterData>> pagesMap = new HashMap<>();
        ArrayList<String> titles = new ArrayList<>();
        ArrayList<String> icons = new ArrayList<>();
        if (mButtonArray != null) {
            titles.addAll(mButtonArray);
        }
        if (mIsButtonTextWithIcon) {
            icons.addAll(mIconArrays);
        }
        int firstPageButtonCount;
        int firstPageButtonCountWithImage;
        if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            firstPageButtonCount = CommonControlConstants.BANK_SCROLL_FIRST_PAGE_SIZE_FOR_EIGHT_POINT_FOUR_BUTTON;
            firstPageButtonCountWithImage =
                    CommonControlConstants.BANK_SCROLL_FIRST_PAGE_SIZE_IMG_BTN_FOR_EIGHT_POINT_FOUR;
        } else {
            firstPageButtonCount = CommonControlConstants.BANK_SCROLL_FIRST_PAGE_SIZE_BTN;
            firstPageButtonCountWithImage = CommonControlConstants.BANK_SCROLL_FIRST_PAGE_SIZE_IMG_BTN;
        }

        int scrollStart = CommonControlConstants.BANK_SCROLLER_START;
        ArrayList<FilterData> filterData = new ArrayList<>();

        if (titles != null && titles.size() == firstPageButtonCount) {
            if (filterData != null) {
                for (int index = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; index < titles.size(); index++) {
                    if (!mIsButtonTextWithIcon) {
                        filterData.add(new FilterData(titles.get(index), null, index));
                        pagesMap.put(scrollStart, filterData);
                    }
                }
            }
        } else if (titles != null && titles.size() == firstPageButtonCountWithImage
                && icons.size() == firstPageButtonCountWithImage) {
            if (filterData != null) {
                for (int index = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; index < titles.size(); index++) {
                    if (mIsButtonTextWithIcon) {
                        filterData.add(new FilterData(titles.get(index), icons.get(index), index));
                        pagesMap.put(scrollStart, filterData);
                    }
                }
            }
        } else {
            for (int index = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; index < titles.size(); index++) {
                if (filterData == null) {
                    filterData = new ArrayList<>();
                }
                if (scrollStart == CommonControlConstants.BANK_SCROLLER_START) {
                    if (mIsButtonTextWithIcon) {
                        filterData.add(new FilterData(titles.get(index), icons.get(index), mButtonIndex));
                        icons.remove(index);
                    } else {
                        filterData.add(new FilterData(titles.get(index), null, mButtonIndex));
                        TraceLog.log(Log.INFO, "getFilteredData", "sFilterData size "
                                + filterData.size());
                    }
                    titles.remove(index);
                    if (titles.isEmpty()) {
                        pagesMap.put(scrollStart, filterData);
                        filterData = null;
                        ++scrollStart;
                    } else {
                        if (filterData.size() == sBankScrollPageSize) {
                            pagesMap.put(scrollStart, filterData);
                            filterData = null;
                            ++scrollStart;
                        }
                    }
                } else {
                    if (mIsButtonTextWithIcon) {
                        filterData.add(new FilterData(titles.get(index), icons.get(index), mButtonIndex));
                        icons.remove(index);
                    } else {
                        filterData.add(new FilterData(titles.get(index), null, mButtonIndex));
                    }
                    titles.remove(index);
                    if (titles.isEmpty()) {
                        pagesMap.put(scrollStart, filterData);
                        ++scrollStart;
                    } else {
                        if (filterData.size() == sBankScrollPageSize
                                - CommonControlConstants.BANK_SCROLLER_INDEX_ONE) {
                            pagesMap.put(scrollStart, filterData);
                            filterData = null;
                            ++scrollStart;
                        }
                    }
                }
                mButtonIndex++;
                index = CommonControlConstants.BANK_SCROLLER_INDEX_RESET;
            }
        }
        ArrayList<FilterData> lastItem = pagesMap.get(scrollStart - CommonControlConstants.BANK_SCROLLER_INDEX_ONE);
        if (lastItem != null) {
            if (lastItem.size() == CommonControlConstants.BANK_SCROLLER_INDEX_ONE
                    && pagesMap.size() > CommonControlConstants.BANK_SCROLLER_INDEX_TWO) {
                pagesMap.remove(pagesMap.get(scrollStart - CommonControlConstants.BANK_SCROLLER_INDEX_ONE));
                ArrayList<FilterData> secondLastItem
                        = pagesMap.get(scrollStart - CommonControlConstants.BANK_SCROLLER_INDEX_TWO);
                secondLastItem.addAll(lastItem);
                pagesMap.put(scrollStart - CommonControlConstants.BANK_SCROLLER_INDEX_TWO, secondLastItem);
                pagesMap.remove(scrollStart - CommonControlConstants.BANK_SCROLLER_INDEX_ONE);
            } else if (lastItem.size() < sBankScrollPageSize) {
                int limit = sBankScrollPageSize - lastItem.size();
                for (int index = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO; index < limit; index++) {
                    lastItem.add(null);
                }
                pagesMap.put(scrollStart - CommonControlConstants.BANK_SCROLLER_INDEX_ONE, lastItem);
            } else {
                /**
                 * Handle the case with no last item here
                 */
            }
        } else {
            /**
             * Handle the case with no last item here
             */
        }
        TraceLog.exitLog();
        return pagesMap;
    }

    /**
     * @param view : clickable view
     * @brief Method to onClick item
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        String tag = (String) view.getTag();
        String[] parts = tag.split(mRegxSetTag);
        String textViewHead = parts[0];
        int index = Integer.parseInt(parts[1]);
        if (mFilterData.get(index).getEnableButton()) {
            /**
             * edit to set enable disable button background
             * */

            mClickedItem = textViewHead;
            resetColor();

            if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                View v = view.findViewById(R.id.rl_bank_scroll_button_container);
                if (v != null) {
                    v.setSelected(true);
                }
            } else {
                View v = view.findViewById(R.id.btn_selector);
                View v1 = view.findViewById(R.id.rl_bank_scroll_item_container);

                v.setSelected(true);
                v1.setSelected(true);
            }

            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(textViewHead);
                mOnItemClickListener.onItemClick(textViewHead, index);
                mOnItemClickListener.onItemClick(mIsAutoSelected, textViewHead, index);
                mIsAutoSelected = false;
            }
        } else {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(textViewHead, index, true);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * Interface to pass the click event
     */
    public interface ItemClickListener {
        /**
         * @param item : String to pass the item to be click
         * @brief Method to Item Clickk listener
         * @brief Method to Item Clickk listener
         */
        void onItemClick(String item);

        /**
         * @param item  : String to pass the item to be click
         * @param index : Index of the item
         * @brief Method to Item Clickk listener
         */
        default void onItemClick(String item, int index) {
        }

        /**
         * @param item  : String to pass the item to be click
         * @param index : Index of the item
         * @param isDisabled : to identify the disabled function click
         * @brief Method to Item Click listener
         */
        default void onItemClick(String item, int index, boolean isDisabled) {
        }

        /**
         * @param item           : String to pass the item to be click
         * @param index          : Index of the item
         * @param isAutoSelected : to notify the button selection by bankscroll
         *                       or user true - selected by bankscroll
         *                       false - by user
         * @brief Method to Item Clickk listener
         */
        default void onItemClick(boolean isAutoSelected, String item, int index) {
        }


    }

    /**
     * @brief : Method to set a button Enable
     *
     * @param index : index of the button
     *              true - enable
     *              false - disable
     */
    public void setButtonEnable(int index) {
        if (mFilterData != null) {
            FilterData data = mFilterData.get(index);
            data.setEnableButton(true);
            mFilterData.set(index, data);
            if (mPagesMap != null) {
                loadPage(mCurrentPage);
            }
        }
    }

    /**
     * @brief : Method to set a list of button Enable
     *
     * @param buttonIndexIds : index of the button
     *              true - enable
     *              false - disable
     */
    public void setButtonEnable(ArrayList<Integer> buttonIndexIds) {
        if (mFilterData != null && buttonIndexIds != null) {
            FilterData data;
            for (int i = 0; i < buttonIndexIds.size(); i++) {
                try {
                    data = mFilterData.get(buttonIndexIds.get(i));
                    data.setEnableButton(true);
                    mFilterData.set(buttonIndexIds.get(i), data);
                } catch (Exception e) {
                    mLogDoginstance.info(CommonControlLoggerConstants.BANKSCROLL_EXCEPTION_SET_ENABLE_BUTTONS,
                            e.getMessage());
                }
            }
            if (mPagesMap != null) {
                loadPage(mCurrentPage);
            }
        }
    }

    /**
     * @brief : Method to set a button Disable
     *
     * @param index : index of the button
     *              true - enable
     *              false - disable
     */
    public void setButtonDisable(int index) {
        if (mFilterData != null) {
            FilterData data = mFilterData.get(index);
            data.setEnableButton(false);
            mFilterData.set(index, data);
            if (mPagesMap != null) {
                loadPage(mCurrentPage);
            }

        }
    }


    /**
     * @brief : Method to set a list of button Disable
     *
     * @param buttonIndexIds : index of the button
     *              true - enable
     *              false - disable
     */
    public void setButtonDisable(ArrayList<Integer> buttonIndexIds) {
        if (mFilterData != null) {
            FilterData data;
            try {
                for (int i = 0; i < buttonIndexIds.size(); i++) {
                    if (mFilterData.size() < buttonIndexIds.get(i)) {
                        data = mFilterData.get(buttonIndexIds.get(i));
                        data.setEnableButton(false);
                        mFilterData.set(buttonIndexIds.get(i), data);
                    } else {
                        TraceLog.log(Log.INFO, CommonControlConstants.TAG,
                                "buttonIndexIds id out of bound");
                    }
                }
            } catch (IndexOutOfBoundsException ex) {
                TraceLog.exceptionLog("setButtonDisable_exception ", ex);
            }

            if (mPagesMap != null) {
                loadPage(mCurrentPage);
            }
        }
    }



    /**
     * @brief : Method to set a list of button Disable
     *
     * @param buttonIndexIdsToEnable : index of the button
     *              true - enable
     *              false - disable
     */
    public void setButtonEnableDisable(ArrayList<Integer> buttonIndexIdsToEnable,
                                       ArrayList<Integer> buttonIndexIdsToDisable) {
        if (mFilterData != null) {
            FilterData data;
            if (!buttonIndexIdsToEnable.isEmpty()) {
                for (int i = 0; i < buttonIndexIdsToEnable.size(); i++) {
                    data = mFilterData.get(buttonIndexIdsToEnable.get(i));
                    data.setEnableButton(true);
                    mFilterData.set(buttonIndexIdsToEnable.get(i), data);
                }
            }
            if (!buttonIndexIdsToDisable.isEmpty()) {
                for (int i = 0; i < buttonIndexIdsToDisable.size(); i++) {
                    data = mFilterData.get(buttonIndexIdsToDisable.get(i));
                    data.setEnableButton(false);
                    mFilterData.set(buttonIndexIdsToDisable.get(i), data);
                }
            }
            if (mPagesMap != null) {
                loadPage(mCurrentPage);
            }

        }
    }


    /**
     * @brief : Method to set a list of button Disable
     *
     * @param buttonIndexIds : index of the button
     *              true - enable
     *              false - disable
     */
    private void disableButtons(ArrayList<Integer> buttonIndexIds) {
        if (mFilterData != null) {
            FilterData data;
            for (int i = 0; i < buttonIndexIds.size(); i++) {
                data = mFilterData.get(buttonIndexIds.get(i));
                data.setEnableButton(false);
                mFilterData.set(buttonIndexIds.get(i), data);
            }
        }
    }

    /**
     * Get String id flag
     */
    public boolean getIsStringId() {
        return mIsStringId;
    }

    /**
     * @param isStringId Is supplied String is Id or Value
     * @brief Set String id flag
     */
    public void setIsStringId(boolean isStringId) {
        this.mIsStringId = isStringId;
    }

    /**
     * @param buttonTitles  : array list of button titles
     * @brief Method to update BankScroller data.
     */
    public void updateData(ArrayList<String> buttonTitles,
                           String buttonSelector, String upButtonSelector, String downButtonSelector,
                           int selectedButtonId) {
        mSelectedButtonId = selectedButtonId;
        mButtonIndex = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO;
        loadDataGlobally(buttonTitles, null);
        if (!mButtonArray.isEmpty()) {
            mButtonArray.clear();
        }
        if (mIconArrays != null) {
            mIconArrays.clear();
        }
        if (mPagesMap != null) {
            mPagesMap.clear();
        }
        mButtonArray.addAll(buttonTitles);
        mButtonSelector = buttonSelector;
        mUpButtonSelector = upButtonSelector;
        mDownButtonSelector = downButtonSelector;
        if (null != mIconArrays) {
            mIsButtonTextWithIcon = true;
            sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_IMG_BUTTON;
        }
        if (mBankScrollRootview != null) {
            init(mBankScrollRootview);
            performButtonClick(selectedButtonId);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "Bank scroll updateData view is NUll");
        }
    }

    /**
     * @param buttonTitles  : array list of button titles
     * @brief Method to update BankScroller data.
     */
    public void updateData(ArrayList<String> buttonTitles, ArrayList<Integer> buttonIndexIds,
                           String buttonSelector, String upButtonSelector, String downButtonSelector,
                           int selectedButtonId) {
        mSelectedButtonId = selectedButtonId;
        mButtonIndex = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO;
        loadDataGlobally(buttonTitles, null);
        if (!mButtonArray.isEmpty()) {
            mButtonArray.clear();
        }
        if (mIconArrays != null) {
            mIconArrays.clear();
        }
        if (mPagesMap != null) {
            mPagesMap.clear();
        }
        mButtonArray.addAll(buttonTitles);
        mButtonSelector = buttonSelector;
        mUpButtonSelector = upButtonSelector;
        mDownButtonSelector = downButtonSelector;
        if (null != mIconArrays) {
            mIsButtonTextWithIcon = true;
            sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_IMG_BUTTON;
        }
        disableButtons(buttonIndexIds);
        if (mBankScrollRootview != null) {
            init(mBankScrollRootview);
            performButtonClick(selectedButtonId);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "Bank scroll updateData view is NUll");
        }
    }

    /**
     * @param buttonTitles  : array list of button titles
     * @brief Method to update BankScroller data.
     */
    public void updateData(ArrayList<String> buttonTitles,
                           String buttonSelector, String upButtonSelector, String downButtonSelector) {
        mButtonIndex = CommonControlConstants.BANK_SCROLLER_INDEX_ZERO;
        loadDataGlobally(buttonTitles, null);
        if (!mButtonArray.isEmpty()) {
            mButtonArray.clear();
        }
        if (mIconArrays != null) {
            mIconArrays.clear();
        }
        if (mPagesMap != null) {
            mPagesMap.clear();
        }
        mButtonArray.addAll(buttonTitles);
        mButtonSelector = buttonSelector;
        mUpButtonSelector = upButtonSelector;
        mDownButtonSelector = downButtonSelector;
        if (null != mIconArrays) {
            mIsButtonTextWithIcon = true;
            sBankScrollPageSize = CommonControlConstants.BANK_SCROLL_PER_PAGE_SIZE_FOR_IMG_BUTTON;
        }

        if (mBankScrollRootview != null) {
            init(mBankScrollRootview);
        } else {
            /** handle the case were no view is available
             */
        }
    }

    /**
     * @brief Method to update BankScroller data.
     */
    public void notifyLanguageChange() {
        TraceLog.entryLog();
        ArrayList<FilterData> data = null;
        if (mPageLoaded) {
            if (mClickedItem != null) {
                for (int pageNumber = CommonControlConstants.BANK_SCROLLER_INDEX_ONE;
                     pageNumber <= mPagesMap.size(); pageNumber++) {
                    data = mPagesMap.get(pageNumber);
                    for (FilterData filterData : data) {
                        if (filterData != null && filterData.getTextViewHead().equals(mClickedItem)) {
                            mCurrentPage = pageNumber;
                            loadPage(mCurrentPage);
                            performButtonClick(filterData.getIndex());
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback interface for BankScroll  add.
     */
    public interface IBankScrollerAddListener {
        /**
         * @brief This method will be called when the BankScroll view has created.
         */
        void onBankScrollerAdded();
    }
}
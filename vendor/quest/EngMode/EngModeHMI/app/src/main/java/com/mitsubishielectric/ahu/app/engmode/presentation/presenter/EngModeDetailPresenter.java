/**
 * @file       EngModeDetailPresenter.java
 * @brief      EngModeDetailPresenter This class act as a interface between
 *             EngModeDetailFragment and  EngModeDetailModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.AlertDialog;
import android.os.Handler;
import android.os.RemoteException;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.IEngModeDetailModelNotify;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.IEngModeDetailView;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief EngModeDetailPresenter class act as a interface between
 *        EngModeDetailFragment and  EngModeDetailModel.
 */
public class EngModeDetailPresenter implements IEngModeDetailPresenter,
        IEngModeDetailModelNotify {

    /**
     * Instance of EngModeListItem arraylist.
     */
    private ArrayList<Integer> mEngModeDetailsHistory = new ArrayList<>();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of FragmentActivity context.
     */
    private FragmentActivity mContext;

    /**
     * Instance of EngModeDetailView interface.
     */
    private IEngModeDetailView mEngModeDetailView;

    /**
     * Instance of EngModeDetailModel class.
     */
    private EngModeDetailModel mEngModeDetailModel;

    /**
     * Instance of EngModeListItem arraylist.
     */
    private List<EngModeListItem> mEngModeDetailListItems = new ArrayList<>();

    private AlertDialog.Builder mDialogBuilder;

    private AlertDialog mAlertDialog;

    private ProgressBar mProgressBar;

    private View mTransview;

    private Button mOkButton;

    private Button mCancelButton;

    private RelativeLayout mLayout;

    /**
     * @brief Constructor of EngModeDetailPresenter.
     * @param engModeDetailView : Instance of IEngModeDetailView.
     */
    public EngModeDetailPresenter(IEngModeDetailView engModeDetailView) {
        entryLog();

        this.mEngModeDetailView = engModeDetailView;
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModeDetailModel = new EngModeDetailModel();
        mEngModeDetailModel.addPresenterListener(EngModeDetailPresenter.this);

        TraceLog.exitLog();
    }

    /**
     * @brief Function to load EngMode details list.
     * @param context : Context of FragmentActivity
     */
    @Override
    public void loadEngModeDetailList(FragmentActivity context) {
        this.mContext = context;
        entryLog();
        int propertyId = mEngModeDetailModel.getActiveEngModeDetailId();
        mEngModeDetailsHistory.add(propertyId);
        if (propertyId >= 0) {
            mEngModeDetailListItems = mEngModeDetailModel.getEngModeDetailList(propertyId,
                    mContext);
            mEngModeDetailView.updateEngModeDetailList(mEngModeDetailListItems);
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_PRESENTER_PROPERTYID_INVALID);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to start observer to listen for  property change.
     */
    @Override
    public void startObserver() {
        mEngModeDetailModel.startObserving();
    }

    /**
     * @brief Method to stop observer to listen for  property change.
     */
    @Override
    public void stopObserver() {
        mEngModeDetailModel.stopObserving();
    }

    /**
     * @brief Called when there is a change toggle button bool.
     * @param position : int index of the List item.
     * @param isChecked : boolean value for the toggle button.
     */
    @Override
    public void onToggleButtonClicked(int position, boolean isChecked) {
        entryLog();
        EngModeListItem engModeListItem =  mEngModeDetailListItems.get(position);
        mEngModeDetailModel.setEngModeToggleStatus(engModeListItem.getPropertyId(), isChecked);
    }

    /**
     * @brief Method to invoke when property is changed.
     * @param engModeDetailListItems : ArrayList EngMode Detail List.
     */
    @Override
    public void onEngModePropertyChanged(List<EngModeListItem>
                                                  engModeDetailListItems) {
        entryLog();
        //Set clickable false for current EngMode Id.
        if (mEngModeDetailModel.getActiveViewId() == EngModeHmiConstants.EngModeViewId
                .ENG_MODE_DETAIL_LIST_VIEW) {
            mEngModeDetailView.updateChangedEngModeDetails(engModeDetailListItems);
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_PRESENTER_INVALID_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load detail sub list of EngMode.
     * @param position : index of EngMode main list.
     */
    @Override
    public void loadEngModeDetailSubList(int position) {
        entryLog();
        if (mEngModeDetailListItems != null) {
            int selectedId = mEngModeDetailListItems.get(position).getPropertyId();
            switch (selectedId) {
                case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_BLACK_RASTER:
                case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP:
                case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_WHITE_RASTER:
                case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_Y_RAMP:
                case EngModeHmiConstants
                        .EngModeMainList.DISPLAY_SCREENTEST_ONE_DOT_OBLIQUE_LINE_AND_SQUARE_LINE:
                    mEngModeDetailView.showScreen(selectedId);
                    break;
                default:
                    mEngModeDetailsHistory.add(selectedId);
                    mEngModeDetailListItems = mEngModeDetailModel
                            .getEngModeDetailList(selectedId, mContext);
                    mEngModeDetailView.updateListDetails(mEngModeDetailListItems);
                    break;
            }
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_PRESENTER_ENGMODE_DETAIL_LIST_ITEM_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to download or restore.
     * @param position : EngMode propertyId.
     */
    @Override
    public void downloadOrRestoreData(int position) {
        entryLog();
        if (mEngModeDetailModel.isUsbAvailable()) {
            mEngModeDetailView.showProgressBar();
            int propertyId = mEngModeDetailListItems.get(position).getPropertyId();
            String propertyValue = mEngModeDetailListItems.get(position).getPropertyValue();
            mEngModeDetailModel.downloadOrRestoreDataToUsb(propertyId, propertyValue);
        } else {
            mEngModeDetailView.displayToast("No USB Device connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load detail sub list of EngMode when back button pressed.
     */
    public void loadPreviousLevel() {
        entryLog();
        mEngModeDetailsHistory.remove(mEngModeDetailsHistory.size() - 1);
        int selectedId = mEngModeDetailsHistory.get(mEngModeDetailsHistory.size() - 1);
        mEngModeDetailListItems = mEngModeDetailModel.getEngModeDetailList(selectedId, mContext);
        mEngModeDetailView.updateChangedEngModeDetails(mEngModeDetailListItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load engMode main list.
     * @param viewChange : int engMode View
     */
    @Override
    public void loadEngModeListView(int viewChange) {
        if (viewChange != 0) {
            entryLog();
            mEngModeDetailModel.updateEngModeView(EngModeHmiConstants.EngModeViewId
                    .ENG_MODE_DETAIL_LIST_VIEW);
        } else {
            mEngModeDetailModel.setEngModeData(mEngModeDetailListItems
                    .get(EngModeHmiConstants
                            .ZERO_INDEX).getPropertyType());
            mEngModeDetailListItems = mEngModeDetailModel
                    .getEngModeDetailList(mEngModeDetailListItems.get(EngModeHmiConstants
                            .ZERO_INDEX).getPropertyType(), mContext);
            mEngModeDetailView.updateListDetails(mEngModeDetailListItems);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear mEngModeDetailsHistory.
     */
    public void clearEngModeDetailsHistory() {
        mEngModeDetailsHistory.clear();
    }

    /**
     * @brief Called when radio button checked.
     * @param position : int index of the List item.
     * @param radioButtonArrayList : array list list of radio Buttons.
     */
    @Override
    public void onRadioButtonChanged(int position, ArrayList<RadioButton> radioButtonArrayList) {
        entryLog();
        EngModeListItem engModeListItem = mEngModeDetailListItems.get(position);
        int indexChecked = EngModeHmiConstants.ZERO_INDEX;
        for (int i = EngModeHmiConstants.ZERO_INDEX; i < radioButtonArrayList.size(); i++) {
            if (radioButtonArrayList.get(i).isChecked()) {
                indexChecked = i;
                break;
            }
        }
        engModeListItem.setPropertyStatus(indexChecked);
        try {
            mEngModeDetailModel.setEngModeRadioGroupData(engModeListItem.getPropertyId(),
                    engModeListItem.getPropertyStatus());
        } catch (RemoteException e) {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_PRESENTER_ON_RADIOBUTTONCHANGED_ERROR, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to dismiss dialog/progress
     */
    @Override
    public void dismissDialog() {
        entryLog();
        mEngModeDetailView.dismissProgressBar();
        TraceLog.exitLog();
    }

    /**
     * @brief method used to send count value to progress bar.
     */
    @Override
    public void sendCountToProgress(int broadcastCount) {
        entryLog();
        mEngModeDetailView.notifyResultCountToProgress(broadcastCount);
        TraceLog.exitLog();
    }

    /**
     * @brief method used to display a toast message.
     */
    @Override
    public void displayToast(String displaymessage) {
        entryLog();
        mEngModeDetailView.displayToast(displaymessage);
        TraceLog.exitLog();
    }

    @Override
    public void updateProgress() {
        entryLog();
        mEngModeDetailView.updateProgress();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the callback baseline reset
     * @param status : boolean value of success or failure .
     */
    @Override
    public void notifyBaselineResetComplete(boolean status) {
        showToast(status, "Baseline");
    }

    /**
     * @brief Method to notify the callback Ivsm reset
     * @param status : boolean value of success or failure .
     */
    @Override
    public void notifyResetIvsm(boolean status) {
        showToast(status, "IVSM");
    }

    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        entryLog();
        mEngModeDetailView.onBackButtonPressed();
        exitLog();
    }

    /**
     * @brief Method to notify the callback Ivsm reset
     * @param status : boolean value of success or failure
     * @param key    : String information
     */
    private void showToast(boolean status, String key) {
        dismissSetup();
        if (status) {
            mEngModeDetailView.displayToast(key + " Reset Successful");
        } else {
            mEngModeDetailView.displayToast(key + " Reset Failed");
        }
    }

    /**
     * @brief Method when engmode view is changed
     * @param position : int index of the List item.
     */
    @Override
    public void onEngModeViewChangedForSubListSelection(int position) {
        entryLog();
        EngModeListItem localSettingItem = mEngModeDetailListItems.get(position);
        for (int count = EngModeHmiConstants.ZERO_INDEX; count < mEngModeDetailListItems
                .size(); count++) {
            if (position == count) {
                mEngModeDetailListItems.get(count).setPropertyValue(String.valueOf(EngModeHmiConstants
                        .ToggleSelection.CHECKED));
            } else {
                mEngModeDetailListItems.get(count).setPropertyValue(String.valueOf(EngModeHmiConstants
                        .ToggleSelection.NOT_CHECKED));
            }
        }
        if (localSettingItem.getPropertyId() == EngModeHmiConstants.EngModeMainList.THEMES_OPTION_LIST) {
            mEngModeDetailModel.setEngModeThemesStatus(localSettingItem.getPropertyId(), position);
            mEngModeDetailView.updateChangedEngModeDetails(mEngModeDetailListItems);
        } else {
            mEngModeDetailModel.setEngModeLanguageStatus(localSettingItem.getPropertyId());
            mEngModeDetailView.updateChangedEngModeDetails(mEngModeDetailListItems);
        }

        checkForFotaSettingNetworkPath(localSettingItem);

        TraceLog.exitLog();
    }

    /**
     * @brief Method when engmode view is changed to check Fota setting's network path
     * @param localSettingItem : List item.
     */
    private void checkForFotaSettingNetworkPath(EngModeListItem localSettingItem) {
        entryLog();
        ENetPath value;
        switch (localSettingItem.getPropertyId()) {
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_NONE:
                value = ENetPath.NONE;
                break;
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_TBM :
                value = ENetPath.TBM;
                break;
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_WIFI :
                value = ENetPath.WIFI;
                break;
            default:
                value = ENetPath.NONE;
                break;
        }
        mEngModeDetailModel.setNetworkPath(value);
        exitLog();
    }

    @Override
    public void showDialogAlert(int propertyId, String message) {
        mDialogBuilder = new AlertDialog.Builder(mContext);
        LayoutInflater inflater = mContext.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.pop_reset, null);
        mDialogBuilder.setView(dialogView);
        mDialogBuilder.setCancelable(false);


        TextView editText = dialogView.findViewById(R.id.txt_dia);
        editText.setText(message);
        mAlertDialog = mDialogBuilder.create();
        mAlertDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        WindowManager.LayoutParams wmlp = mAlertDialog.getWindow().getAttributes();

        wmlp.gravity = Gravity.TOP | Gravity.LEFT;
        wmlp.x = 100;   //x position
        wmlp.y = 150;   //y position

        mOkButton = dialogView.findViewById(R.id.btn_ok);
        mCancelButton = dialogView.findViewById(R.id.btn_cancel);
        mTransview = dialogView.findViewById(R.id.tileview);
        mProgressBar = dialogView.findViewById(R.id.progressBar);
        mLayout = dialogView.findViewById(R.id.layout_id);
        mAlertDialog.show();
        mOkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mOkButton.setClickable(false);
                mCancelButton.setClickable(false);
                mProgressBar.setVisibility(View.VISIBLE);
                mTransview.setVisibility(View.VISIBLE);
                mLayout.setAlpha(0.7F);
                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    public void run() {
                        switch (propertyId) {
                            case EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_BASELINE_RESET:
                                mEngModeDetailModel.sendBaselineResetSiriusxm();
                                break;
                            case EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_IVSM_RESET:
                                mEngModeDetailModel.sendIvsmResetSiriusxm();
                                break;
                            case EngModeServiceInterfaceConstants.EngModeKindId.HU_RESET_START_REQUEST:
                                mEngModeDetailModel.sendHuResetCommand(propertyId);
                                dismissSetup();
                                break;
                            default:
                                break;
                        }
                    }
                }, 3000);
            }
        });

        mCancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAlertDialog.dismiss();
            }
        });
    }

    private void dismissSetup() {
        mContext.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mDialogBuilder.setCancelable(true);
                mProgressBar.setVisibility(View.GONE);
                mTransview.setVisibility(View.GONE);
                mAlertDialog.dismiss();
                mCancelButton.setClickable(true);
            }
        });
    }

}



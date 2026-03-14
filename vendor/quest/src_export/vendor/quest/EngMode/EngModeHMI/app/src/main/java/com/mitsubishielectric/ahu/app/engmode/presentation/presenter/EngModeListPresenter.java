/**
 * @file      EngModeListPresenter.java
 * @brief     EngModeListPresenter class act as a interface between
 *            EngModeListFragment and  EngModeListModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.getRegisterUsbReciever;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.setRegisterUsbReciever;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.IEngModeListModelNotify;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.IEngModeListView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief EngModeListPresenter class act as a interface between
 *        EngModeListFragment and  EngModeListModel.
 */
public class EngModeListPresenter implements IEngModeListPresenter, IEngModeListModelNotify {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModeListItem arraylist.
     */
    private List<EngModeListItem> mEngModeListItems;

    /**
     * Instance of engModeListView interface.
     */
    private IEngModeListView mEngModeListView;

    /**
     * Instance of EngModeListModel.
     */
    private EngModeListModel mEngModeListModel;

    /**
     * Instance of FragmentActivity.
     */
    private FragmentActivity mContext;

    /**
     * @brief Constructor of EngModeListPresenter.
     * @param engModeListView : Instance of IEngModeListView.
     * @param context : context fo Fragmentactivity
     */
    public EngModeListPresenter(IEngModeListView engModeListView, FragmentActivity context) {
        TraceLog.entryLog();
        this.mEngModeListView = engModeListView;
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mContext = context;
        mEngModeListModel = new EngModeListModel(mContext);
        mEngModeListModel.addPresenterListener(EngModeListPresenter.this);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to load EngMode list.
     */
    @Override
    public void loadEngModeList() {
        TraceLog.entryLog();
        mEngModeListItems = mEngModeListModel
                .getEngModeMainList();
        if (mEngModeListItems != null) {

            mEngModeListView.updateEngModeList(mEngModeListItems);
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_LIST_PRESENTER_INVALID_ENGMODE_LIST);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function to load EngMode Selected.
     * @param propertyId : property Id of the Item List
     */
    @Override
    public void loadEngModeDetails(int propertyId) {
        TraceLog.entryLog();
        if (propertyId == EngModeHmiConstants.EngModeMainList.CAMERA_MODE) {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_LIST_PRESENTER_CAMERA_MODE_USB, getRegisterUsbReciever());
            mEngModeListView.loadCameraScreen(propertyId);
        } else {
            mEngModeListModel.updateEngModeDetails(propertyId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start observer to listen for  property change.
     */
    @Override
    public void startObserver() {
        mEngModeListModel.startObserving();
    }

    /**
     * @brief Method to stop observer to listen for  property change.
     */
    @Override
    public void stopObserver() {
        mEngModeListModel.stopObserving();
    }

    /**
     * @brief Method to register UsbReciever
     */
    @Override
    public void registerUsbReciever() {
        mEngModeListModel.registerUsbreceiver();
        setRegisterUsbReciever(true);
    }

    /**
     * @brief Method to unregister UsbReciever
     */
    @Override
    public void unregisterUsbReciever() {
        mEngModeListModel.unregisterUsbreceiver();
        setRegisterUsbReciever(false);
    }

    /**
     * @brief Method to download or restore.
     * @param position : EngMode propertyId.
     */
    @Override
    public void downloadOrRestoreData(int position) {
        TraceLog.entryLog();
        if (mEngModeListModel.isUsbAvailable()) {
            mEngModeListView.showProgressBar();
            int propertyId = mEngModeListItems.get(position).getPropertyId();
            String propertyValue = mEngModeListItems.get(position).getPropertyValue();
            mEngModeListModel.downloadOrRestoreDataToUsb(propertyId, propertyValue);
        } else {
            mEngModeListView.displayToast("No USB Device connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to dismiss dialog/progress
     */
    @Override
    public void dismissDialog() {
        TraceLog.entryLog();
        mEngModeListView.dismissProgressBar();
        TraceLog.exitLog();
    }

    /**
     * @brief method used to display a toast message.
     */
    @Override
    public void displayToast(String displaymessage) {
        TraceLog.entryLog();
        mEngModeListView.displayToast(displaymessage);
        TraceLog.exitLog();
    }

}


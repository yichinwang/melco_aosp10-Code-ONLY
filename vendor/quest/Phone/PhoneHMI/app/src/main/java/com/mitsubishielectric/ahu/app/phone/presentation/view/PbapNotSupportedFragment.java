/**
 * @file      PbapNotSupportedFragment.java
 * @brief     Fragment class shows when PBAP not supported
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.DownloadDataListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class used when PBAP profile is not supported in the connected device.
 *
 */
public class PbapNotSupportedFragment extends Fragment implements IDownloadDataClickListener, IRootUpdater {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);


    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IRecentsPresenter.
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Instance of CallDetailsPresenter;
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Variable to store Device address.
     */
    private String mDeviceId;

    /**
     * Instance of DownloadDataListAdapter
     */
    private DownloadDataListAdapter mDownloadDataListAdapter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;


    /**
     * Variable to check whether the fragment is active or not.
     */
    private boolean mIsActive = false;

    /**
     * List to store emergency assistance numbers.
     */
    private List<String> mEmergencyNumbers;

    /**
     *  variable to know the entry point(PhoneBook/Recent)
     */
    private String mEntryType;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;


    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();


    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    public class NotifyRunnable implements Runnable {

        public NotifyRunnable() {
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            if (mDownloadDataListAdapter != null) {
                mDownloadDataListAdapter.notifyDataSetChanged();
            }
        }
    }


    /**
     * @brief Constructor used to set PbapNotSupportedFragment values.
     */
    public PbapNotSupportedFragment() {
        TraceLog.entryLog();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PbapNotSupportedFragment.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_pbapnot_supported, container, false);
        mContext = getContext();
        FrameLayout downloadDataView = view
                .findViewById(R.id.frame_layout_recyclerview_download_data);
        RecyclerView downloadRecyclerView = new RecyclerView(mContext);
        downloadDataView.addView(downloadRecyclerView);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mEntryType = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Entry Type = " + mEntryType);
            sLogUtility.info(PhoneHmiLogIds.PBAP_NOT_SUPPORTED_FRAGMENT_ON_CREATE_VIEW_ENTRY_TYPE,
                    mEntryType, "Entry Type = " + mEntryType);
        }
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        downloadRecyclerView.setLayoutManager(layoutManager);
        BounceViewHelper.addRecyclerView(downloadRecyclerView);
        mDownloadDataListAdapter = new DownloadDataListAdapter(getContext(), mEntryType,
                this);
        downloadRecyclerView.setAdapter(mDownloadDataListAdapter);
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        mIsActive = true;
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        if (mEmergencyNumbers != null) {
            mPhoneBookPresenter.setUpdatedEmergencyNumber(mEmergencyNumbers.get(
                    PhoneConstants.EMERGENCY_NUMBER_INDEX));
            mPhoneBookPresenter.setUpdatedTowingNumber(mEmergencyNumbers.get(
                    PhoneConstants.TOWING_NUMBER_INDEX));
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceId "
                + mDeviceId);
        sLogUtility.info(PhoneHmiLogIds.PBAP_NOT_SUPPORTED_FRAGMENT_ON_CREATE_VIEW_DEVICE_ID,
                mDeviceId, "DeviceId : " + mDeviceId);
        mFragmentLog.logOnCreateView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This is an overridden function called on destroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mIsActive = false;
        mFragmentLog.logOnDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden method called when fragment in the resume stage.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        /*Fix for CACDF-6634 Start*/
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        /*Fix for CACDF-6634 End*/
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for loading fragment based on download data item click.
     */
    @Override
    public void onDownloadDataItemClick() {
        TraceLog.entryLog();
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        if (mDeviceId != null) {
            mPhoneBookPresenter.onDownloadDataItemClick(getContext(), mDeviceId);
            mRecentsPresenter.onDownloadDataItemClick(mDeviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PNSF_ODDIC_MDVC_ID_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceId is null");
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        NotifyRunnable updateListThread = new NotifyRunnable();
        mHandler.post(updateListThread);
    }


    /**
     * @brief This method is handle when user clicks on Emergency item.
     */
    @Override
    public void onEmergencyItemClicked() {
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()
                && mEmergencyNumbers.size() > PhoneConstants.TOWING_NUMBER_INDEX) {
            String phoneNumber = mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX);
            if (!phoneNumber.isEmpty() && mCallDetailsPresenter != null) {
                mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                mCallDetailsPresenter.dial(phoneNumber, mDeviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "phone number is empty");
                sLogUtility.warn(
                        PhoneHmiLogIds.PBAP_NOT_SUPPORTED_FRAGMENT_ON_EMEERGENCY_ITEM_CLICKED_PHONE_NUMBER_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "emergency number is empty");
            sLogUtility.warn(PhoneHmiLogIds
                            .PBAP_NOT_SUPPORTED_FRAGMENT_ON_EMERGENCY_ITEM_CLICKED_EMERGENCY_NUMBER_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is handle when user clicks on Emergency settings.
     */
    @Override
    public void onEmergencySettingsClicked() {
        TraceLog.entryLog();
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.showEditTowEmergencyPopup(mContext, PhoneConstants
                    .EMERGENCY_NUMBER_INDEX, mDeviceId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPhoneBookPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.PNSF_OESC_MPHNBOOK_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is handle when user clicks on Towing item.
     */
    @Override
    public void onTowingItemClicked() {
        TraceLog.entryLog();
        if (mEmergencyNumbers != null && !mEmergencyNumbers.isEmpty()
                && mEmergencyNumbers.size() > PhoneConstants.TOWING_NUMBER_INDEX) {
            String phoneNumber = mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX);
            if (!phoneNumber.isEmpty() && mCallDetailsPresenter != null) {
                mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                mCallDetailsPresenter.dial(phoneNumber, mDeviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "phone number is empty");
                sLogUtility.warn(PhoneHmiLogIds
                                .PBAP_NOT_SUPPORTED_FRAGMENT_ON_TOWING_ITEM_CLICKED_PHONE_NUMBER_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "emergency number is empty");
            sLogUtility.warn(PhoneHmiLogIds
                            .PBAP_NOT_SUPPORTED_FRAGMENT_ON_TOWING_ITEM_CLICKED_EMERGENCY_NUMBER_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is handle when user clicks on Towing settings.
     */
    @Override
    public void onTowingSettingsClicked() {
        TraceLog.entryLog();
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.showEditTowEmergencyPopup(mContext, PhoneConstants
                    .TOWING_NUMBER_INDEX, mDeviceId);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPhoneBookPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.PNSF_OTSC_MPHNBOOK_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked on page selection.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (mDownloadDataListAdapter != null) {
            mDownloadDataListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief MEthod used for getting the active status of the fragment.
     * @return boolean : Returns the active status.
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.PBAP_NOT_SUPPORTED_FRAGMENT_GET_ACTIVE_IS_ACTIVE, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }

    /**
     * @brief This method is used to update  emergency number.
     * @param emergencyNumbers : emergency number list.
     */
    public void updateEmergencyNumbers(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty()) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
            mPhoneBookPresenter.setUpdatedEmergencyNumber(mEmergencyNumbers.get(
                    PhoneConstants.EMERGENCY_NUMBER_INDEX));
            mPhoneBookPresenter.setUpdatedTowingNumber(mEmergencyNumbers.get(
                    PhoneConstants.TOWING_NUMBER_INDEX));
            if (mDownloadDataListAdapter != null) {
                notifyDatachanges();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        Runnable runnable = new TimerHandleOnResume();
        Handler handler = new Handler();
        handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_PBAP_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for mPbapNotSupportedFragment instance
         */
        private final WeakReference<PbapNotSupportedFragment> mPbapNotSupportedFragment;

        /**
         * @brief Constructor
         * @param pbapNotSupportedFragment : PbapNotSupportedFragment instance
         */
        public OnResumeHandler(PbapNotSupportedFragment pbapNotSupportedFragment) {
            mPbapNotSupportedFragment = new WeakReference<>(pbapNotSupportedFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PbapNotSupportedFragment pbapNotSupportedFragmentInstance = mPbapNotSupportedFragment.get();
            if (pbapNotSupportedFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "PbapNotSupportedFragment instance is null");
                sLogUtility.warn(PhoneHmiLogIds.PNSF_HM_PNSF_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            switch (type) {
                case ON_RESUME: {
                    pbapNotSupportedFragmentInstance.handleOnResume();
                }
                break;
                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "PbapNotSupportedFragment:handleMessage:Unhandled type");
                    break;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Class implements the Runnable interface for resume handler.
     */
    private class TimerHandleOnResume implements Runnable {

        /**
         * @brief Over ride method to execute resume handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after resume handler timeout");
            if (mPhoneBookPresenter != null) {
                mEmergencyNumbers.clear();
                mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
                notifyDatachanges();
            }
            mFragmentLog.logOnResume();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
        }
    }

    /**
     * @brief  Method to handle theme change in recycler view
     */
    @Override
    public void onRootViewUpdate() {
        notifyDatachanges();
    }
}

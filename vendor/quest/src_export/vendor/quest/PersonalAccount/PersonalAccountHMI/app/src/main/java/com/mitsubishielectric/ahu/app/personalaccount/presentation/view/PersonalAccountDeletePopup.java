package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.BroadCastReceiverUtility;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LocalProperties;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBasePopupHandler;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountDeletePresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;



public class PersonalAccountDeletePopup extends PersonalAccountBasePopupHandler implements IPersonalAccountDeleteView {

    /**
     * Instance of OnDismissListener
     */
    private static OnDismissListener sDismisslistener;

    /**
     * Integer variable to denote AccountId
     */
    private static int sAccountId;

    /**
     * Instance of DeleteCompleteListener
     */
    private DeleteCompleteListener mDeleteCompleteListener;
    /**
     * Integer variable to denote delete popup receipt number.
     */
    private int mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of delete popup receiver
     */
    private DeletePopupReceiver mDeletePopupReceiver;
    /**
     * Instance of Context.
     */
    private Context mContext;


    /**
     * Instance of active account id.
     */
    private int mActiveAccount;

    /**
     * Instance of PersonalAccountData.
     */
    private PersonalAccountData mNewPersonalAccountData;

    /**
     * Instance of PersonalAccountDeleteListener.
     */
    private PersonalAccountDeleteListener mPopupListener = new PersonalAccountDeleteListener();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @param context : Instance of Context.
     * @brief Constructor for PersonalAccountDeletePopup.
     */
    public PersonalAccountDeletePopup(Context context) {
        super(context);
        mContext = context;
        mDeletePopupReceiver = new DeletePopupReceiver();
        mDeletePopupReceiver.setListener(this);
        registerReceiver();
        LocalProperties.getInstance().setSetupCancelled(false);
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        intentFilter.addAction(UiConstants.ACTION_DELETE_POPUP_YES);
        intentFilter.addAction(UiConstants.ACTION_DELETE_POPUP_CANCEL);
        if (mContext != null) {
            mContext.registerReceiver(mDeletePopupReceiver, intentFilter);
            BroadCastReceiverUtility.getInstance().addReceivers(mDeletePopupReceiver);
        }
    }

    /**
     * @brief Method to show popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null && data instanceof PersonalAccountData) {
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POPUP_SHOW_POPUP);
            mNewPersonalAccountData = (PersonalAccountData) data;
            sAccountId = mNewPersonalAccountData.getId();
            RemoteViews deleteRemoteView = new RemoteViews(
                    mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
            deleteRemoteView.setTextViewText(R.id.text_view_message1,
                    mContext.getString(hmi.common.resources.R.string.pa_title_delete_profile_subtitle_part1));
            deleteRemoteView.setTextViewText(R.id.button_one,
                    mContext.getString(hmi.common.resources.R.string.pa_action_btn_delete_profile_ok));
            deleteRemoteView.setTextViewText(R.id.button_two,
                    mContext.getString(hmi.common.resources.R.string.pa_action_btn_delete_profile_cancel));
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, PersonalAccountDeletePopup.DeletePopupReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_DELETE_POPUP_CANCEL);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            deleteRemoteView.setOnClickPendingIntent(R.id.image_view_icon_close, closePendingIntent);
            deleteRemoteView.setOnClickPendingIntent(R.id.button_two, closePendingIntent);
            final Intent yesIntent = PopupManager.getInstance().createIntent();
            yesIntent.setClass(mContext, PersonalAccountDeletePopup.DeletePopupReceiver.class);
            yesIntent.setAction(UiConstants.ACTION_DELETE_POPUP_YES);
            final PendingIntent yesPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, yesIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            deleteRemoteView.setOnClickPendingIntent(R.id.button_one, yesPendingIntent);

            int[] buttonId = {R.id.image_view_icon_close, R.id.button_one, R.id.button_two};

            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setContent(deleteRemoteView)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonId)
                    .setDisplayTime(UiConstants.DEFAULT_SHOWING_STATUS)
                    .setCanceledOnTouchOutside(true);
            try {
                mPopUpReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                        .POPUP_DELETE_PROFILE, reqInfo, mPopupListener);
                mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_SHOW_POPUP_RECEIPTNMBR, mPopUpReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                intentList.add(yesIntent);
                PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList,
                        mPopUpReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(LogUtilityConstants.PA_DELETE_POPUP_SHOW_POPUP_ILLEGAL_ARGUMENT_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_SHOW_POPUP_ACTIVITY_NULL);
        }
    }


    /**
     * @brief Method to dismiss popup
     */
    @Override
    public void dismissPopup() {
        if (mPopUpReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER
                && getPopupPresenterInstance() != null) {
            getPopupPresenterInstance().dismissPopup(mPopUpReceiptNumber);
        }
        unRegisterReceiver();
        mPopUpReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method to switch fragment on successful deletion of profile.
     */
    @Override
    public void onDeleteSuccess() {
        mDeleteCompleteListener.onDeleteCompleted();
        dismissPopup();
        mDeleteCompleteListener = null;
    }

    /**
     * @brief Method to set OnDismissListener
     */
    public void setDismissListener(OnDismissListener listener) {
        sDismisslistener = listener;
    }

    /**
     * @brief Method to set DeleteCompleteListener
     */
    public void setmDeleteCompleteListener(DeleteCompleteListener onDeleteSuccessListener) {
        this.mDeleteCompleteListener = onDeleteSuccessListener;
    }

    public interface OnDismissListener {
        void onDismiss();
    }

    /**
     * @brief Class to handle valet mode entry confirmation receiver
     */
    public static class DeletePopupReceiver extends BroadcastReceiver {

        private static IPersonalAccountDeleteView sPersonalAccountDeleteView;

        /**
         * Instance of Context.
         */
        private Context mContext;

        /**
         * Instance of Log utility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        private PersonalAccountDeletePresenter mProfileDeletePresenter;

        private final PersonalAccountServiceInterfaceManager mPersonalAccountServiceInterfaceManager =
                PersonalAccountServiceInterfaceManager.getInstance();

        public void setListener(IPersonalAccountDeleteView listener) {
            sPersonalAccountDeleteView = listener;
        }

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER);
            if (intent.getAction() != null) {
                mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_BROADCAST_ON_RECEIVER, intent.getAction());
                switch (intent.getAction()) {
                    case UiConstants.ACTION_POPUP_CLOSE:
                        PersonalAccountPopupPresenter.getInstance(context
                                .getApplicationContext()).dismissPopup(receiptNumber);
                        mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ONRECIEVE_ACTION_POPUP_CLOSE);
                        onDismissPopUp();

                        break;

                    case UiConstants.ACTION_DELETE_POPUP_YES:
                        PersonalAccountPopupPresenter.getInstance(context
                                .getApplicationContext()).dismissPopup(receiptNumber);
                        mLogUtility.warn(LogUtilityConstants.PA_DELETE_POPUP_ONRECIEVE_ACTION_DELETE_POPUP_YES);
                        onDismissPopUp();
                        int deleteStatus = mPersonalAccountServiceInterfaceManager.deleteAccount(sAccountId);
                        if (deleteStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
                            int switchStatus = mPersonalAccountServiceInterfaceManager.switchToLastActiveAccount();
                            if (switchStatus == PersonalAccountConstants.OperationStatus.SUCCESS) {
                                sPersonalAccountDeleteView.onDeleteSuccess();
                            } else {
                                // Need to confirm the action for error cases.
                                mLogUtility.info(LogUtilityConstants
                                        .PA_DELETE_POPUP_ONRECIEVE_PROFILE_SWITCHING_FAILED);
                            }
                        }
                        break;

                    case UiConstants.ACTION_DELETE_POPUP_CANCEL:
                        PersonalAccountPopupPresenter.getInstance(context
                                .getApplicationContext()).dismissPopup(receiptNumber);
                        onDismissPopUp();
                        break;

                    default:
                        mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ONRECIEVE_DEFAULT);
                        break;
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ONRECIEVE_INTENT_ACTION_NULL);
            }
        }
    }

    /**
     * method to dismiss popup and clear instance.
     */
    private static void onDismissPopUp() {
        sDismisslistener.onDismiss();
        sDismisslistener = null;
    }


    /**
     * @brief PersonalAccountPreferenceListener is used to handle ExtPopupNotificationListener.
     */
    private class PersonalAccountDeleteListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ONSTATE_CHANGED_DISPLAY_STATUS, displayStatus);
                mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ONSTATE_CHANGED_EXTINFO, extInfo);
                mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ONSTATE_CHANGED_RECEIPT_NUMBER, receiptNumber);
                if (extInfo == PopupConstants.DISPOSE_TOUCH_OUTSIDE
                        || extInfo == PopupConstants.DISPOSE_CANCELED) {
                    onDismissPopUp();
                }
                unRegisterReceiver();
            }
        }
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        if (mContext != null) {
            BroadCastReceiverUtility.getInstance()
                    .unregisterReceiver(mDeletePopupReceiver, mContext);
        }
    }

    /**
     * @brief interface for DeleteCompleteListener .
     */
    interface DeleteCompleteListener {
        void onDeleteCompleted();
    }
}

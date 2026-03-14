/**
 * @file      AntiTheftPresenter.java
 * @brief     AntiTheftPresenter class act as a interface between VehicleMainFragment and
 *            AntiTheftModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.presentation.presenter;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.AntiTheftModel;
import com.mitsubishielectric.ahu.app.antitheft.presentation.view.IAntiTheftView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief AntiTheftPresenter class act as a interface between VehicleMainFragment and
 *        AntiTheftModel.
 */
public class AntiTheftPresenter implements IAntiTheftPresenter {

    /**
     * Instance of AntiTheftModel class.
     */
    private AntiTheftModel mAntiTheftModel;

    /**
     * Instance of IAntiTheftView.
     */
    private IAntiTheftView mAntiTheftView;

    /**
     * Instance of RequestHandler.
     */
    private RequestHandler mRequestHandler;

    /**
     * @brief Constructor of AntiTheftPresenter
     * @param antiTheftView : instance of VehicleMainFragment
     */
    public AntiTheftPresenter(IAntiTheftView antiTheftView) {
        entryLog();

        mAntiTheftView = antiTheftView;
        mRequestHandler = new RequestHandler(Looper.getMainLooper());
        mRequestHandler.setUiListener(mAntiTheftView);
        mAntiTheftModel = new AntiTheftModel();
        mAntiTheftModel.addAntiTheftPresenter(AntiTheftPresenter.this);

        exitLog();
    }

    /**
     * @brief Method to check the anti theft status from the model class and passes to view
     * @param enterCode : entered anti theft code.
     */
    @Override
    public void checkAntiTheftCode(String enterCode) {
        entryLog();

        if (enterCode != null && enterCode.length() == AntiTheftConstants.ANTITHEFT_PIN_LENGHTH) {
            mAntiTheftModel.checkAntiTheftCode(AntiTheftConstants.ResultId.MANUAL_CODE_INPUT_ID,
                    enterCode);
        }

        exitLog();
    }

    /**
     * @brief Method to launch app drawer.
     */
    @Override
    public void launchAppDrawer() {
        entryLog();
        mAntiTheftModel.launchAppDrawer();
        exitLog();
    }

    /**
     * @brief Request for binding antitheft service
     * @param context : Application context
     */
    @Override
    public void initialize(Context context) {
        entryLog();
        mAntiTheftModel.initializeService(context);
        exitLog();
    }

    @Override
    public void notifyAntiTheftStateOff() {
        entryLog();
        mAntiTheftView.finishAntiTheftView();
        exitLog();
    }

    /**
     * @brief Method re-initiate UI
     */
    @Override
    public void reInitiateUiComponents() {
        entryLog();
        mAntiTheftView.reInitiateUiComponents();
        exitLog();
    }

    /**
     * @brief Request for unbinding antitheft service
     */
    public void serviceUnbind() {
        entryLog();
        mAntiTheftModel.unbindAntiTheftService();
        exitLog();
    }

    /**
     * @brief This Class provides implementation details of Handler class.
     */
    private class RequestHandler extends Handler {

        /**
         * Instance of IAntiTheftView.
         */
        private IAntiTheftView mAntiTheftView;

        /**
         * @brief Default constructur
         */
        public RequestHandler(Looper mainLooper) {
            super(mainLooper);
        }

        /**
         * @brief Message handler method
         * @param msg : Message from handler
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            mAntiTheftView.reInitiateUiComponents();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set listener
         * @param antiTheftView : AntiTheft view
         */
        public void setUiListener(IAntiTheftView antiTheftView) {
            mAntiTheftView = antiTheftView;
        }
    }

}

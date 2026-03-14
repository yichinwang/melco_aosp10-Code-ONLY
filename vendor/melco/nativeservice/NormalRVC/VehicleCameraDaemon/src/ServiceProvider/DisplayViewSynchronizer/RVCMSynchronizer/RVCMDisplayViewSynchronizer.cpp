/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RVCMDisplayViewSynchronizer.h"
#include "Base/ConditionTask/ConditionTask.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <com/mitsubishielectric/ahu/normalrvc/BnNormalRVCService.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

RVCMDisplayViewSynchronizer::RVCMDisplayViewSynchronizer(
    std::shared_ptr<ICondition<CameraDisplayViewData, ECameraDisplaySts>> displayStatusCondition)
    : mDisplayStatusCondition{displayStatusCondition}
{
}

bool RVCMDisplayViewSynchronizer::requestView(int32_t displayView)
{
    bool result{true};
    ECameraDisplaySts displayStatus{ECameraDisplaySts::DEFAULT};

    std::lock_guard<std::mutex> lock(mSynchronizerMutex);

    do {
        if (!convertStatusParameter(displayView, displayStatus)) {
            MLOGW(LogFuncId::NRVC, LogId::RVCMDisplayViewSynchronizer_requestView_wrong_camera_view,
                  static_cast<int8_t>(displayView));
            break;
        }

        if (!mDisplayStatusCondition) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    RVCMDisplayViewSynchronizer_requestView_display_status_synchronizer_is_nullptr);
            break;
        }
        ConditionTask<CameraDisplayViewData, ECameraDisplaySts> conditionTask;
        CameraDisplayViewData displayData =
            conditionTask.runTask(mDisplayStatusCondition, displayStatus);
        if (displayData.CameraDisplayView == EDisplayView::OFF) {
            MLOGW(LogFuncId::NRVC,
                  LogId::RVCMDisplayViewSynchronizer_requestView_display_view_notification_failed,
                  static_cast<uint8_t>(displayData.CameraDisplayView));

            displayData.CameraDisplayView = EDisplayView::VIEW_2;
        }

        notifyListeners<&ICameraDisplayNotificationListener::onCameraDisplayNotification>(
            displayData);

    } while (false);

    return result;
}

bool RVCMDisplayViewSynchronizer::convertStatusParameter(const int32_t displayView,
                                                         ECameraDisplaySts& result)
{
    bool ret = false;

    if (displayView == INormalRVCService::CAMERA_VIEW_REAR) {
        result = ECameraDisplaySts::VIEW_2;
        ret = true;
    }
    else {
        result = ECameraDisplaySts::DEFAULT;
    }

    return ret;
}

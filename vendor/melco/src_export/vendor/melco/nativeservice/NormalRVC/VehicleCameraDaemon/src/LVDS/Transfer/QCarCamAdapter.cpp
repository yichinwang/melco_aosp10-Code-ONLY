/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamAdapter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

QCarCamAdapter::QCarCamAdapter(const std::shared_ptr<IQCarCamWrapper>& qCarCamProxy)
    : mQCarCamWrapper(qCarCamProxy)
{
}

bool QCarCamAdapter::receive(ELvdsMsgIds cmd, qcarcam_param_value_t& param)
{
    bool result{false};

    if (mQCarCamWrapper) {
        result =
            QCARCAM_RET_OK == mQCarCamWrapper->getParam(static_cast<qcarcam_param_t>(cmd), param);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamAdapter_receive_QCarCamWrapper_is_null);
    }

    return result;
}

bool QCarCamAdapter::send(ELvdsMsgIds cmd, const qcarcam_param_value_t& param)
{
    bool result{false};

    if (mQCarCamWrapper) {
        result =
            QCARCAM_RET_OK == mQCarCamWrapper->setParam(static_cast<qcarcam_param_t>(cmd), param);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QCarCamAdapter_send_QCarCamWrapper_is_null);
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

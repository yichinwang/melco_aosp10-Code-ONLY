/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RpmbProvision.h"
#include "KeyInstallCommonLogDog.h"

#include <cerrno>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {

int32_t RpmbProvision::initialize()
{
    const uint32_t SHARED_BUFFER_SIZE = 1024;
    int32_t ret = QSEECom_start_app(&l_QSEEComHandle, "/vendor/firmware_mnt/image/", "smplap64",
                                   SHARED_BUFFER_SIZE);
    if (ret)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "RpmbProvision: QSEECom_appStartFailed: %d. Errno: %d", ret, errno);
    }
    return ret;
}

RpmbProvision::~RpmbProvision()
{
    if (l_QSEEComHandle != NULL)
    {
        int32_t ret = QSEECom_shutdown_app(&l_QSEEComHandle);
        if (ret)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "RpmbProvision: QSEECom_appShutdownFailed: %d. Errno: %d", ret, errno);
        }
    }
}

int32_t RpmbProvision::issueSendCommandRequest(const qsc_send_cmd& send_cmd,
                                               qsc_send_cmd_rsp& response) const
{
    int32_t ret = -EINVAL;

    if (l_QSEEComHandle)
    {
        int32_t req_len = 0;
        int32_t rsp_len = 0;
        qsc_send_cmd_rsp* msgrsp; /* response data sent from QSEE */
        qsc_send_cmd* msgreq;     /* request data sent to QSEE */
        void* send_buf;

        msgreq = (struct qsc_send_cmd*)l_QSEEComHandle->ion_sbuffer;
        msgreq->cmd_id = send_cmd.cmd_id;
        msgreq->data = send_cmd.data;
        msgreq->data2 = send_cmd.data2;
        send_buf = (void*)msgreq;
        req_len = sizeof(struct qsc_send_cmd);
        rsp_len = sizeof(struct qsc_send_cmd_rsp);

        if (req_len & QSEECOM_ALIGN_MASK)
            req_len = QSEECOM_ALIGN(req_len);

        if (rsp_len & QSEECOM_ALIGN_MASK)
            rsp_len = QSEECOM_ALIGN(rsp_len);

        msgrsp = (struct qsc_send_cmd_rsp*)l_QSEEComHandle->ion_sbuffer;

        ret = QSEECom_send_cmd(l_QSEEComHandle, send_buf, req_len, msgrsp, rsp_len);
        if (ret)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "RpmbProvision: QSEECom_sendCommandFailed: %d. Errno: %d", ret, errno);
        }

        std::memcpy(&response, msgrsp, sizeof(struct qsc_send_cmd_rsp));
        if (response.status)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "RpmbProvision: QSEECom_internalCommandFailed: %d. Errno: %d",
                response.status, errno);
        }
        ret |= response.status;
    }

    return ret;
}

int32_t RpmbProvision::initStorDevice() const
{
    int32_t ret = 0;
    qsc_send_cmd send_cmd = {};
    qsc_send_cmd_rsp msgrsp = {};
    send_cmd.cmd_id = 917; /* run_stor_deviceInit */
    send_cmd.data = 0;
    send_cmd.data2 = 0;

    ret = issueSendCommandRequest(send_cmd, msgrsp);
    return ret;
}

int32_t RpmbProvision::getSecurityState(uint32_t& state) const
{
    int32_t ret = 0;
    qsc_send_cmd send_cmd = {};
    qsc_send_cmd_rsp msgrsp = {};
    send_cmd.cmd_id = 25; /* security_state_test */
    send_cmd.data = 0;
    send_cmd.data2 = 0;

    ret = issueSendCommandRequest(send_cmd, msgrsp);
    if (!ret)
    {
        state = msgrsp.data;
    }
    return ret;
}

}  // namespace libkeyinstallcommon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

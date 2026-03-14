/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FuseReader.h"
#include "DiagDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

int32_t FuseReader::initialize()
{
    int32_t ret;
#ifdef STUB_QSEE
    ret = 1; // error
#else
    const uint32_t SHARED_BUFFER_SIZE = 1024;
    ret =
        QSEECom_start_app(&l_QSEEComHandle, "/vendor/firmware_mnt/image/", "smplap64", SHARED_BUFFER_SIZE);
#endif
    if (ret) {
        MLOGE(common::FunctionID::diag_daemon, LogID::FuseReader_appStartFailed, ret);
    }
    return ret;
}

FuseReader::~FuseReader()
{
#ifndef STUB_QSEE
    if (l_QSEEComHandle != NULL) {
        int32_t ret = QSEECom_shutdown_app(&l_QSEEComHandle);
        if (ret) {
            MLOGE(common::FunctionID::diag_daemon, LogID::FuseReader_appShutdownFailed, ret);
        }
    }
#endif
}

#ifndef STUB_QSEE
int32_t FuseReader::issueSendCommandRequest(const qsc_send_cmd& send_cmd,
                                            qsc_send_cmd_rsp& response)
#else
int32_t FuseReader::issueSendCommandRequest(const qsc_send_cmd& ,
                                            qsc_send_cmd_rsp& )
#endif
{
    int32_t ret = -EINVAL;

#ifndef STUB_QSEE
    if (l_QSEEComHandle) {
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
        if (ret) {
            MLOGE(common::FunctionID::diag_daemon, LogID::FuseReader_sendCommandFailed, ret);
        }

        std::memcpy(&response, msgrsp, sizeof(struct qsc_send_cmd_rsp));
        if (response.status) {
            MLOGI(common::FunctionID::diag_daemon, LogID::FuseReader_internalCommandFailed,
                  response.status);
        }
        ret |= response.status;
    }
#endif
    return ret;
}

int32_t FuseReader::readFuse(uint64_t start_address,
                             uint64_t end_address,
                             std::vector<uint64_t>& result)
{
    int32_t ret = 0;
    qsc_send_cmd send_cmd = {};
    qsc_send_cmd_rsp msgrsp = {};
    send_cmd.cmd_id = 18; /* Fuse test inside smplap64 */
    for (uint64_t address = start_address; address <= end_address; address += 8) {
        uint64_t tmp = 0;
        send_cmd.data2 = address;
        send_cmd.data = 0;
        ret = issueSendCommandRequest(send_cmd, msgrsp);
        if (ret) {
            break;
        }
        tmp = msgrsp.data;
        send_cmd.data = 1;
        ret = issueSendCommandRequest(send_cmd, msgrsp);
        if (ret) {
            break;
        }
        tmp = ((uint64_t)msgrsp.data << 32) | tmp;
        result.push_back(tmp);
    }

    return ret;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyMasterWrapperLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeymasterwrapper {

using ahu::common::DisplayTypeDecUInt32;
using ahu::common::DisplayTypeDecInt64;

void InitializeKeyMasterWrapperLogMessages()
{
    const common::LogMessageFormats mkmLogMessages =
    {
        {KeyMasterWrapperLogID::beginErrorCode, "begin error code = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::updateErrorCode, "update error code = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::finishErrorCode, "finish error code = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::abortErrorCode, "abort error code = %u",
            {DisplayTypeDecUInt32{"param1"}}},

        {KeyMasterWrapperLogID::beginInAlgorithm, "Algorithm[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::beginInPurpose, "Purpose[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::beginInKeyBlobSize, "KeyBlobSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::beginInIvSize, "IVSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::beginInOperationHandel, "OperationHandel[in] = %ld",
            {DisplayTypeDecInt64{"param1"}}},
        {KeyMasterWrapperLogID::beginOutIvSize, "IVSize[out] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::beginOutOperationHandel, "OperationHandel[out] = %ld",
            {DisplayTypeDecInt64{"param1"}}},

        {KeyMasterWrapperLogID::updateInOperationHandel, "OperationHandel[in] = %ld",
            {DisplayTypeDecInt64{"param1"}}},
        {KeyMasterWrapperLogID::updateInInputDataSize, "inputDataSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::updateInInputConsumed, "inputConsumed[in] = %ld",
            {DisplayTypeDecInt64{"param1"}}},
        {KeyMasterWrapperLogID::updateInOutputDataSize, "outputDataSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::updateOutInputConsumed, "inputConsumed[out] = %ld",
            {DisplayTypeDecInt64{"param1"}}},
        {KeyMasterWrapperLogID::updateOutOutputDataSize, "outpuDatatSize[out] = %u",
            {DisplayTypeDecUInt32{"param1"}}},

        {KeyMasterWrapperLogID::finishInOperationHandle, "OperationHandel[in] = %ld",
            {DisplayTypeDecInt64{"param1"}}},
        {KeyMasterWrapperLogID::finishInInputDataSize, "inputDataSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::finishInOutputDataSize, "outputDataSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::finishInSignatureSize, "signatureSize[in] = %u",
            {DisplayTypeDecUInt32{"param1"}}},
        {KeyMasterWrapperLogID::finishOutOutputDataSize, "outputDataSize[out] = %u",
            {DisplayTypeDecUInt32{"param1"}}},

        {KeyMasterWrapperLogID::abortInOperationHandle, "OperationHandel[in] = %ld",
            {DisplayTypeDecInt64{"param1"}}},

        {KeyMasterWrapperLogID::beginStart, "Begin operation start"},
        {KeyMasterWrapperLogID::beginStop, "Begin operation stop"},
        {KeyMasterWrapperLogID::updateStart, "Update operation start"},
        {KeyMasterWrapperLogID::updateStop, "Update operation stop"},
        {KeyMasterWrapperLogID::finishStart, "Finish operation start"},
        {KeyMasterWrapperLogID::finishStop, "Finish operation stop"},
        {KeyMasterWrapperLogID::abortStart, "Abort operation start"},
        {KeyMasterWrapperLogID::abortStop, "Abort operation stop"},
    };

    common::InitializeFunctionID(KeyMasterWrapperFunctionID, mkmLogMessages);
}

void TerminateKeyMasterWrapperLogMessages()
{
    common::TerminateFunctionID(KeyMasterWrapperFunctionID);
}

} // namespace libkeymasterwrapper
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

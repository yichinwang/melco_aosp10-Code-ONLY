/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyMasterImpl.h"
#include "KeyParamBuilder.h"

#include <android/hardware/keymaster/4.0/IKeymasterDevice.h>

#include "KeyMasterWrapperLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeymasterwrapper {

using namespace ::android::hardware::keymaster::V4_0;
using ::android::hardware::hidl_vec;

static KeyPurpose getKeyMasterPurpose(const Purpose purpose)
{
    KeyPurpose keyPurpose;
    switch (purpose) {
    case Purpose::ENCRYPT:
        keyPurpose = KeyPurpose::ENCRYPT;
        break;
    case Purpose::DECRYPT:
        keyPurpose = KeyPurpose::DECRYPT;
        break;
    case Purpose::SIGN:
        keyPurpose = KeyPurpose::SIGN;
        break;
    case Purpose::VERIFY:
        keyPurpose = KeyPurpose::VERIFY;
        break;
    }
    return keyPurpose;
}

uint32_t KeyMasterImpl::begin(const Algorithm algorithm, const Purpose purpose,
                              const std::vector<int8_t> &keyBlob, std::vector<int8_t> &nonce,
                              int64_t &operationHandle) const
{
    KeyParamBuilder keyParamBuilder;
    hidl_vec<KeyParameter> beginParams;
    hidl_vec<uint8_t> hidlKeyBlob;

    android::sp<IKeymasterDevice> keymaster =
            android::hardware::keymaster::V4_0::IKeymasterDevice::getService();

    ErrorCode error = ErrorCode::OK;
    hidl_vec<KeyParameter> beginOutParams;
    OperationHandle currentHandle = 0;
    auto kmBeginCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _beginOutParams,
                          OperationHandle _currentHandle)
    {
        error = _error;
        beginOutParams = _beginOutParams;
        currentHandle = _currentHandle;
    };

    std::vector<uint8_t> uintNonce(nonce.begin(), nonce.end());
    std::vector<uint8_t> uintKeyBlob(keyBlob.begin(), keyBlob.end());

    keyParamBuilder.initOperationParam(algorithm, purpose, uintNonce, beginParams);
    hidlKeyBlob = hidl_vec<uint8_t>(uintKeyBlob);

    auto res = keymaster->begin(getKeyMasterPurpose(purpose), hidlKeyBlob, beginParams,
                                HardwareAuthToken(), kmBeginCb);
    if (res.isOk() && error == ErrorCode::OK)
    {
        operationHandle = static_cast<int64_t>(currentHandle);

        for (unsigned int i = 0U; i < beginOutParams.size(); i++)
        {
            if (beginOutParams[i].tag == Tag::NONCE)
            {
                nonce.clear();
                std::copy(beginOutParams[i].blob.begin(), beginOutParams[i].blob.end(),
                          std::back_inserter(nonce));
                break;
            }
        }
    }

    common::MLOGD(KeyMasterWrapperFunctionID, beginErrorCode, static_cast<uint32_t>(error));
    return static_cast<uint32_t>(error);
}

uint32_t KeyMasterImpl::update(const int64_t operationHandle, const std::vector<int8_t> &inputData,
                               int64_t &inputConsumed, std::vector<int8_t> &outputData) const
{
    android::sp<IKeymasterDevice> keymaster =
            android::hardware::keymaster::V4_0::IKeymasterDevice::getService();

    hidl_vec<uint8_t> hidlInputData;

    ErrorCode error = ErrorCode::OK;
    uint32_t updateInputConsumed = 0;
    hidl_vec<KeyParameter> updateOutParams;
    hidl_vec<uint8_t> updateOutput;
    auto kmUpdateCb = [&] (ErrorCode _error, uint32_t _updateInputConsumed,
            hidl_vec<KeyParameter> _updateOutParams, hidl_vec<uint8_t> _updateOutput)
    {
        error = _error;
        updateInputConsumed = _updateInputConsumed;
        updateOutParams = _updateOutParams;
        updateOutput = _updateOutput;
    };

    std::vector<uint8_t> uintInputData(inputData.begin(), inputData.end());
    hidlInputData = hidl_vec<uint8_t>(uintInputData);

    auto res = keymaster->update(static_cast<OperationHandle>(operationHandle),
                                 hidl_vec<KeyParameter>(), hidlInputData,
                                 HardwareAuthToken(), VerificationToken(),
                                 kmUpdateCb);
    if (res.isOk() && error == ErrorCode::OK)
    {
        inputConsumed = static_cast<int64_t>(updateInputConsumed);

        outputData.clear();
        std::copy(updateOutput.begin(), updateOutput.end(), std::back_inserter(outputData));
    }

    common::MLOGD(KeyMasterWrapperFunctionID, updateErrorCode, static_cast<uint32_t>(error));
    return static_cast<uint32_t>(error);
}

uint32_t KeyMasterImpl::finish(const int64_t operationHandle, const std::vector<int8_t> &inputData,
                               const std::vector<int8_t> &signature,
                               std::vector<int8_t> &outputData) const
{
    android::sp<IKeymasterDevice> keymaster =
            android::hardware::keymaster::V4_0::IKeymasterDevice::getService();

    hidl_vec<uint8_t> hidlInputData;
    hidl_vec<uint8_t> hidlSignature;

    ErrorCode error = ErrorCode::OK;
    hidl_vec<KeyParameter> finishOutParams;
    hidl_vec<uint8_t> finishOutput;
    auto kmFinishCb = [&] (ErrorCode _error, hidl_vec<KeyParameter> _finishOutParams,
            hidl_vec<uint8_t> _finishOutput)
    {
        error = _error;
        finishOutParams = _finishOutParams;
        finishOutput = _finishOutput;
    };

    std::vector<uint8_t> uintInputData(inputData.begin(), inputData.end());
    hidlInputData = hidl_vec<uint8_t>(uintInputData);

    std::vector<uint8_t> uintSignature(signature.begin(), signature.end());
    hidlSignature = hidl_vec<uint8_t>(uintSignature);

    auto res = keymaster->finish(static_cast<OperationHandle>(operationHandle),
                                 hidl_vec<KeyParameter>(), hidlInputData,
                                 hidlSignature, HardwareAuthToken(),
                                 VerificationToken(), kmFinishCb);
    if (res.isOk() && error == ErrorCode::OK)
    {
        outputData.clear();
        std::copy(finishOutput.begin(), finishOutput.end(), std::back_inserter(outputData));
    }

    common::MLOGD(KeyMasterWrapperFunctionID, finishErrorCode, static_cast<uint32_t>(error));
    return static_cast<uint32_t>(error);
}

uint32_t KeyMasterImpl::abort(const int64_t operationHandle) const
{
    android::sp<IKeymasterDevice> keymaster =
            android::hardware::keymaster::V4_0::IKeymasterDevice::getService();

    ErrorCode error = keymaster->abort(static_cast<OperationHandle>(operationHandle));

    common::MLOGD(KeyMasterWrapperFunctionID, abortErrorCode, static_cast<uint32_t>(error));
    return static_cast<uint32_t>(error);
}

} // namespace libkeymasterwrapper
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

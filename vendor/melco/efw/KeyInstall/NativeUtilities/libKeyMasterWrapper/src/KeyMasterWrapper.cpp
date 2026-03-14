/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyMasterWrapper.h"
#include "KeyMasterImpl.h"
#include "KeyMasterWrapperLog.h"
#include "libMelcoCommon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeymasterwrapper {

static void initLogDogMsg()
{
    common::InitializeCommonLogMessages();
    InitializeKeyMasterWrapperLogMessages();
}

static void terminateLogDogMsg()
{
    TerminateKeyMasterWrapperLogMessages();
    common::TerminateCommonLogMessages();
}

KeyMasterWrapper::KeyMasterWrapper()
{
}

KeyMasterWrapper::~KeyMasterWrapper()
{
}

uint32_t KeyMasterWrapper::begin(const Algorithm algorithm, const Purpose purpose,
                                 const std::vector<int8_t>& keyBlob, std::vector<int8_t>& nonce,
                                 int64_t& operationHandle)
{
    KeyMasterImpl keyMasterImpl;

    initLogDogMsg();

    common::MLOGD(KeyMasterWrapperFunctionID, beginStart);
    common::MLOGD(KeyMasterWrapperFunctionID, beginInAlgorithm, static_cast<uint32_t>(algorithm));
    common::MLOGD(KeyMasterWrapperFunctionID, beginInPurpose, static_cast<uint32_t>(purpose));
    common::MLOGD(KeyMasterWrapperFunctionID, beginInKeyBlobSize, keyBlob.size());
    common::MLOGD(KeyMasterWrapperFunctionID, beginInIvSize, nonce.size());
    common::MLOGD(KeyMasterWrapperFunctionID, beginInOperationHandel, operationHandle);

    uint32_t res = keyMasterImpl.begin(algorithm, purpose, keyBlob, nonce,
                                                    operationHandle);

    common::MLOGD(KeyMasterWrapperFunctionID, beginOutIvSize, nonce.size());
    common::MLOGD(KeyMasterWrapperFunctionID, beginOutOperationHandel, operationHandle);
    common::MLOGD(KeyMasterWrapperFunctionID, beginStop);

    terminateLogDogMsg();
    return res;
}


uint32_t KeyMasterWrapper::update(const int64_t operationHandle,
                                  const std::vector<int8_t>& inputData,
                                  int64_t& inputConsumed,
                                  std::vector<int8_t>& outputData)
{
    KeyMasterImpl keyMasterImpl;

    initLogDogMsg();

    common::MLOGD(KeyMasterWrapperFunctionID, updateStart);
    common::MLOGD(KeyMasterWrapperFunctionID, updateInOperationHandel, operationHandle);
    common::MLOGD(KeyMasterWrapperFunctionID, updateInInputDataSize, inputData.size());
    common::MLOGD(KeyMasterWrapperFunctionID, updateInInputConsumed, inputConsumed);
    common::MLOGD(KeyMasterWrapperFunctionID, updateInOutputDataSize, outputData.size());

    uint32_t res = keyMasterImpl.update(operationHandle, inputData, inputConsumed, outputData);

    common::MLOGD(KeyMasterWrapperFunctionID, updateOutInputConsumed, inputConsumed);
    common::MLOGD(KeyMasterWrapperFunctionID, updateOutOutputDataSize, outputData.size());
    common::MLOGD(KeyMasterWrapperFunctionID, updateStop);

    terminateLogDogMsg();
    return res;
}

uint32_t KeyMasterWrapper::finish(const int64_t operationHandle,
                                  const std::vector<int8_t>& inputData,
                                  const std::vector<int8_t>& signature,
                                  std::vector<int8_t>& outputData)
{
    KeyMasterImpl keyMasterImpl;

    initLogDogMsg();

    common::MLOGD(KeyMasterWrapperFunctionID, finishStart);
    common::MLOGD(KeyMasterWrapperFunctionID, finishInOperationHandle, operationHandle);
    common::MLOGD(KeyMasterWrapperFunctionID, finishInInputDataSize, inputData.size());
    common::MLOGD(KeyMasterWrapperFunctionID, finishInSignatureSize, signature.size());
    common::MLOGD(KeyMasterWrapperFunctionID, finishInOutputDataSize, outputData.size());

    uint32_t res = keyMasterImpl.finish(operationHandle, inputData, signature, outputData);

    common::MLOGD(KeyMasterWrapperFunctionID, finishOutOutputDataSize, outputData.size());
    common::MLOGD(KeyMasterWrapperFunctionID, finishStop);

    terminateLogDogMsg();
    return res;
}

uint32_t KeyMasterWrapper::abort(const int64_t operationHandle)
{
    KeyMasterImpl keyMasterImpl;

    initLogDogMsg();

    common::MLOGD(KeyMasterWrapperFunctionID, abortStart);
    common::MLOGD(KeyMasterWrapperFunctionID, abortInOperationHandle, operationHandle);

    uint32_t res = keyMasterImpl.abort(operationHandle);

    common::MLOGD(KeyMasterWrapperFunctionID, abortStop);
    terminateLogDogMsg();
    return res;
}

} // namespace libkeymasterwrapper
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

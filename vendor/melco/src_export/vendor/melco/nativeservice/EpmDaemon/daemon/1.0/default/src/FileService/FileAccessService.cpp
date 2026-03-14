/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileAccessService.h"

#include "IEndpointFileServiceResponseListener.h"
#include "ISetControlCommandSender.h"

#include "Tbon.h"
#include "TbonResponse.h"

#include "EpmdLog.h"

#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr uint16_t FILE_ACCESS_DESCRIPTOR_INDEX = 0x0001;

static constexpr uint16_t OPEN_METHOD_ID = 0x0000;
static constexpr uint16_t CLOSE_METHOD_ID = 0x0001;
static constexpr uint16_t READ_METHOD_ID = 0x0002;
static constexpr uint16_t WRITE_METHOD_ID = 0x0003;
static constexpr uint16_t ERASE_METHOD_ID = 0x0004;
static constexpr uint16_t VERIFY_METHOD_ID = 0x0005;
static constexpr uint16_t SIGN_METHOD_ID = 0x0006;

FileAccessService::FileAccessService(ISetControlCommandSender& sender,
                                     IEndpointFileServiceResponseListener& listener)
    : mSetControlCommandSender{sender}
    , mEndpointFileServiceResponseListener{listener}
{
}

void FileAccessService::sendFileAccessRequest(uint16_t handle,
                                              const std::vector<TbonParameter>& params,
                                              std::chrono::milliseconds timeout,
                                              bool logResponse)
{
    std::lock_guard<std::mutex> lock{mMutex};
    const auto seqId = mSetControlCommandSender.prepare(FILE_ACCESS_DESCRIPTOR_INDEX, params);
    mSetControlCommandSender.send(seqId, timeout, logResponse);
    mSeqIdToHandle.emplace(seqId, handle);
    mSeqIdToMethod.emplace(seqId, tbon_toUint8(params[0].data));
}

std::pair<bool, uint16_t> FileAccessService::getFileHandle(uint16_t seqId, bool needErase)
{
    std::pair<bool, uint16_t> result = {false, 0};

    std::lock_guard<std::mutex> lock{mMutex};
    if (mSeqIdToHandle.count(seqId)) {
        // As getFileHandle is called when response received, there is a need to remove
        // values from mSeqIdToMethod map because its values will be never used anymore
        mSeqIdToMethod.erase(seqId);
        result.first = true;
        result.second = mSeqIdToHandle[seqId];
        if (needErase) {
            mSeqIdToHandle.erase(seqId);
        }
    }

    return result;
}

uint16_t FileAccessService::getMethodId(uint16_t seqId)
{
    // Set to invalid method ID
    uint16_t result{0xFF};

    std::lock_guard<std::mutex> lock{mMutex};
    if (mSeqIdToMethod.count(seqId)) {
        result = mSeqIdToMethod[seqId];
        mSeqIdToMethod.erase(seqId);
    }

    return result;
}

void FileAccessService::open(const std::string& path)
{
    // LCOV_EXCL_START
    const std::vector<TbonParameter> OPEN_PARAM_OBJECT = {
        {TbonParamType::STRING, tbon_fromString(path)},  // Path to file
    };
    // LCOV_EXCL_STOP

    const std::vector<TbonParameter> OPEN_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(OPEN_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(OPEN_PARAM_OBJECT)},
    };

    std::lock_guard<std::mutex> lock{mMutex};
    const auto seqId = mSetControlCommandSender.prepare(FILE_ACCESS_DESCRIPTOR_INDEX, OPEN_REQUEST);

    if (mSetControlCommandSender.send(seqId, DEFAULT_AVDECC_TIMEOUT, true)) {
        mSeqIdToPath.emplace(seqId, path);
        mSeqIdToMethod.emplace(seqId, OPEN_METHOD_ID);
    }
    else {
        mEndpointFileServiceResponseListener.onOpen(path, EFileOperationStatus::SOCKET_ERROR, 0);
    }
}

void FileAccessService::close(uint16_t handle)
{
    // LCOV_EXCL_START
    const std::vector<TbonParameter> CLOSE_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(handle)},
    };
    // LCOV_EXCL_STOP

    const std::vector<TbonParameter> CLOSE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(CLOSE_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(CLOSE_PARAM_OBJECT)},
    };

    sendFileAccessRequest(handle, CLOSE_REQUEST, DEFAULT_AVDECC_TIMEOUT, true);
}

void FileAccessService::read(uint16_t handle, uint32_t offset, uint16_t count)
{
    // LCOV_EXCL_START
    const std::vector<TbonParameter> READ_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(handle)},
        {TbonParamType::UINT32, tbon_fromUint32(offset)},
        {TbonParamType::UINT16, tbon_fromUint16(count)},
    };
    // LCOV_EXCL_STOP

    const std::vector<TbonParameter> READ_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(READ_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(READ_PARAM_OBJECT)},
    };

    sendFileAccessRequest(handle, READ_REQUEST);
}

void FileAccessService::write(uint16_t handle,
                              uint32_t offset,
                              const std::vector<uint8_t>& data,
                              bool logResponse)
{
    const std::vector<TbonParameter> WRITE_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(handle)},
        {TbonParamType::UINT32, tbon_fromUint32(offset)},
        {TbonParamType::UINT8_ARR, data},
    };

    const std::vector<TbonParameter> WRITE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(WRITE_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(WRITE_PARAM_OBJECT)},
    };

    sendFileAccessRequest(handle, WRITE_REQUEST, DEFAULT_AVDECC_TIMEOUT, logResponse);
}

void FileAccessService::erase(uint16_t handle)
{
    // LCOV_EXCL_START
    const std::vector<TbonParameter> ERASE_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(handle)},
    };
    // LCOV_EXCL_STOP

    const std::vector<TbonParameter> ERASE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(ERASE_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(ERASE_PARAM_OBJECT)},
    };

    constexpr std::chrono::milliseconds ERASE_RESPONSE_TIMEOUT{10000};
    sendFileAccessRequest(handle, ERASE_REQUEST, ERASE_RESPONSE_TIMEOUT, true);
}

void FileAccessService::verify(uint16_t handle)
{
    // LCOV_EXCL_START
    const std::vector<TbonParameter> VERIFY_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(handle)},
    };
    // LCOV_EXCL_STOP

    const std::vector<TbonParameter> VERIFY_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(VERIFY_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(VERIFY_PARAM_OBJECT)},
    };

    sendFileAccessRequest(handle, VERIFY_REQUEST, DEFAULT_AVDECC_TIMEOUT, true);
}

void FileAccessService::sign(uint16_t handle, const file_signature& signature)
{
    const std::vector<TbonParameter> SIGN_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(handle)},
        {TbonParamType::UINT8_ARR,
         std::vector<uint8_t>(std::cbegin(signature), std::cend(signature))},
    };

    const std::vector<TbonParameter> SIGN_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(SIGN_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(SIGN_PARAM_OBJECT)},
    };

    sendFileAccessRequest(handle, SIGN_REQUEST, DEFAULT_AVDECC_TIMEOUT, true);
}

EFileOperationStatus parseOpenErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::NOT_FOUND;
        break;
    case 1:
        status = EFileOperationStatus::ALREADY_OPEN;
        break;
    case 2:
        status = EFileOperationStatus::MODE_NOT_SUPPORTED;
        break;
    default:
        // status is already set to UNKNOWN_ERROR
        break;
    }

    return status;
}

void FileAccessService::onOpenResponse(uint16_t seqId,
                                       TbonResponse responseType,
                                       const std::vector<TbonParameter>& responseObject)
{
    std::unique_lock<std::mutex> lock{mMutex};

    if (mSeqIdToPath.count(seqId) == 0) {
        MLOGW(LogId::FileAccessService_onOpenResponse_noSeqId, seqId);
        return;
    }

    // There is a need to remove values from mSeqIdToMethod map because
    // its values will be never used anymore
    mSeqIdToMethod.erase(seqId);

    const auto path = mSeqIdToPath[seqId];
    mSeqIdToPath.erase(seqId);

    lock.unlock();

    switch (responseType) {
    case TbonResponse::RESULT: {
        const auto handle = tbon_toUint16(responseObject[0].data);

        MLOGI(LogId::FileAccessService_onOpenResponse_success, handle);
        mEndpointFileServiceResponseListener.onOpen(path, EFileOperationStatus::OK, handle);
    } break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseOpenErrorCode(errorCode);
        auto handle = INVALID_HANDLE;

        // Spec says that "handle" field should contain handle of already opened handle if error
        // code is ALREADY_OPEN, otherwise this field should contain INVALID_HANDLE value.
        //
        // But if error code is NOT_FOUND, handle value is not present in result object, so that's
        // why this check is here.
        if (status == EFileOperationStatus::ALREADY_OPEN) {
            handle = tbon_toUint16(responseObject[1].data);
        }

        MLOGW(LogId::FileAccessService_onOpenResponse_error, handle, toString(status).c_str());
        mEndpointFileServiceResponseListener.onOpen(path, status, handle);
    } break;
    default:
        MLOGW(LogId::FileAccessService_onOpenResponse_unexpectedResponse);
        break;
    }
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

EFileOperationStatus parseCloseErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::NOT_FOUND;
        break;
    // LCOV_EXCL_START
    default:
        // status is already set to UNKNOWN_ERROR
        break;
        // LCOV_EXCL_STOP
    }

    return status;
}

void FileAccessService::onCloseResponse(uint16_t seqId,
                                        TbonResponse responseType,
                                        const std::vector<TbonParameter>& responseObject)
{
    const auto fileHandleResult = getFileHandle(seqId);

    if (!fileHandleResult.first) {
        MLOGW(LogId::FileAccessService_onCloseResponse_noSeqId, seqId);
        return;
    }

    const auto handle = fileHandleResult.second;

    switch (responseType) {
    case TbonResponse::RESULT:
        MLOGI(LogId::FileAccessService_onCloseResponse_success, handle);
        // If response type is RESULT, responseObject is empty
        mEndpointFileServiceResponseListener.onClose(handle, EFileOperationStatus::OK);
        break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseCloseErrorCode(errorCode);

        MLOGW(LogId::FileAccessService_onCloseResponse_error, handle, toString(status).c_str());
        mEndpointFileServiceResponseListener.onClose(handle, status);
    } break;
    default:
        MLOGW(LogId::FileAccessService_onCloseResponse_unexpectedResponse);
        break;
    }
}

EFileOperationStatus parseReadErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::INVALID_HANDLE;
        break;
    case 1:
        status = EFileOperationStatus::READ_NOT_PERMITTED;
        break;
    case 2:
        status = EFileOperationStatus::OFFSET_OUT_OF_RANGE;
        break;
    default:
        // status is already set to UNKNOWN_ERROR
        break;
    }

    return status;
}

void FileAccessService::onReadResponse(uint16_t seqId,
                                       TbonResponse responseType,
                                       const std::vector<TbonParameter>& responseObject)
{
    const auto fileHandleResult = getFileHandle(seqId);

    if (!fileHandleResult.first) {
        MLOGW(LogId::FileAccessService_onReadResponse_noSeqId, seqId);
        return;
    }

    const auto handle = fileHandleResult.second;

    switch (responseType) {
    case TbonResponse::RESULT:
        MLOGI(LogId::FileAccessService_onReadResponse_success);
        mEndpointFileServiceResponseListener.onRead(handle, EFileOperationStatus::OK,
                                                    responseObject[0].data);
        break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseReadErrorCode(errorCode);

        MLOGW(LogId::FileAccessService_onReadResponse_error, toString(status).c_str());
        mEndpointFileServiceResponseListener.onRead(handle, status, {});
    } break;
    default:
        MLOGW(LogId::FileAccessService_onReadResponse_unexpectedResponse);
        break;
    }
}

EFileOperationStatus parseWriteErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::INVALID_HANDLE;
        break;
    case 1:
        status = EFileOperationStatus::WRITE_NOT_PERMITTED;
        break;
    case 2:
        status = EFileOperationStatus::OFFSET_OUT_OF_RANGE;
        break;
    case 3:
        status = EFileOperationStatus::OUT_OF_MEMORY;
        break;
    default:
        // status is already set to UNKNOWN_ERROR
        break;
    }

    return status;
}

void FileAccessService::onWriteResponse(uint16_t seqId,
                                        TbonResponse responseType,
                                        const std::vector<TbonParameter>& responseObject)
{
    const auto fileHandleResult = getFileHandle(seqId);

    if (!fileHandleResult.first) {
        MLOGW(LogId::FileAccessService_onWriteResponse_noSeqId, seqId);
        return;
    }

    const auto handle = fileHandleResult.second;

    switch (responseType) {
    case TbonResponse::RESULT:
        // If response type is RESULT, responseObject is empty
        mEndpointFileServiceResponseListener.onWrite(handle, EFileOperationStatus::OK);
        break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseWriteErrorCode(errorCode);

        MLOGW(LogId::FileAccessService_onWriteResponse_error, toString(status).c_str());
        mEndpointFileServiceResponseListener.onWrite(handle, status);
    } break;
    default:
        MLOGW(LogId::FileAccessService_onWriteResponse_unexpectedResponse);
        break;
    }
}

EFileOperationStatus parseEraseErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::INVALID_HANDLE;
        break;
    case 1:
        [[fallthrough]];
    case 2:
        status = EFileOperationStatus::ERASE_NOT_PERMITTED;
        break;
    default:
        // status is already set to UNKNOWN_ERROR
        break;
    }

    return status;
}

void FileAccessService::onEraseResponse(uint16_t seqId,
                                        TbonResponse responseType,
                                        const std::vector<TbonParameter>& responseObject)
{
    const auto fileHandleResult = getFileHandle(seqId);

    if (!fileHandleResult.first) {
        MLOGW(LogId::FileAccessService_onEraseResponse_noSeqId, seqId);
        return;
    }

    const auto handle = fileHandleResult.second;

    switch (responseType) {
    case TbonResponse::RESULT:
        MLOGI(LogId::FileAccessService_onEraseResponse_success);
        // If response type is RESULT, responseObject is empty
        mEndpointFileServiceResponseListener.onErase(handle, EFileOperationStatus::OK);
        break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseEraseErrorCode(errorCode);

        MLOGW(LogId::FileAccessService_onEraseResponse_error, toString(status).c_str());
        mEndpointFileServiceResponseListener.onErase(handle, status);
    } break;
    default:
        MLOGW(LogId::FileAccessService_onEraseResponse_unexpectedResponse);
        break;
    }
}

EFileOperationStatus parseVerifyErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::INVALID_HANDLE;
        break;
    case 1:
        status = EFileOperationStatus::VERIFY_NOT_PERMITTED;
        break;
    case 2:
        status = EFileOperationStatus::FATAL_ERROR;
        break;
    default:
        // status is already set to UNKNOWN_ERROR
        break;
    }

    return status;
}

void FileAccessService::onVerifyResponse(uint16_t seqId,
                                         TbonResponse responseType,
                                         const std::vector<TbonParameter>& responseObject)
{
    const auto fileHandleResult = getFileHandle(seqId);

    if (!fileHandleResult.first) {
        MLOGW(LogId::FileAccessService_onVerifyResponse_noSeqId, seqId);
        return;
    }

    const auto handle = fileHandleResult.second;

    switch (responseType) {
    case TbonResponse::RESULT: {
        MLOGI(LogId::FileAccessService_onVerifyResponse_success);
        file_signature signature{INVALID_SIGNATURE};
        std::move(std::cbegin(responseObject[0].data), std::cend(responseObject[0].data),
                  std::begin(signature));
        mEndpointFileServiceResponseListener.onVerify(handle, EFileOperationStatus::OK, signature);
    } break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseVerifyErrorCode(errorCode);

        MLOGW(LogId::FileAccessService_onVerifyResponse_error, toString(status).c_str());
        mEndpointFileServiceResponseListener.onVerify(handle, status, {});
    } break;
    default:
        MLOGW(LogId::FileAccessService_onVerifyResponse_unexpectedResponse);
        break;
    }
}

EFileOperationStatus parseSignErrorCode(uint8_t errorCode)
{
    auto status = EFileOperationStatus::UNKNOWN_ERROR;

    switch (errorCode) {
    case 0:
        status = EFileOperationStatus::INVALID_HANDLE;
        break;
    case 1:
        status = EFileOperationStatus::SIGN_NOT_PERMITTED;
        break;
    case 2:
        status = EFileOperationStatus::FATAL_ERROR;
        break;
    default:
        // status is already set to UNKNOWN_ERROR
        break;
    }

    return status;
}

void FileAccessService::onSignResponse(uint16_t seqId,
                                       TbonResponse responseType,
                                       const std::vector<TbonParameter>& responseObject)
{
    const auto fileHandleResult = getFileHandle(seqId);

    if (!fileHandleResult.first) {
        MLOGW(LogId::FileAccessService_onSignResponse_noSeqId, seqId);
        return;
    }

    const auto handle = fileHandleResult.second;

    switch (responseType) {
    case TbonResponse::RESULT:
        if (responseObject[0].data.empty()) {
            const auto status = EFileOperationStatus::INVALID_FILE;
            MLOGW(LogId::FileAccessService_onSignResponse_error, toString(status).c_str());
            mEndpointFileServiceResponseListener.onSign(handle, status);
            return;
        }

        MLOGI(LogId::FileAccessService_onSignResponse_success);
        mEndpointFileServiceResponseListener.onSign(handle, EFileOperationStatus::OK);
        break;
    case TbonResponse::ERROR: {
        const auto errorCode = tbon_toUint8(responseObject[0].data);
        const auto status = parseSignErrorCode(errorCode);

        MLOGW(LogId::FileAccessService_onSignResponse_error, toString(status).c_str());
        mEndpointFileServiceResponseListener.onSign(handle, status);
    } break;
    default:
        MLOGW(LogId::FileAccessService_onSignResponse_unexpectedResponse);
        break;
    }
}

void FileAccessService::onResponse(const std::vector<TbonParameter>& params)
{
    const auto methodId = tbon_toUint8(params[0].data);

    const auto responseType = tbon_toEnum8<TbonResponse>(params[1].data);
    const auto responseObject = fromByteArray(params[2].data);
    const auto seqId = tbon_toUint16(params[3].data);

    switch (methodId) {
    case OPEN_METHOD_ID:
        onOpenResponse(seqId, responseType, responseObject);
        break;
    case CLOSE_METHOD_ID:
        onCloseResponse(seqId, responseType, responseObject);
        break;
    case READ_METHOD_ID:
        onReadResponse(seqId, responseType, responseObject);
        break;
    case WRITE_METHOD_ID:
        onWriteResponse(seqId, responseType, responseObject);
        break;
    case ERASE_METHOD_ID:
        onEraseResponse(seqId, responseType, responseObject);
        break;
    case VERIFY_METHOD_ID:
        onVerifyResponse(seqId, responseType, responseObject);
        break;
    case SIGN_METHOD_ID:
        onSignResponse(seqId, responseType, responseObject);
        break;
    default:
        MLOGW(LogId::FileAccessService_onResponse_unexpectedMethod, methodId);
        break;
    }
}

void FileAccessService::onTimeout(uint16_t seqId)
{
    const auto fileHandleResult = getFileHandle(seqId, false);

    if (!fileHandleResult.first) {
        if (mSeqIdToPath.count(seqId) == 0) {
            MLOGW(LogId::FileAccessService_onTimeoutResponse_noSeqId, seqId);
            return;
        }
        const auto path = mSeqIdToPath[seqId];
        mSeqIdToPath.erase(seqId);
        mEndpointFileServiceResponseListener.onOpenTimeout(path);
    }
    else {
        const auto handle = fileHandleResult.second;
        mEndpointFileServiceResponseListener.onTimeout(handle);
    }
}

void FileAccessService::onCommonError(uint16_t sequenceId, EErrorCode)
{
    static constexpr auto status = EFileOperationStatus::COMMON_ERROR;
    const auto methodId = getMethodId(sequenceId);
    const auto fileHandleResult = getFileHandle(sequenceId);

    if (methodId != OPEN_METHOD_ID) {
        // There is no need to perform this check for OPEN method
        // as handle will be invalid anyway
        // LCOV_EXCL_START
        if (!fileHandleResult.first) {
            MLOGW(LogId::FileAccessService_onCommonError_noSeqId, sequenceId);
            return;
        }
        // LCOV_EXCL_STOP
    }

    switch (methodId) {
    case OPEN_METHOD_ID: {
        std::unique_lock<std::mutex> lock{mMutex};

        if (mSeqIdToPath.count(sequenceId) == 0) {  // LCOV_EXCL_BR_LINE
            // LCOV_EXCL_START
            MLOGW(LogId::FileAccessService_onCommonError_noSeqId_OpenMethod, sequenceId);
            return;
            // LCOV_EXCL_STOP
        }
        const auto path = mSeqIdToPath[sequenceId];
        mSeqIdToPath.erase(sequenceId);
        lock.unlock();

        mEndpointFileServiceResponseListener.onOpen(path, status, INVALID_HANDLE);
        break;
    }  // LCOV_EXCL_LINE

    case CLOSE_METHOD_ID:
        mEndpointFileServiceResponseListener.onClose(fileHandleResult.second, status);
        break;
    case READ_METHOD_ID:
        mEndpointFileServiceResponseListener.onRead(fileHandleResult.second, status, {});
        break;
    case WRITE_METHOD_ID:
        mEndpointFileServiceResponseListener.onWrite(fileHandleResult.second, status);
        break;
    case ERASE_METHOD_ID:
        mEndpointFileServiceResponseListener.onErase(fileHandleResult.second, status);
        break;
    case VERIFY_METHOD_ID:
        mEndpointFileServiceResponseListener.onVerify(fileHandleResult.second, status, {});
        break;
    case SIGN_METHOD_ID:
        mEndpointFileServiceResponseListener.onSign(fileHandleResult.second, status);
        break;
    default:  // unreachable, do not try to cover it with tests
        MLOGW(LogId::FileAccessService_onCommonError_noMethodId, sequenceId);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

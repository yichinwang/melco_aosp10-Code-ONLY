/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EFileOperationStatus.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

std::string toString(EFileOperationStatus status)
{
    std::string statusStr = "UNKNOWN_ERROR";

    switch (status) {
    case EFileOperationStatus::OK:
        statusStr = "OK";
        break;
    case EFileOperationStatus::NOT_FOUND:
        statusStr = "NOT_FOUND";
        break;
    case EFileOperationStatus::ALREADY_OPEN:
        statusStr = "ALREADY_OPEN";
        break;
    case EFileOperationStatus::MODE_NOT_SUPPORTED:
        statusStr = "MODE_NOT_SUPPORTED";
        break;
    case EFileOperationStatus::INVALID_HANDLE:
        statusStr = "INVALID_HANDLE";
        break;
    case EFileOperationStatus::READ_NOT_PERMITTED:
        statusStr = "READ_NOT_PERMITTED";
        break;
    case EFileOperationStatus::WRITE_NOT_PERMITTED:
        statusStr = "WRITE_NOT_PERMITTED";
        break;
    case EFileOperationStatus::OFFSET_OUT_OF_RANGE:
        statusStr = "OFFSET_OUT_OF_RANGE";
        break;
    case EFileOperationStatus::OUT_OF_MEMORY:
        statusStr = "OUT_OF_MEMORY";
        break;
    case EFileOperationStatus::ERASE_NOT_PERMITTED:
        statusStr = "ERASE_NOT_PERMITTED";
        break;
    case EFileOperationStatus::VERIFY_NOT_PERMITTED:
        statusStr = "VERIFY_NOT_PERMITTED";
        break;
    case EFileOperationStatus::FATAL_ERROR:
        statusStr = "FATAL_ERROR";
        break;
    case EFileOperationStatus::SIGN_NOT_PERMITTED:
        statusStr = "SIGN_NOT_PERMITTED";
        break;
    case EFileOperationStatus::SOCKET_ERROR:
        statusStr = "SOCKET_ERROR";
        break;
    case EFileOperationStatus::COMMON_ERROR:
        statusStr = "COMMON_ERROR";
        break;
    default:
        // statusStr is already set to "UNKNOWN_ERROR"
        break;
    }

    return statusStr;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

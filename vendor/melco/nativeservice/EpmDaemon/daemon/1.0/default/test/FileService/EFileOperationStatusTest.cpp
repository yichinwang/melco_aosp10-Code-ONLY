/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EFileOperationStatus.h"

#include <vector>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::Eq;
using ::testing::Matcher;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

class EFileOperationStatusTest : public Test {
public:
    EFileOperationStatusTest() = default;
};

TEST_F(EFileOperationStatusTest, toStringCheckCorrectConvertion)
{
    std::vector<EFileOperationStatus> input = {EFileOperationStatus::OK,
                                               EFileOperationStatus::NOT_FOUND,
                                               EFileOperationStatus::ALREADY_OPEN,
                                               EFileOperationStatus::MODE_NOT_SUPPORTED,
                                               EFileOperationStatus::INVALID_HANDLE,
                                               EFileOperationStatus::READ_NOT_PERMITTED,
                                               EFileOperationStatus::WRITE_NOT_PERMITTED,
                                               EFileOperationStatus::OFFSET_OUT_OF_RANGE,
                                               EFileOperationStatus::OUT_OF_MEMORY,
                                               EFileOperationStatus::ERASE_NOT_PERMITTED,
                                               EFileOperationStatus::VERIFY_NOT_PERMITTED,
                                               EFileOperationStatus::FATAL_ERROR,
                                               EFileOperationStatus::SIGN_NOT_PERMITTED,
                                               EFileOperationStatus::INVALID_FILE,
                                               EFileOperationStatus::SOCKET_ERROR,
                                               EFileOperationStatus::COMMON_ERROR,
                                               EFileOperationStatus::UNKNOWN_ERROR};

    std::vector<std::string> expected = {"OK",
                                         "NOT_FOUND",
                                         "ALREADY_OPEN",
                                         "MODE_NOT_SUPPORTED",
                                         "INVALID_HANDLE",
                                         "READ_NOT_PERMITTED",
                                         "WRITE_NOT_PERMITTED",
                                         "OFFSET_OUT_OF_RANGE",
                                         "OUT_OF_MEMORY",
                                         "ERASE_NOT_PERMITTED",
                                         "VERIFY_NOT_PERMITTED",
                                         "FATAL_ERROR",
                                         "SIGN_NOT_PERMITTED",
                                         "UNKNOWN_ERROR",
                                         "SOCKET_ERROR",
                                         "COMMON_ERROR",
                                         "UNKNOWN_ERROR"};

    for (size_t i = 0; i < input.size(); i++) {
        EXPECT_EQ(expected[i], toString(input[i]));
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

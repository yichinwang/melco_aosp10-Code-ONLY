/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrFsmContext.h"
#include "Defs.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

TEST(FdrFsmContextTest, Default_values)
{
    FdrFsmContext context;

    EXPECT_EQ(INVALID_HANDLE, context.getCurrentHandle());
    EXPECT_EQ("", context.getCurrentFileName());
    EXPECT_EQ(0U, context.getSystemLogSize());
}

TEST(FdrFsmContextTest, set_get_current_handle)
{
    FdrFsmContext context;
    constexpr uint16_t handle = 0xAA;

    context.setCurrentHandle(handle);

    EXPECT_EQ(handle, context.getCurrentHandle());
}

TEST(FdrFsmContextTest, set_get_file_name)
{
    FdrFsmContext context;
    const std::string fileName = "NAME";

    context.setCurrentFileName(fileName);

    EXPECT_EQ(fileName, context.getCurrentFileName());
}

TEST(FdrFsmContextTest, set_get_logfile_size)
{
    FdrFsmContext context;
    constexpr uint32_t logFileSize = 0xFAFA;

    context.setSystemLogSize(logFileSize);

    EXPECT_EQ(logFileSize, context.getSystemLogSize());
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

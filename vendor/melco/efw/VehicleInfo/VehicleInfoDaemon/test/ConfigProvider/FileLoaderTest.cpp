/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileLoader.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TEST(FileLoaderTest, trigger_all_destructors_for_different_memory_types)
{
    auto fileLoader{std::make_unique<FileLoader>()};
}

TEST(FileLoaderTest, must_return_empty_string_if_received_empty_string)
{
    FileLoader fileLoader;
    const std::string emptyPath{""};
    ASSERT_TRUE(fileLoader.getContent(emptyPath).empty());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

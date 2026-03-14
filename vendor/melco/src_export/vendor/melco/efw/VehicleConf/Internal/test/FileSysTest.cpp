/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSys.h"
#include "mock/OSFileSystemAdapter/MockOSFileSystemAdapter.h"

#include <gtest/gtest.h>
#include <libVehicleConfigInternal.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

std::vector<std::pair<int, std::string>> getTestPaths()
{
    // first - dir num; second - dir path
    std::vector<std::pair<int, std::string>> testPaths{
        {10, {"dir/dir/dir/dir/dir/dir/dir/dir/dir/dir/filename.ext"}},
        {8, {"dir/dir/dir/dir/dir/dir/dir/dir/filename"}}};

    return testPaths;
}

class FileSysTest : public ::testing::Test {
protected:
    FileSysTest()
        : mMockOSFileSystemAdapter(std::make_shared<MockOSFileSystemAdapter>())
        , mUutFileSys(std::make_unique<FileSys>(mMockOSFileSystemAdapter))
        , mTestPaths(getTestPaths())
    {
        InitializeLibVehicleConfigInternalLogMessages();
    }

    void TearDown() override { TerminateLibVehicleConfigInternalLogMessages(); }

    std::shared_ptr<MockOSFileSystemAdapter> mMockOSFileSystemAdapter;
    std::unique_ptr<IFileSys> mUutFileSys;

    static const int SUCCESS = 0;
    static const mode_t mModeDir = 0100;
    const std::vector<std::pair<int, std::string>> mTestPaths;
};

TEST_F(FileSysTest, must_be_executed_times_as_the_num_of_folders)
{
    for (const std::pair<int, std::string>& testPathPair : mTestPaths) {
        EXPECT_CALL(*mMockOSFileSystemAdapter, makeDirectory(_, mModeDir))
            .Times(testPathPair.first)
            .WillRepeatedly(Return(SUCCESS));
        const bool actual = mUutFileSys->mkDirsIfNeeded(testPathPair.second, mModeDir);
        Mock::VerifyAndClearExpectations(&*mMockOSFileSystemAdapter);
        ASSERT_TRUE(actual);
    }
}

TEST_F(FileSysTest, must_be_executed_times_as_the_num_of_folders_despite_that_folders_are_exist)
{
    for (const std::pair<int, std::string>& testPathPair : mTestPaths) {
        EXPECT_CALL(*mMockOSFileSystemAdapter, makeDirectory(_, mModeDir))
            .Times(testPathPair.first)
            .WillRepeatedly(Return(EEXIST));
        const bool actual = mUutFileSys->mkDirsIfNeeded(testPathPair.second, mModeDir);
        Mock::VerifyAndClearExpectations(&*mMockOSFileSystemAdapter);
        ASSERT_TRUE(actual);
    }
}

TEST_F(FileSysTest, must_be_stoped_when_folder_creation_fails)
{
    for (const std::pair<int, std::string>& testPathPair : mTestPaths) {
        EXPECT_CALL(*mMockOSFileSystemAdapter, makeDirectory(_, mModeDir))
            .Times(2)
            .WillOnce(Return(SUCCESS))
            .WillRepeatedly(Return(EPERM));
        const bool actual = mUutFileSys->mkDirsIfNeeded(testPathPair.second, mModeDir);
        Mock::VerifyAndClearExpectations(&*mMockOSFileSystemAdapter);
        ASSERT_FALSE(actual);
    }
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

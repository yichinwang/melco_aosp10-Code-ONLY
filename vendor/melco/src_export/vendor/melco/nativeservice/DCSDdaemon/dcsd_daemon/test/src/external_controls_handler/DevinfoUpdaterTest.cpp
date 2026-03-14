/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DcsdTypeReaderMock.h"
#include "DevinfoPartitionConfigMock.h"
#include "IoDeviceMock.h"
#include "devinfo_updater.h"
#include "mock/mock_IExecutor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class DevinfoUpdaterTest : public ::testing::Test {
public:
    DevinfoUpdaterTest()
        : mDevinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                          mDevinfoPartitionConfigMock}
    {
    }

protected:
    NiceMock<IoDeviceMock> mIoDeviceMock;
    NiceMock<common::mock_IExecutor> mExecutorMock;
    NiceMock<DcsdTypeReaderMock> mDcsdTypeReaderMock;
    NiceMock<DevinfoPartitionConfigMock> mDevinfoPartitionConfigMock;

    DevinfoUpdater mDevinfoUpdater;
};

TEST_F(DevinfoUpdaterTest, ctorDcsdTypeSuccessTest)
{
    DisplayType dcsdType{"dcsd", 0, 0, 0};
    EXPECT_CALL(mDcsdTypeReaderMock, GetCurrentCsdType()).WillOnce(Return(dcsdType));
    DevinfoUpdater devinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                                  mDevinfoPartitionConfigMock};
}

TEST_F(DevinfoUpdaterTest, ctorAcsdTypeSuccessTest)
{
    DisplayType acsdType{"acsd", 0, 0, 0};
    EXPECT_CALL(mDcsdTypeReaderMock, GetCurrentCsdType()).WillOnce(Return(acsdType));
    EXPECT_CALL(mExecutorMock, execute(_)).Times(1);
    DevinfoUpdater devinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                                  mDevinfoPartitionConfigMock};
}

TEST_F(DevinfoUpdaterTest, setDisplayResolutionAndAngleTest)
{
    DisplayType dcsdType{"dcsd", 0, 0, 0};
    EXPECT_CALL(mDcsdTypeReaderMock, GetCurrentCsdType()).WillOnce(Return(dcsdType));
    DevinfoUpdater devinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                                  mDevinfoPartitionConfigMock};
    devinfoUpdater.setDisplayResolutionAndAngle(DcsdType::DCSD_10_1P_MT);
}

TEST_F(DevinfoUpdaterTest, setDisplayResolutionAndAngleFailTest)
{
    DisplayType dcsdType{"dcsd", 0, 0, 0};
    EXPECT_CALL(mDcsdTypeReaderMock, GetCurrentCsdType()).WillOnce(Return(dcsdType));
    DevinfoUpdater devinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                                  mDevinfoPartitionConfigMock};
    devinfoUpdater.setDisplayResolutionAndAngle((DcsdType)16);
}

TEST_F(DevinfoUpdaterTest, clearDevinfoTest)
{
    DisplayType dcsdType{"dcsd", 0, 0, 0};
    EXPECT_CALL(mDcsdTypeReaderMock, GetCurrentCsdType()).WillOnce(Return(dcsdType));
    EXPECT_CALL(mExecutorMock, execute(_)).Times(1);
    DevinfoUpdater devinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                                  mDevinfoPartitionConfigMock};
    devinfoUpdater.clearDevinfo();
}

TEST_F(DevinfoUpdaterTest, readAndUpdateMeDevinfoFileTest)
{
    DisplayType dcsdType{"dcsd", 0, 0, 0};
    std::function<void(void)> taskFunction{};
    EXPECT_CALL(mDcsdTypeReaderMock, GetCurrentCsdType()).WillOnce(Return(dcsdType));
    DevinfoUpdater devinfoUpdater{mIoDeviceMock, mExecutorMock, mDcsdTypeReaderMock,
                                  mDevinfoPartitionConfigMock};
    devinfoUpdater.clearDevinfo();
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DeviceID.h"
#include "FileSystemOperations_mock.h"

using ::testing::SetArgReferee;
using ::testing::Return;
using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class DeviceID_test: public ::testing::Test
{
public:
    std::unique_ptr<DeviceID> devId;
    std::shared_ptr<FileSystemOperationsMock> fso;
    const std::string DEV_ID = "739848515";

    DeviceID_test()
    {
        fso = std::make_shared<FileSystemOperationsMock>();
        devId = std::make_unique<DeviceID>(fso);
    }
    ~DeviceID_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(DeviceID_test, getDeviceId_NF)
{
    EXPECT_CALL(*fso, getFileContentString(DEVICE_ID_PATH, _))
        .WillOnce(DoAll(SetArgReferee<1>(DEV_ID),
                        Return(IOErrorCode::OK)));

    std::string out;
    EXPECT_TRUE(devId->getDeviceId(out));
    EXPECT_EQ(out, DEV_ID);
}

TEST_F(DeviceID_test, getDeviceId_fso_EF)
{
    EXPECT_CALL(*fso, getFileContentString(DEVICE_ID_PATH, _))
        .WillOnce(Return(IOErrorCode::READ_ERROR));

    std::string out;
    EXPECT_FALSE(devId->getDeviceId(out));
}

TEST_F(DeviceID_test, getDeviceId_emptyOut_EF)
{
    EXPECT_CALL(*fso, getFileContentString(DEVICE_ID_PATH, _))
        .WillOnce(DoAll(SetArgReferee<1>(std::string()),
                        Return(IOErrorCode::OK)));

    std::string out;
    EXPECT_FALSE(devId->getDeviceId(out));
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */

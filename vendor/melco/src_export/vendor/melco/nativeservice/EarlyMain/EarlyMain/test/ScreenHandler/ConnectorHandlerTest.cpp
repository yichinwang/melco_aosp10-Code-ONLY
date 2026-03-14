/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConnectorInformationHandler.h"
#include "IDrmDeviceMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class ConnectorInformationHandlerTest : public ::testing::Test {
public:
    ConnectorInformationHandlerTest()
        : mConnectorInformationHandler(mIDrmDeviceMock)
    {
    }

protected:
    drmModeRes mRes;
    NiceMock<IDrmDeviceMock> mIDrmDeviceMock;
    ConnectorInformationHandler mConnectorInformationHandler;
};

TEST_F(ConnectorInformationHandlerTest, drm_get_connector_res_fail_test)
{
    auto returnValue = mConnectorInformationHandler.getConnectedConnectors(nullptr);
    EXPECT_EQ(returnValue.size(), size_t(0));
}

TEST_F(ConnectorInformationHandlerTest, drm_get_connector_fail_test)
{
    constexpr auto numberOfConnectors = 1;
    mRes.count_connectors = numberOfConnectors;
    uint32_t connectors_id[]{141};
    mRes.connectors = connectors_id;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetConnector(_)).WillOnce(Return(nullptr));
    auto returnValue = mConnectorInformationHandler.getConnectedConnectors(&mRes);
    EXPECT_EQ(returnValue.size(), size_t(0));
}

TEST_F(ConnectorInformationHandlerTest, connector_disconected_fail_test)
{
    constexpr auto numberOfConnectors = 1;
    mRes.count_connectors = numberOfConnectors;
    uint32_t connectors_id[]{141};
    mRes.connectors = connectors_id;
    drmModeConnector connectors[numberOfConnectors]{};
    connectors[0].connection = drmModeConnection::DRM_MODE_DISCONNECTED;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetConnector(_)).WillOnce(Return(&connectors[0]));
    auto returnValue = mConnectorInformationHandler.getConnectedConnectors(&mRes);
    EXPECT_EQ(returnValue.size(), size_t(0));
}

TEST_F(ConnectorInformationHandlerTest, connector_have_not_modes_fail_test)
{
    constexpr auto numberOfConnectors = 1;
    mRes.count_connectors = numberOfConnectors;
    uint32_t connectors_id[]{141};
    mRes.connectors = connectors_id;
    drmModeConnector connectors[numberOfConnectors]{};
    connectors[0].connection = drmModeConnection::DRM_MODE_CONNECTED;
    connectors[0].count_modes = 0;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetConnector(_)).WillOnce(Return(&connectors[0]));
    auto returnValue = mConnectorInformationHandler.getConnectedConnectors(&mRes);
    EXPECT_EQ(returnValue.size(), size_t(0));
}

TEST_F(ConnectorInformationHandlerTest, connector_have_not_enc_fail_test)
{
    constexpr auto numberOfConnectors = 1;
    mRes.count_connectors = numberOfConnectors;
    uint32_t connectors_id[]{141};
    mRes.connectors = connectors_id;
    drmModeConnector connectors[numberOfConnectors]{};
    connectors[0].connection = drmModeConnection::DRM_MODE_CONNECTED;
    connectors[0].count_modes = 1;
    EXPECT_CALL(mIDrmDeviceMock, drmModeGetConnector(_)).WillOnce(Return(&connectors[0]));
    auto returnValue = mConnectorInformationHandler.getConnectedConnectors(&mRes);
    EXPECT_EQ(returnValue.size(), size_t(1));
    EXPECT_EQ(returnValue[0], &connectors[0]);
}

TEST_F(ConnectorInformationHandlerTest, drm_free_connector_test)
{
    constexpr auto numberOfConnectors = 4;
    std::vector<drmModeConnector*> connectorsPtr;
    for (int i = 0; i < numberOfConnectors; ++i) {
        connectorsPtr.push_back(new drmModeConnector);
    }
    EXPECT_CALL(mIDrmDeviceMock, drmModeFreeConnector(_)).Times(numberOfConnectors);
    mConnectorInformationHandler.freeConnectors(connectorsPtr);
    for (auto connector : connectorsPtr) {
        delete connector;
    }
}

TEST_F(ConnectorInformationHandlerTest, trigger_all_destructors_test)
{
    std::make_unique<ConnectorInformationHandler>(mIDrmDeviceMock);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

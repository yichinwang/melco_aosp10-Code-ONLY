/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "ChangeNotificationHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

/**
 * This test verifies that the getters return correct values.
 */
TEST(ChangeNotificationHandlerTest, GettersCall)
{
    // Arrangements
    ChangeNotificationHandler mChangeNotificationHandler;
    INotificationHandler* m_ptrINotificationHandler = NULL;
    IListenerHolder* m_ptrIListenerHolder = NULL;

    // Action
    m_ptrINotificationHandler = &mChangeNotificationHandler.getNotificationHandler();
    m_ptrIListenerHolder = &mChangeNotificationHandler.getListenerHolder();

    // Expectations
    EXPECT_TRUE(m_ptrINotificationHandler);
    EXPECT_TRUE(m_ptrIListenerHolder);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

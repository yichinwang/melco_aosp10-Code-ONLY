/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigDaemon.h"
#include "VehicleConfigReaderInternal.h"
#include "VehicleConfigWriterInternal.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

VehicleConfigDaemon::VehicleConfigDaemon(std::unique_ptr<IVehicleConfigMessageServer> messageServer,
                                         std::unique_ptr<impl::VehicleConfigReaderInternal> reader,
                                         std::unique_ptr<impl::VehicleConfigWriterInternal> writer)
    : m_messageServer(std::move(messageServer))
    , m_reader(std::move(reader))
    , m_writer(std::move(writer))
{
}

bool VehicleConfigDaemon::start()
{
    m_messageServer->initialize({}, {});

    m_messageServer->setMessageHandler(VehicleConfigMessageID::GetByte,
                                       &VehicleConfigDaemon::onGetByte, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::GetInt,
                                       &VehicleConfigDaemon::onGetInt, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::GetString,
                                       &VehicleConfigDaemon::onGetString, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::GetArray,
                                       &VehicleConfigDaemon::onGetArray, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::GetSize,
                                       &VehicleConfigDaemon::onGetSize, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::GetAllKeys,
                                       &VehicleConfigDaemon::onGetAllKeys, this);

    m_messageServer->setMessageHandler(VehicleConfigMessageID::SetByte,
                                       &VehicleConfigDaemon::onSetByte, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::SetInt,
                                       &VehicleConfigDaemon::onSetInt, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::SetString,
                                       &VehicleConfigDaemon::onSetString, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::SetArray,
                                       &VehicleConfigDaemon::onSetArray, this);
    m_messageServer->setMessageHandler(VehicleConfigMessageID::InitializeAllConfig,
                                       &VehicleConfigDaemon::onInitializeAllConfig, this);

    return m_messageServer->start();
}

void VehicleConfigDaemon::onGetByte(SessionID sessionID, common::UUID requestID, std::string key)
{
    uint8_t value = 0;
    int result = m_reader->getByte(std::move(key), value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::GetByteResult,
                                 std::move(requestID), result, value);
}

void VehicleConfigDaemon::onGetInt(SessionID sessionID, common::UUID requestID, std::string key)
{
    int32_t value = 0;
    int result = m_reader->getInt(std::move(key), value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::GetIntResult,
                                 std::move(requestID), result, value);
}

void VehicleConfigDaemon::onGetString(SessionID sessionID, common::UUID requestID, std::string key)
{
    std::string value;
    int result = m_reader->getString(std::move(key), value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::GetStringResult,
                                 std::move(requestID), result, value);
}

void VehicleConfigDaemon::onGetArray(SessionID sessionID, common::UUID requestID, std::string key)
{
    std::vector<uint8_t> value;
    int result = m_reader->getByteArray(key, value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::GetArrayResult,
                                 std::move(requestID), result, value);
}

void VehicleConfigDaemon::onGetSize(SessionID sessionID, common::UUID requestID, std::string key)
{
    std::size_t value = 0;
    int result = m_reader->getValueSizeInBytes(key, value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::GetSizeResult,
                                 std::move(requestID), result, value);
}

void VehicleConfigDaemon::onGetAllKeys(SessionID sessionID, common::UUID requestID)
{
    std::vector<KeyInfo> keys;
    int result = m_reader->getAllKeys(keys);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::GetAllKeysResult,
                                 std::move(requestID), result, keys);
}

void VehicleConfigDaemon::onSetByte(SessionID sessionID,
                                    common::UUID requestID,
                                    std::string key,
                                    uint8_t value)
{
    int result = m_writer->setByte(key, value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::SetByteResult,
                                 std::move(requestID), result);
}

void VehicleConfigDaemon::onSetInt(SessionID sessionID,
                                   common::UUID requestID,
                                   std::string key,
                                   int32_t value)
{
    int result = m_writer->setInt(key, value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::SetIntResult,
                                 std::move(requestID), result);
}

void VehicleConfigDaemon::onSetString(SessionID sessionID,
                                      common::UUID requestID,
                                      std::string key,
                                      std::string value)
{
    int result = m_writer->setString(key, value);
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::SetStringResult,
                                 std::move(requestID), result);
}

void VehicleConfigDaemon::onSetArray(SessionID sessionID,
                                     common::UUID requestID,
                                     std::string key,
                                     std::vector<uint8_t> value)
{
    int result = m_writer->setByteArray(key, value.data(), value.size());
    m_messageServer->sendMessage(std::move(sessionID), VehicleConfigMessageID::SetArrayResult,
                                 std::move(requestID), result);
}

void VehicleConfigDaemon::onInitializeAllConfig(SessionID sessionID, common::UUID requestID)
{
    int result = m_writer->initializeAllConfig();
    m_messageServer->sendMessage(std::move(sessionID),
                                 VehicleConfigMessageID::InitializeAllConfigResult,
                                 std::move(requestID), result);
}

}  // namespace impl
}  // namespace  vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

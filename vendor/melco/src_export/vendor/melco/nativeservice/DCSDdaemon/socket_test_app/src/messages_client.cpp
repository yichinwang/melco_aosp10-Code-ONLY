/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "messages_client.h"

MessagesClient::MessagesClient(std::unique_ptr<Messenger<dscd_server::Commands>> messenger)
    : messenger_(std::move(messenger))
{
    bool result = messenger_->initialize([]() { LOGI("Connection closed"); },
                                         []() { LOGI("Connection resumed"); });
    LOGI("MessagesClient::initialize result %d", result);

    messenger_->setMessageHandler(dscd_server::Commands::DisplayStateChanged,
                                  &MessagesClient::onGetResult, this);
    messenger_->setMessageHandler(dscd_server::Commands::ScreenTouchDelayReached,
                                  &MessagesClient::onScreenLock, this);
    messenger_->setMessageHandler(dscd_server::Commands::ScreenTouchReleased,
                                  &MessagesClient::onScreenRelease, this);
    result = messenger_->connect();
    LOGI("MessagesClient::initialize connect %d", result);
}

MessagesClient::~MessagesClient()
{
    messenger_->disconnect();
    LOGI("MessagesClient::disconnect");
}

void MessagesClient::onGetResult(bool result) { LOGI("result %d", result); }

void MessagesClient::onScreenLock(bool) { LOGI("Screen Lock"); }

void MessagesClient::onScreenRelease(bool) { LOGI("Screen Release"); }

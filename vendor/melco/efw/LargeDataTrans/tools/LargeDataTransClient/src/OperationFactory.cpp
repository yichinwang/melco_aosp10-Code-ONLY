/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OperationFactory.h"
#include "IOperation.h"
#include "OperationBuilders.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace client {

OperationFactory::OperationFactory()
{
    addBuilder(std::make_unique<SendOperationBuilder>());
    addBuilder(std::make_unique<CyclRecvOperationBuilder>());
}

OperationFactory::~OperationFactory() = default;

std::unique_ptr<IOperation> OperationFactory::createOperation(const std::string& name,
                                                              cpucom::v2::ICpuCom& cpuCom,
                                                              ILargeDataTrans& ldt,
                                                              int argc,
                                                              char* argv[])
{
    std::unique_ptr<IOperation> operation;
    auto it = m_builders.find(name);
    if (it != m_builders.end()) {
        operation = it->second->createOperation(cpuCom, ldt, argc, argv);
    }
    return operation;
}

auto OperationFactory::getBuilders() const -> const OperationBuilders& { return m_builders; }

void OperationFactory::addBuilder(std::unique_ptr<IOperationBuilder> builder)
{
    m_builders.insert({builder->getName(), std::move(builder)});
}

}  // namespace client
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

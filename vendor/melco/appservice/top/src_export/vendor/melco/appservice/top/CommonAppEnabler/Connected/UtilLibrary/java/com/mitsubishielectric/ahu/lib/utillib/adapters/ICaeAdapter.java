/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters;

/**
 * This interface defines the API that is common for all "adapter" units and that is used
 * by "service" units that manage these "adapter" units.
 *
 * It is acceptable that some methods can be unused in some implementations due to
 * the specifics of the "adapter" unit. In this case, the corresponding comment
 * must be left and a default value must be returned if needed.
 *
 * An "adapter" unit must restrain attempts to request external dependency and return default
 * values on API invocations if this "adapter" unit has not been initialized (a valid connection
 * has not been injected by a "service" unit). An "adapter" unit is considered to be initialized
 * if the "initializeConnection()" API is successfully completed.
 * An "adapter" unit becomes uninitialized again if the following happens:
 *     1) The "terminateConnection()" API is invoked;
 *
 * @param <ConnectionType> denotes an interface of an external dependency the specific "adapter"
 * unit works with
 */
public interface ICaeAdapter<ConnectionType> {
    /**
     * This method is used by a "service" unit to initialize an "adapter" unit by providing
     * a valid instance of an external dependency that implements the defined interface.
     * @param connInstance An instance of an external dependency that is injected by a "service"
     *        unit. This instance is used by an "adapter" unit to intercommunicate with
     *        the external module. The type of interface that represents the external module
     *        is defined by an "adapter" unit but the following requirement must be met:
     *            1) Try to use as high-level interface of an external dependency as possible.
     *               It means that providing a raw IBinder is forbidden. Instead, either
     *               the already converted instance of an AIDL interface must be injected or
     *               the instance of a manager that manages the binder (preferable if possible).
     * @return the status of this operation. Default value is "false".
     * Positive status is returned if all the required actions on the injected connection
     * have been performed including (but not limited to):
     *     1) registration of callbacks to the external dependency using the provided connection;
     *     2) any additional actions on the provided connection to properly initialize "adapter";
     *     3) initializing util fields that are needed for proper operating of an "adapter" unit.
     */
    public boolean initializeConnection(ConnectionType connInstance);

    /**
     * This method is used by a "service" unit to terminate the "adapter" unit in
     * the following cases:
     *     1) A connection to an external dependency has been invalidated;
     *     2) "service" unit is processing "onDestroy()" lifecycle event.
     * Having completed this operation, an "adapter" unit must not be longer capable
     * of communicating with an external dependency because the connection
     * is not valid anymore and, it is considered uninitialized. It is basically an
     * opposite operation to the "initializeConnection()" and everything must be
     * reset and resources are freed.
     * @return the status of this operation. Default value is "true".
     */
    public boolean terminateConnection();

    /**
     * This method is used by public methods to check that external service/adapters are initialised
     * @return true if service/adapters are initialised
     */
    public boolean isAdapterInitialized();
}
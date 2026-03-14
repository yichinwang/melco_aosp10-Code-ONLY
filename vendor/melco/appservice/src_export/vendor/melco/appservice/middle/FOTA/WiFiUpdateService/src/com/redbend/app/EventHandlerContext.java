/*
 *******************************************************************************
 *
 * EventHandlerContext.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Executes the event handler.
 */

package com.redbend.app;

/**
 * Event handler execute
 */
public interface EventHandlerContext {
	
/**
 * Execute the event handler.
 *
 * @param	handler		The event handler
 * @ev		ev			The event
 */
	public void exec(EventHandler handler, Event ev, int flowId, int uiMode);
}

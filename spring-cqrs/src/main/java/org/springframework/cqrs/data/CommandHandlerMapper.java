/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.cqrs.data;

import java.lang.reflect.Method;

import org.jspecify.annotations.Nullable;

public final class CommandHandlerMapper {

	private @Nullable String commandName;
	private @Nullable Class<?> commandClass;
	private @Nullable Class<?> handlerClass;
	private @Nullable Method commandMethod;
	private @Nullable Method handlerMethod;
	private @Nullable Object handler;

	public CommandHandlerMapper() {
	}

	public CommandHandlerMapper(@Nullable String commandName, @Nullable Class<?> commandClass, @Nullable Class<?> handlerClass, @Nullable Method commandMethod, @Nullable Method handlerMethod, @Nullable Object handler) {
		this.commandName = commandName;
		this.commandClass = commandClass;
		this.handlerClass = handlerClass;
		this.commandMethod = commandMethod;
		this.handlerMethod = handlerMethod;
		this.handler = handler;
	}

	public @Nullable String getCommandName() {
		return this.commandName;
	}

	public void setCommandName(@Nullable String commandName) {
		this.commandName = commandName;
	}

	public @Nullable Class<?> getCommandClass() {
		return this.commandClass;
	}

	public void setCommandClass(@Nullable Class<?> commandClass) {
		this.commandClass = commandClass;
	}

	public @Nullable Class<?> getHandlerClass() {
		return this.handlerClass;
	}

	public void setHandlerClass(@Nullable Class<?> handlerClass) {
		this.handlerClass = handlerClass;
	}

	public @Nullable Method getCommandMethod() {
		return this.commandMethod;
	}

	public void setCommandMethod(@Nullable Method commandMethod) {
		this.commandMethod = commandMethod;
	}

	public @Nullable Method getHandlerMethod() {
		return this.handlerMethod;
	}

	public void setHandlerMethod(@Nullable Method handlerMethod) {
		this.handlerMethod = handlerMethod;
	}

	public @Nullable Object getHandler() {
		return this.handler;
	}

	public void setHandler(@Nullable Object handler) {
		this.handler = handler;
	}

}

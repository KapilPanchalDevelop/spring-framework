/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.cqrs.infrastructure;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.context.ApplicationContext;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.cqrs.annotations.Command;
import org.springframework.cqrs.annotations.Handler;
import org.springframework.cqrs.data.CommandHandlerMapper;
import org.springframework.cqrs.handler.CommandHandler;

/**
 * CQRS Indicates that an annotated class is a "Service", originally defined by Domain-Driven
 * Design (Evans, 2003) as "an operation offered as an interface that stands alone in the
 * model, with no encapsulated state."
 *
 * <p>May also indicate that a class is a "Business Service Facade" (in the Core J2EE
 * patterns sense), or something similar. This annotation is a general-purpose stereotype
 * and individual teams may narrow their semantics and use as appropriate.
 *
 * <p>This annotation serves as a specialization of,
 * allowing for implementation classes to be autodetected through classpath scanning.
 *
 * @author Kapil Panchal
 * @since 2.5
 * @see CommandExecutor
 */
public class CommandExecutor {

	private static final Log log = LogFactory.getLog(CommandExecutor.class);
	private static final Map<String, String> commandMap = new LinkedHashMap<>();
	private static final Map<String, CommandHandlerMapper> commandHandlerMapper = new LinkedHashMap<>();
	private static final Map<String, String> handlerMap = new LinkedHashMap<>();

	private final ApplicationContext context;

	/**
	 * Create a new {@code CommandExecutor}.
	 * @param context the application context to inspect
	 */
	public CommandExecutor(ApplicationContext context) {
		this.context = context;
	}

	/**
	 * Log the names and types of beans in the application context.
	 */
	public void log() {
		log.info("==================Executing context===================");

		for (String beanName : this.context.getBeanDefinitionNames()) {
			Class<?> beanType = this.context.getType(beanName);
			if (beanType != null) {
				Map<Method, Command> annotatedMethods = MethodIntrospector.selectMethods(beanType,
						(MethodIntrospector.MetadataLookup<Command>) method ->
								AnnotatedElementUtils.findMergedAnnotation(method, Command.class));
				for (Map.Entry<Method, Command> entry : annotatedMethods.entrySet()) {
					String commandName = entry.getValue().name();
					Method commandMethod = entry.getKey();
					Class<?>[] parameterTypes = commandMethod.getParameterTypes();
					commandMap.putIfAbsent(commandName, beanType.getName() + "#" +
							commandMethod.getName());
					commandHandlerMapper.putIfAbsent(commandName, new CommandHandlerMapper(
							commandName, (parameterTypes.length > 0 ? parameterTypes[0] : null), null, commandMethod, null));
				}
			}
		}

		for (String beanName : this.context.getBeanDefinitionNames()) {
			Class<?> beanType = this.context.getType(beanName);
			if (beanType != null && beanType.isAnnotationPresent(Handler.class)) {
				handlerMap.putIfAbsent(beanName, beanType.getName());
				String commandName = beanType.getAnnotation(Handler.class).name();
				CommandHandlerMapper mapper = commandHandlerMapper.get(commandName);
				if (mapper != null) {
					Class<?> commandClass = mapper.getCommandClass();
					if (commandClass == null) {
						throw new IllegalStateException("No command parameter found for " + commandName);
					}
					Method handlerMethod;
					try {
						handlerMethod = beanType.getMethod("handle", commandClass);
					}
					catch (NoSuchMethodException ex) {
						throw new IllegalStateException("No handle method found on " +
								beanType.getName() + " for command " + commandName, ex);
					}
					mapper.setHandlerClass(beanType);
					mapper.setHandlerMethod(handlerMethod);
				}
			}
		}

		log.info("Command Map: " + commandMap);
		log.info("Handler Map: " + handlerMap);
		log.info("CommandHandlerMapper: " + commandHandlerMapper);
		log.info("==================End===================");
	}

	/**
	 * Dispatch the names and types of beans in the application context.
	 */
	public <REQ, RES> Supplier<RES> dispatch(
			CommandHandler<REQ, RES> handler, REQ command) {
		return () -> handler.handle(command);
	}

}

/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.cqrs.infrastructure;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.context.ApplicationContext;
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
	private static final Map<String, String> beanMap = new LinkedHashMap<>();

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
		for(String beanName : this.context.getBeanDefinitionNames()) {
			Class<?> beanType = this.context.getType(beanName);
//			log.info("beanName: " + beanName + " : " + beanType);
			beanMap.putIfAbsent(beanName.toLowerCase(Locale.ROOT), beanName.toLowerCase(Locale.ROOT));
		}
		for(Map.Entry<String, String> entry : beanMap.entrySet()) {
			System.out.println(entry.getValue());
		}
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

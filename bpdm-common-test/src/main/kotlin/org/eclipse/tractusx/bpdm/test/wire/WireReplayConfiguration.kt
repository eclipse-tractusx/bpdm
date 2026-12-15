/*******************************************************************************
 * Copyright (c) 2021 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 ******************************************************************************/

package org.eclipse.tractusx.bpdm.test.wire

import org.aopalliance.intercept.MethodInterceptor
import org.eclipse.tractusx.bpdm.common.util.BpdmClientCreateProperties
import org.eclipse.tractusx.bpdm.common.util.BpdmWebClientProvider
import org.springframework.aop.framework.Advised
import org.springframework.aop.framework.ProxyFactory
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.config.BeanPostProcessor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.web.reactive.function.client.WebClient
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/**
 * Connects the application context to the wire regression check: every web client reports its exchanges, and the services
 * a test triggers in code report their process steps.
 *
 * A service module imports it and declares its trigger services as a [WireTriggers] bean.
 */
@Configuration
class WireReplayConfiguration {

    companion object {

        /**
         * Wraps the application's web client provider so that each client it builds reports its exchanges.
         */
        @Bean
        @JvmStatic
        fun wireReplayWebClientProviderPostProcessor(environment: Environment) = object : BeanPostProcessor {
            override fun postProcessAfterInitialization(bean: Any, beanName: String): Any =
                if (bean is BpdmWebClientProvider) WireReplayWebClientProvider(bean, environment) else bean
        }
    }
}

/**
 * Builds the clients of the wrapped provider with the wire filter attached.
 */
class WireReplayWebClientProvider(
    private val delegate: BpdmWebClientProvider,
    private val environment: Environment
) : BpdmWebClientProvider {

    override fun builder(properties: BpdmClientCreateProperties): WebClient.Builder =
        delegate.builder(properties).filter(
            WireReplayFilter(properties) { url -> url.port.toString() == environment.getProperty(LOCAL_SERVER_PORT) }
        )

    companion object {
        private const val LOCAL_SERVER_PORT = "local.server.port"
    }
}

/**
 * Records a call to a public method without parameters on one of the [serviceClasses] as a process step, and triggers a
 * recorded step again during a replay.
 *
 * Only the outermost call counts, so that a trigger service calling another one records a single step.
 */
class WireTriggers(
    private val serviceClasses: List<Class<*>>
) : BeanPostProcessor {

    private val depth = ThreadLocal.withInitial { 0 }

    override fun postProcessAfterInitialization(bean: Any, beanName: String): Any {
        val serviceClass = serviceClasses.firstOrNull { it.isAssignableFrom(AopUtils.getTargetClass(bean)) } ?: return bean
        val interceptor = MethodInterceptor { invocation ->
            val method = invocation.method
            if (depth.get() == 0 && isTrigger(serviceClass, method)) WireSession.current?.onTrigger(triggerName(serviceClass, method))
            depth.set(depth.get() + 1)
            try {
                invocation.proceed()
            } finally {
                depth.set(depth.get() - 1)
            }
        }
        return if (bean is Advised) bean.apply { addAdvice(0, interceptor) }
        else ProxyFactory(bean).apply { isProxyTargetClass = true; addAdvice(interceptor) }.proxy
    }

    /**
     * Runs the recorded process step [name] on its service bean, looked up through [beanLookup].
     */
    fun trigger(name: String, beanLookup: (Class<*>) -> Any) {
        val (className, methodName) = name.split(NAME_SEPARATOR, limit = 2)
        val serviceClass = serviceClasses.firstOrNull { it.simpleName == className }
            ?: throw IllegalStateException("Recorded process step '$name' names no trigger service")
        val method = serviceClass.methods.firstOrNull { it.name == methodName && isTrigger(serviceClass, it) }
            ?: throw IllegalStateException("Recorded process step '$name' names no trigger method")
        method.invoke(beanLookup(serviceClass))
    }

    private fun isTrigger(serviceClass: Class<*>, method: Method) =
        method.parameterCount == 0 && Modifier.isPublic(method.modifiers) && method.declaringClass == serviceClass

    private fun triggerName(serviceClass: Class<*>, method: Method) = "${serviceClass.simpleName}$NAME_SEPARATOR${method.name}"

    companion object {
        private const val NAME_SEPARATOR = "."
    }
}

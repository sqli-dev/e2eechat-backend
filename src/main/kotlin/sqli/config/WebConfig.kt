package sqli.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.config.WebFluxConfigurer
import org.springframework.web.reactive.result.method.annotation.ArgumentResolverConfigurer
import sqli.adapters.api.resolvers.LoggedUserResolver

@Configuration
open class WebConfig(
    private val loggedUserResolver: LoggedUserResolver
) : WebFluxConfigurer {

    override fun configureArgumentResolvers(configurer: ArgumentResolverConfigurer) {
        configurer.addCustomResolver(loggedUserResolver)
    }

}
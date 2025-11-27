package sqli

import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.data.jpa.repository.config.EnableJpaRepositories


@EnableJpaRepositories("sqli.adapters.db")
@EntityScan("sqli.adapters.db.entity")
@SpringBootApplication
open class App {
    @Bean
    open fun runner(ctx: ApplicationContext) = CommandLineRunner {
        println("Database bean: " + ctx.containsBean("database"))
    }

}


fun main(args: Array<String>) {
    runApplication<App>(*args)
}
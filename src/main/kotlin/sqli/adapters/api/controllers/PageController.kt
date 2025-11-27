package sqli.adapters.api.controllers

import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class PageController {

    @GetMapping("/auth")
    fun authPage(): Resource {
        return ClassPathResource("static/login.html")
    }
}
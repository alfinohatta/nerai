package com.nera.nerai

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class NeraiApplication

fun main(args: Array<String>) {
	runApplication<NeraiApplication>(*args)
}

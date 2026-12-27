package com.training.student.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("optionB")
@ComponentScan(basePackages = "com.training.student")
public class AppConfigB {

}
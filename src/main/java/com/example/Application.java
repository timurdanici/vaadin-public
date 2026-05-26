package com.example;

import com.vaadin.flow.theme.aura.Aura;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;


/*
    TODO-1 сделать чтобы были команды, у каждой из которых были свои таски и юзеры. у каждого будет тим лид, и общий менеджер который следит за всеми командами

    TODO-2 добавить Audit logging. таблица bug_history и просмотр логов

    TODO-3 File attachments. скрины, логи, pdf к багам и комментам.
    */

@SpringBootApplication
@StyleSheet(Aura.STYLESHEET)
@StyleSheet("styles.css") // Your custom styles
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}

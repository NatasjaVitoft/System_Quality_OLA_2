package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.controllers.NoteController;

import io.javalin.Javalin;

public class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.plugins.enableCors(cors -> cors.add(it -> it.anyHost())); 
        }).start(8080);

        // Register controllers
        new NoteController().registerRoutes(app);

        LOGGER.info("✅ Javalin running at http://localhost:8080/api/notes"); 
    }
}

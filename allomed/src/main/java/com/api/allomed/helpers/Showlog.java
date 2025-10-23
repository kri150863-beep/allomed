package com.api.allomed.helpers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Showlog {

    public static void show(Class<?> clazz, String message, Object... args) {
        Logger logger = LoggerFactory.getLogger(clazz);
        logger.info(message, args);
    }

    public static void error(Class<?> clazz, String message, Object... args) {
        Logger logger = LoggerFactory.getLogger(clazz);
        logger.error(message, args);
    }

    public static void warning(Class<?> clazz, String message, Object... args) {
        Logger logger = LoggerFactory.getLogger(clazz);
        logger.warn(message, args);
    }
}

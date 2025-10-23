package com.api.allomed.utils;

import java.util.Random;

public class MyRandom {

    public static String randomCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);

        return Integer.toString(code);
    }

    public static String codeUHID() {

        String prefix = "UHID";
        String datePart = java.time.LocalDate.now().toString().replace("-", "");
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder randomPart = new StringBuilder();
        Random rand = new Random();
        for (int i = 0; i < 6; i++) {
            randomPart.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return prefix + "-" + datePart + "-" + randomPart;

    }
}

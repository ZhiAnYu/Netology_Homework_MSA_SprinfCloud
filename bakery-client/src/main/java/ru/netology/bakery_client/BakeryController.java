package ru.netology.bakery_client;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BakeryController {
    @Value("${bakery.name}")
    private String bakeryName;

    @Value("${bakery.specialty}")
    private String specialty;

    @Value("${bakery.oven.temperature}")
    private int ovenTemperature;

    @Value("${bakery.oven.timer-minutes}")
    private int ovenTimer;

    @Value("${bakery.greeting}")
    private String greeting;

    @Value("${bakery.version}")
    private String bakeryVersion;

    @GetMapping("/info")
    public String getInfo(){
        return String.format("%s %s\n Версия приложения:%s\n Наш фирменный торт: %s\n Печем при %dС в течении %d минут",
        greeting,
        bakeryName,
        bakeryVersion,
        specialty,
        ovenTemperature,
        ovenTimer
        );
    }

    @GetMapping("/name")
    public String getName(){
        return String.format("Добро пожаловать в %s", bakeryName);
    }

    @GetMapping("/specialty")
    public String getSpecialty(){
        return String.format("Блюдо дня: %s", specialty);
    }

    @GetMapping("/version")
    public String getVersion(){
        return bakeryVersion;
    }
}

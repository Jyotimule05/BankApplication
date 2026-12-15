package com.bank.bankapplication.Kafka;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kafka")
public class KafkaTestController {

    private final KafkaProducerService producerService;

    public KafkaTestController(KafkaProducerService producerService){
        this.producerService = producerService;
    }
    @PostMapping("/send")
    public String sendMessage(@RequestParam String message){

        producerService.sendMessage(message);

        return "Message sent successfully: " + message;
    }
}

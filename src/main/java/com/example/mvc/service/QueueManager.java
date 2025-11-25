package com.example.mvc.service;

import com.example.mvc.model.ConversionRequest;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class QueueManager {
    private static QueueManager instance;
    private BlockingQueue<ConversionRequest> queue;
    private ConversionWorker worker;

    private QueueManager() {
        queue = new LinkedBlockingQueue<>();
        worker = new ConversionWorker(queue);
        new Thread(worker).start();
    }

    public static synchronized QueueManager getInstance() {
        if (instance == null) {
            instance = new QueueManager();
        }
        return instance;
    }

    public void addRequest(ConversionRequest request) {
        queue.offer(request);
    }
}

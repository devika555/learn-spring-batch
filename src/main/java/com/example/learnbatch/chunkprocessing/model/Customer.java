package com.example.learnbatch.chunkprocessing.model;

import java.time.LocalDate;

public record Customer(
        long id,
        String name,
        LocalDate birthday,
        int transactions) { }
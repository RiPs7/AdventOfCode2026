package com.rips7;

import com.rips7.day.Day;
import com.rips7.day.Day1;
import com.rips7.day.Day2;
import com.rips7.day.Day3;

import java.util.List;

public class Main {
    private static final boolean RUN_ALL_DAYS = true;

    private static final List<Day<?, ?>> DAYS = List.of(new Day1(), new Day2(), new Day3());

    public static void main(String[] args) {
        if (RUN_ALL_DAYS) DAYS.forEach(Day::run);
        else DAYS.getLast().run();
    }
}

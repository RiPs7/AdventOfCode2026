package com.rips7;

import com.rips7.day.Day;
import com.rips7.day.Day1;
import com.rips7.day.Day2;
import com.rips7.day.Day3;
import com.rips7.day.Day4;
import com.rips7.day.Day5;
import com.rips7.day.Day6;
import com.rips7.day.Day7;
import com.rips7.day.Day8;

import java.util.List;

public class Main {
    private static final boolean RUN_ALL_DAYS = false;

    private static final List<Day<?, ?>> DAYS = List.of(new Day1(), new Day2(), new Day3(), new Day4(), new Day5(), new Day6(), new Day7(), new Day8());

    public static void main(String[] args) {
        if (RUN_ALL_DAYS) DAYS.forEach(Day::run);
        else DAYS.getLast().run();
    }
}

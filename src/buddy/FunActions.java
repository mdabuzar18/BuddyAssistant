package buddy;

import java.util.Random;

public class FunActions {

    private static final String[] JOKES = {
            "Why do programmers prefer dark mode? Because light attracts bugs!",
            "There are only 10 types of people: those who understand binary and those who don't.",
            "I told my computer I needed a break, and it said: 'No problem, I’ll go to sleep.'",
            "Debugging: Being the detective in a crime movie where you are also the murderer.",
            "I would love to change the world, but they won’t give me the source code."
    };

    private static final String[] QUOTES = {
            "Success is the sum of small efforts, repeated day in and day out.",
            "Don’t stop when you’re tired. Stop when you’re done.",
            "The future depends on what you do today.",
            "Dream big, work hard, stay focused, and surround yourself with good people.",
            "Every expert was once a beginner. Keep going.",
            "Push yourself, because no one else is going to do it for you.",
            "Your only limit is you. Believe in yourself and keep moving."
    };

    private static final Random RANDOM = new Random();

    public static String randomJoke() {
        return JOKES[RANDOM.nextInt(JOKES.length)];
    }

    public static String randomQuote() {
        return QUOTES[RANDOM.nextInt(QUOTES.length)];
    }

    public static String greeting() {
        return "Hello, I am Buddy! How can I help you today?";
    }
}

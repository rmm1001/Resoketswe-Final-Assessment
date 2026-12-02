
package utils;

public class TestPause {

    public static void pause(int seconds) {

        try {
            Thread.sleep(seconds * 1000L);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Test pause was interrupted.",
                    e
            );
        }
    }
}

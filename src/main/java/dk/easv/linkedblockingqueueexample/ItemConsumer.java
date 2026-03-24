package dk.easv.linkedblockingqueueexample;

import javafx.application.Platform;

import java.util.concurrent.BlockingQueue;
import java.util.function.Consumer;

/**
 * A Consumer thread that continuously takes items from a shared BlockingQueue.
 *
 * Key concept: queue.take() BLOCKS when the queue is empty.
 * The consumer thread pauses automatically until a producer adds something —
 * again, no explicit synchronization needed.
 *
 */
public class ItemConsumer implements Runnable {

    private final BlockingQueue<String> queue;
    private final String name;
    private final Consumer<String> onConsumed;   // UI callback: log what was consumed
    private final Runnable onQueueChanged;        // UI callback: refresh queue size display
    private volatile boolean running = true;

    public ItemConsumer(BlockingQueue<String> queue,
                        String name,
                        Consumer<String> onConsumed,
                        Runnable onQueueChanged) {
        this.queue = queue;
        this.name = name;
        this.onConsumed = onConsumed;
        this.onQueueChanged = onQueueChanged;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                // take() BLOCKS here if the queue is empty.
                // The thread waits until a producer adds an item —
                // without polling or wasting CPU cycles.
                String item = queue.take();

                // Update UI on the JavaFX Application Thread
                final String message = item + " ← " + name;
                Platform.runLater(() -> {
                    onConsumed.accept(message);
                    onQueueChanged.run();
                });

                // Simulate work time for processing the item
                Thread.sleep(800 + (long) (Math.random() * 1200));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /** Signal this consumer to stop after its current operation. */
    public void stop() {
        running = false;
    }
}
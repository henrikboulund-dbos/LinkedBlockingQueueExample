package dk.easv.linkedblockingqueueexample;

import javafx.application.Platform;

import java.util.concurrent.BlockingQueue;
import java.util.function.Consumer;

/**
 * A Producer thread that continuously adds items to a shared BlockingQueue.
 *
 * Key concept: queue.put() BLOCKS when the queue is full.
 * This means the producer thread pauses automatically — no busy-waiting,
 * no explicit synchronization needed. LinkedBlockingQueue handles it.
 */
public class ItemProducer implements Runnable {

    private final BlockingQueue<String> queue;
    private final String name;
    private final Consumer<String> onProduced;   // UI callback: log what was produced
    private final Runnable onQueueChanged;        // UI callback: refresh queue size display
    private volatile boolean running = true;      // volatile: visible across threads

    public ItemProducer(BlockingQueue<String> queue,
                        String name,
                        Consumer<String> onProduced,
                        Runnable onQueueChanged) {
        this.queue = queue;
        this.name = name;
        this.onProduced = onProduced;
        this.onQueueChanged = onQueueChanged;
    }

    @Override
    public void run() {
        int itemNumber = 0;
        while (running && !Thread.currentThread().isInterrupted()) {
            String item = name + "-item-" + (++itemNumber);
            try {
                // put() BLOCKS here if the queue is at capacity.
                // The thread will wait until a consumer takes an item,
                // making room in the queue — no manual locking required.
                queue.put(item);

                // Update UI on the JavaFX Application Thread
                final String produced = item;
                Platform.runLater(() -> {
                    onProduced.accept(produced);
                    onQueueChanged.run();
                });

                // Simulate work time between producing items
                Thread.sleep(600 + (long) (Math.random() * 900));

            } catch (InterruptedException e) {
                // Thread was interrupted (e.g. user clicked "- Producer").
                // Restore the interrupted status and exit cleanly.
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /** Signal this producer to stop after its current operation. */
    public void stop() {
        running = false;
    }
}
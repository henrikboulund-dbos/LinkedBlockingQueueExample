package dk.easv.linkedblockingqueueexample;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Controller for the LinkedBlockingQueue producer/consumer demo.
 *
 * Demonstrates thread-safety: multiple producer and consumer threads
 * share a single LinkedBlockingQueue<String> without any manual
 * synchronization. The queue handles all locking internally.
 *
 * - Producers call queue.put()  → blocks automatically when queue is FULL
 * - Consumers call queue.take() → blocks automatically when queue is EMPTY
 */
public class HelloController {

    // Queue capacity is intentionally small (5) so blocking is easy to observe.
    private static final int QUEUE_CAPACITY = 5;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // The shared queue — this single instance is used by ALL producer/consumer threads.
    private final LinkedBlockingQueue<String> queue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);

    // Track running threads so we can interrupt them on removal or stop-all.
    private final List<Thread> producerThreads = new ArrayList<>();
    private final List<Thread> consumerThreads = new ArrayList<>();

    // Counters for unique names (never reset, so names remain unique across add/remove cycles).
    private int producerCounter = 0;
    private int consumerCounter = 0;

    @FXML private Label queueSizeLabel;
    @FXML private ProgressBar queueProgressBar;
    @FXML private Label producerCountLabel;
    @FXML private Label consumerCountLabel;
    @FXML private TextArea producedLog;
    @FXML private TextArea consumedLog;

    @FXML
    public void onAddProducer() {
        String name = "P" + (++producerCounter);
        ItemProducer producer = new ItemProducer(
                queue,
                name,
                item -> appendLog(producedLog, item),
                this::updateQueueStatus
        );
        Thread thread = new Thread(producer, "thread-" + name);
        thread.setDaemon(true); // daemon threads don't prevent JVM shutdown
        producerThreads.add(thread);
        thread.start();

        appendLog(producedLog, "--- Producer " + name + " started (put, blocks when full) ---");
        updateThreadCounts();
    }

    @FXML
    public void onRemoveProducer() {
        if (producerThreads.isEmpty()) return;
        Thread thread = producerThreads.removeLast();
        thread.interrupt(); // unblocks any ongoing put() or sleep()
        appendLog(producedLog, "--- Producer stopped ---");
        updateThreadCounts();
    }

    @FXML
    public void onAddConsumer() {
        String name = "C" + (++consumerCounter);
        ItemConsumer consumer = new ItemConsumer(
                queue,
                name,
                item -> appendLog(consumedLog, item),
                this::updateQueueStatus
        );
        Thread thread = new Thread(consumer, "thread-" + name);
        thread.setDaemon(true);
        consumerThreads.add(thread);
        thread.start();

        appendLog(consumedLog, "--- Consumer " + name + " started (take, blocks when empty) ---");
        updateThreadCounts();
    }

    @FXML
    public void onRemoveConsumer() {
        if (consumerThreads.isEmpty()) return;
        Thread thread = consumerThreads.removeLast();
        thread.interrupt(); // unblocks any ongoing take() or sleep()
        appendLog(consumedLog, "--- Consumer stopped ---");
        updateThreadCounts();
    }

    @FXML
    public void onStopAll() {
        producerThreads.forEach(Thread::interrupt);
        producerThreads.clear();
        consumerThreads.forEach(Thread::interrupt);
        consumerThreads.clear();
        appendLog(producedLog, "=== All producers stopped ===");
        appendLog(consumedLog, "=== All consumers stopped ===");
        updateThreadCounts();
        updateQueueStatus();
    }

    @FXML
    public void onClearLogs() {
        producedLog.clear();
        consumedLog.clear();
    }

    private void appendLog(TextArea area, String message) {
        String timestamp = LocalTime.now().format(TIME_FMT);
        area.appendText("[" + timestamp + "] " + message + "\n");
    }

    private void updateQueueStatus() {
        int size = queue.size();
        queueSizeLabel.setText("Size: " + size + " / " + QUEUE_CAPACITY);
        queueProgressBar.setProgress((double) size / QUEUE_CAPACITY);
    }

    private void updateThreadCounts() {
        producerCountLabel.setText("Producers: " + producerThreads.size());
        consumerCountLabel.setText("Consumers: " + consumerThreads.size());
    }
}
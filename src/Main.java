import java.util.concurrent.ThreadLocalRandom;

/** Лабораторна робота 9: переказ коштів між рахунками та задача виробник-споживач. */
public class Main {
    private static final int ACCOUNTS = 100;
    private static final int MAX_START_BALANCE = 10_000;
    private static final int TRANSFER_THREADS = 3000;
    private static final int TRANSFERS_PER_THREAD = 100;

    private static final int PRODUCERS = 5;
    private static final int TRANSLATORS = 2;
    private static final int BUFFER_CAPACITY = 10;
    private static final int MESSAGES = 100;

    public static void main(String[] args) throws InterruptedException {
        System.out.println(" Task 1. Переказ коштів ");
        testTransfers();
        System.out.println();
        System.out.println(" Task 2. Producer-consumer ");
        runProducerConsumer();
    }

    private static void testTransfers() throws InterruptedException {
        Bank bank = new Bank();
        Account[] accounts = new Account[ACCOUNTS];
        for (int i = 0; i < accounts.length; i++) {
            accounts[i] = new Account(i, ThreadLocalRandom.current().nextInt(MAX_START_BALANCE + 1));
        }
        long before = totalBalance(accounts);

        Thread[] threads = new Thread[TRANSFER_THREADS];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int j = 0; j < TRANSFERS_PER_THREAD; j++) {
                    Account from = accounts[random.nextInt(accounts.length)];
                    Account to = accounts[random.nextInt(accounts.length)];
                    bank.transfer(from, to, random.nextInt(1, MAX_START_BALANCE + 1));
                }
            });
        }
        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        long after = totalBalance(accounts);
        long negative = 0;
        for (Account account : accounts) {
            if (account.getBalance() < 0) {
                negative++;
            }
        }

        System.out.println("Рахунків: " + ACCOUNTS);
        System.out.println("Потоків: " + TRANSFER_THREADS + ", переказів у кожному: " + TRANSFERS_PER_THREAD);
        System.out.println("Сума до переказів: " + before);
        System.out.println("Сума після переказів: " + after);
        System.out.println("Суми збігаються: " + (before == after ? "так" : "ні"));
        System.out.println("Рахунків з від'ємною сумою: " + negative);
    }

    private static long totalBalance(Account[] accounts) {
        long sum = 0;
        for (Account account : accounts) {
            sum += account.getBalance();
        }
        return sum;
    }

    private static void runProducerConsumer() throws InterruptedException {
        RingBuffer<String> generated = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> translated = new RingBuffer<>(BUFFER_CAPACITY);

        for (int i = 1; i <= PRODUCERS; i++) {
            int number = i;
            startDaemon(() -> {
                for (int message = 1; ; message++) {
                    generated.put("Потік № " + number + " згенерував повідомлення " + message);
                }
            });
        }
        for (int i = PRODUCERS + 1; i <= PRODUCERS + TRANSLATORS; i++) {
            int number = i;
            startDaemon(() -> {
                while (true) {
                    translated.put("Потік № " + number + " переклав повідомлення «" + generated.take() + "»");
                }
            });
        }

        for (int i = 1; i <= MESSAGES; i++) {
            System.out.println(i + ". " + translated.take());
        }
    }

    /** Дія потоку, яку може перервати InterruptedException. */
    private interface Work {
        void run() throws InterruptedException;
    }

    /** Запускає потік-демон: він не заважає програмі завершитися після виходу з main. */
    private static void startDaemon(Work work) {
        Thread thread = new Thread(() -> {
            try {
                work.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}

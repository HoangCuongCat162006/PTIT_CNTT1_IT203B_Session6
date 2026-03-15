package Session6;

import java.util.*;
import java.util.concurrent.*;
import java.lang.management.*;

public class Bai6 {

    // Vé
    static class Ticket {
        String id;
        boolean sold = false;

        public Ticket(String id) {
            this.id = id;
        }
    }

    // Kho vé
    static class TicketPool {

        String roomName;
        List<Ticket> tickets = new ArrayList<>();

        public TicketPool(String roomName, int total) {
            this.roomName = roomName;

            for (int i = 1; i <= total; i++) {
                tickets.add(new Ticket(roomName + "-" + String.format("%03d", i)));
            }
        }

        public synchronized Ticket sellTicket() {
            for (Ticket t : tickets) {
                if (!t.sold) {
                    t.sold = true;
                    return t;
                }
            }
            return null;
        }

        public synchronized void addTickets(int count) {

            int start = tickets.size() + 1;

            for (int i = 0; i < count; i++) {
                tickets.add(new Ticket(roomName + "-" + String.format("%03d", start + i)));
            }

            System.out.println("Da them " + count + " ve vao phong " + roomName);
        }

        public int soldCount() {
            int c = 0;
            for (Ticket t : tickets)
                if (t.sold) c++;
            return c;
        }

        public int total() {
            return tickets.size();
        }
    }

    //Quầy bán vé
    static class BookingCounter implements Runnable {

        String name;
        List<TicketPool> pools;
        boolean running = true;
        boolean paused = false;

        Random rand = new Random();

        public BookingCounter(String name, List<TicketPool> pools) {
            this.name = name;
            this.pools = pools;
        }

        public void pause() { paused = true; }

        public void resume() { paused = false; }

        public void stop() { running = false; }

        public void run() {

            while (running) {

                if (paused) {
                    try { Thread.sleep(500); } catch(Exception e){}
                    continue;
                }

                TicketPool pool = pools.get(rand.nextInt(pools.size()));

                Ticket t = pool.sellTicket();

                if (t != null) {
                    System.out.println(name + " da ban ve " + t.id);
                }

                try {
                    Thread.sleep(500);
                } catch (Exception e) {}
            }
        }
    }

    //Deadlock Detector
    static class DeadlockDetector {

        public static void detect() {

            ThreadMXBean bean = ManagementFactory.getThreadMXBean();

            long[] ids = bean.findDeadlockedThreads();

            if (ids == null) {
                System.out.println("Khong phat hien deadlock.");
            } else {
                System.out.println("Deadlock phat hien giua cac thread:");
                for (long id : ids) {
                    System.out.println("Thread ID: " + id);
                }
            }
        }
    }

    //Biến hệ thống
    static ExecutorService executor;
    static List<TicketPool> pools = new ArrayList<>();
    static List<BookingCounter> counters = new ArrayList<>();

    static boolean started = false;

    //Menu
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\nMENU");
            System.out.println("1. Bat dau mo phong");
            System.out.println("2. Tam dung");
            System.out.println("3. Tiep tuc");
            System.out.println("4. Them ve");
            System.out.println("5. Xem thong ke");
            System.out.println("6. Phat hien deadlock");
            System.out.println("7. Thoat");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:

                    if (started) break;

                    System.out.print("So phong: ");
                    int rooms = sc.nextInt();

                    System.out.print("So ve/phong: ");
                    int tickets = sc.nextInt();

                    System.out.print("So quay: ");
                    int countersNum = sc.nextInt();

                    for (int i = 0; i < rooms; i++) {

                        char name = (char) ('A' + i);
                        pools.add(new TicketPool("" + name, tickets));
                    }

                    executor = Executors.newFixedThreadPool(countersNum);

                    for (int i = 1; i <= countersNum; i++) {

                        BookingCounter c =
                                new BookingCounter("Quay " + i, pools);

                        counters.add(c);
                        executor.submit(c);
                    }

                    started = true;

                    System.out.println("Da khoi tao he thong.");

                    break;

                case 2:

                    for (BookingCounter c : counters)
                        c.pause();

                    System.out.println("Da tam dung.");

                    break;

                case 3:

                    for (BookingCounter c : counters)
                        c.resume();

                    System.out.println("Da tiep tuc.");

                    break;

                case 4:

                    System.out.print("Chon phong (A,B,C..): ");
                    String r = sc.next();

                    System.out.print("So ve them: ");
                    int add = sc.nextInt();

                    for (TicketPool p : pools)
                        if (p.roomName.equals(r))
                            p.addTickets(add);

                    break;

                case 5:

                    System.out.println("\n THONG KE");

                    int totalSold = 0;

                    for (TicketPool p : pools) {

                        int sold = p.soldCount();
                        totalSold += sold;

                        System.out.println(
                                "Phong " + p.roomName +
                                        ": Da ban " + sold +
                                        "/" + p.total()
                        );
                    }

                    System.out.println(
                            "Tong doanh thu: " +
                                    (totalSold * 75000) + " VND"
                    );

                    break;

                case 6:

                    System.out.println("Dang quet deadlock...");
                    DeadlockDetector.detect();
                    break;

                case 7:

                    System.out.println("Dang dung he thong...");

                    for (BookingCounter c : counters)
                        c.stop();

                    if (executor != null)
                        executor.shutdownNow();

                    System.out.println("Ket thuc chuong trinh.");
                    return;
            }
        }
    }
}

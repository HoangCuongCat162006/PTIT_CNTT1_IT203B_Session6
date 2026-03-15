package Session6;

import java.util.LinkedList;
import java.util.Queue;

public class Bai3 {

    // ===== Kho vé =====
    static class TicketPool {

        private String roomName;
        private Queue<String> tickets = new LinkedList<>();
        private int ticketIndex = 1;

        public TicketPool(String roomName, int total) {
            this.roomName = roomName;

            // tạo vé ban đầu
            for (int i = 0; i < total; i++) {
                tickets.add(roomName + "-" + String.format("%03d", ticketIndex++));
            }
        }

        // bán 1 vé
        public synchronized String sellTicket() {
            if (tickets.isEmpty()) {
                return null;
            }
            return tickets.poll();
        }

        // thêm vé mới
        public synchronized void addTickets(int count) {
            for (int i = 0; i < count; i++) {
                tickets.add(roomName + "-" + String.format("%03d", ticketIndex++));
            }

            System.out.println("Nha cung cap: Da them " + count + " ve vao phong " + roomName);
        }

        public synchronized int remainingTickets() {
            return tickets.size();
        }
    }

    // ===== Quầy bán vé =====
    static class BookingCounter implements Runnable {

        private TicketPool pool;
        private int sold = 0;

        public BookingCounter(TicketPool pool) {
            this.pool = pool;
        }

        public void run() {

            while (true) {

                String ticket = pool.sellTicket();

                if (ticket != null) {
                    sold++;
                    System.out.println(Thread.currentThread().getName() + " da ban ve " + ticket);
                }

                try {
                    Thread.sleep(1000); // bán mỗi giây
                } catch (Exception e) {}
            }
        }

        public int getSold() {
            return sold;
        }
    }

    // ===== Nhà cung cấp vé =====
    static class TicketSupplier implements Runnable {

        private TicketPool roomA;
        private TicketPool roomB;
        private int supplyCount;
        private int interval;
        private int rounds;

        public TicketSupplier(TicketPool roomA, TicketPool roomB,
                              int supplyCount, int interval, int rounds) {

            this.roomA = roomA;
            this.roomB = roomB;
            this.supplyCount = supplyCount;
            this.interval = interval;
            this.rounds = rounds;
        }

        public void run() {

            for (int i = 0; i < rounds; i++) {

                try {
                    Thread.sleep(interval);
                } catch (Exception e) {}

                roomA.addTickets(supplyCount);
                roomB.addTickets(supplyCount);
            }
        }
    }

    // ===== Main =====
    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 5);

        BookingCounter counterA = new BookingCounter(roomA);
        BookingCounter counterB = new BookingCounter(roomB);

        Thread t1 = new Thread(counterA, "Quay 1");
        Thread t2 = new Thread(counterB, "Quay 2");

        // nhà cung cấp: mỗi 3s thêm 3 vé, lặp 3 lần
        Thread supplier = new Thread(
                new TicketSupplier(roomA, roomB, 3, 3000, 3)
        );

        t1.start();
        t2.start();
        supplier.start();
    }
}

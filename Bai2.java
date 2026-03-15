package Session6;

import java.util.LinkedList;
import java.util.Queue;

public class Bai2 {

    // Lớp quản lý vé 
    static class TicketPool {

        private String roomName;
        private Queue<String> tickets = new LinkedList<>();

        public TicketPool(String roomName, int total) {
            this.roomName = roomName;

            // tạo vé ban đầu
            for (int i = 1; i <= total; i++) {
                tickets.add(roomName + "-" + i);
            }
        }

        // bán vé
        public synchronized String sellTicket() {
            
            while (tickets.isEmpty()) {
                System.out.println(Thread.currentThread().getName()
                        + ": Het ve phong " + roomName + ", dang cho...");

                try {
                    wait(); // thread ngủ chờ vé mới
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return tickets.poll();
        }

        // thêm vé mới
        public synchronized void addTickets(int count) {

            int start = tickets.size() + 1;

            for (int i = 0; i < count; i++) {
                tickets.add(roomName + "-" + (start + i));
            }

            System.out.println("Nha cung cap: Da them " + count + " ve vao phong " + roomName);

            notifyAll(); 
        }
    }

    // Quầy bán vé 
    static class BookingCounter implements Runnable {

        private TicketPool pool;

        public BookingCounter(TicketPool pool) {
            this.pool = pool;
        }

        public void run() {
            while (true) {

                String ticket = pool.sellTicket();

                System.out.println(Thread.currentThread().getName()
                        + " ban ve " + ticket);

                try {
                    Thread.sleep(1000);
                } catch (Exception e) {
                }
            }
        }
    }

    // Nhà cung cấp vé 
    static class Supplier implements Runnable {

        private TicketPool pool;

        public Supplier(TicketPool pool) {
            this.pool = pool;
        }

        public void run() {

            try {
                Thread.sleep(5000); // chờ 5s rồi thêm vé
            } catch (Exception e) {}

            pool.addTickets(3);
        }
    }

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 3);

        Thread counter1 = new Thread(new BookingCounter(roomA), "Quay 1");
        Thread counter2 = new Thread(new BookingCounter(roomA), "Quay 2");

        Thread supplier = new Thread(new Supplier(roomA));

        counter1.start();
        counter2.start();
        supplier.start();
    }
}

package Session6;

import java.util.*;

public class Bai4 {

    // ===== Lớp vé =====
    static class Ticket {
        String ticketId;
        String roomName;
        boolean isSold = false;

        public Ticket(String ticketId, String roomName) {
            this.ticketId = ticketId;
            this.roomName = roomName;
        }
    }

    // ===== Kho vé của 1 phòng =====
    static class TicketPool {

        String roomName;
        List<Ticket> tickets = new ArrayList<>();

        public TicketPool(String roomName, int total) {
            this.roomName = roomName;

            // tạo vé ban đầu
            for (int i = 1; i <= total; i++) {
                String id = roomName + "-" + String.format("%03d", i);
                tickets.add(new Ticket(id, roomName));
            }
        }

        // bán 1 vé (đồng bộ để tránh trùng vé)
        public synchronized Ticket sellTicket() {

            for (Ticket t : tickets) {
                if (!t.isSold) {
                    t.isSold = true;
                    return t;
                }
            }
            return null; // hết vé
        }

        // đếm vé còn lại
        public int remainingTickets() {
            int count = 0;
            for (Ticket t : tickets) {
                if (!t.isSold) count++;
            }
            return count;
        }
    }

    // ===== Quầy bán vé =====
    static class BookingCounter implements Runnable {

        String counterName;
        TicketPool roomA;
        TicketPool roomB;
        int soldCount = 0;
        Random random = new Random();

        public BookingCounter(String name, TicketPool roomA, TicketPool roomB) {
            this.counterName = name;
            this.roomA = roomA;
            this.roomB = roomB;
        }

        public void run() {

            while (true) {

                // nếu cả hai phòng hết vé thì dừng
                if (roomA.remainingTickets() == 0 && roomB.remainingTickets() == 0) {
                    break;
                }

                Ticket ticket = null;

                // chọn phòng ngẫu nhiên
                if (random.nextBoolean()) {
                    ticket = roomA.sellTicket();
                } else {
                    ticket = roomB.sellTicket();
                }

                if (ticket != null) {
                    soldCount++;
                    System.out.println(counterName + " da ban ve " + ticket.ticketId);
                }

                try {
                    Thread.sleep(200); // mô phỏng thời gian bán vé
                } catch (Exception e) {}
            }
        }
    }

    // ===== Main =====
    public static void main(String[] args) throws Exception {

        TicketPool roomA = new TicketPool("A", 10);
        TicketPool roomB = new TicketPool("B", 10);

        BookingCounter counter1 = new BookingCounter("Quay 1", roomA, roomB);
        BookingCounter counter2 = new BookingCounter("Quay 2", roomA, roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        // ===== Tổng kết =====
        System.out.println("\n=== Tong ket ===");
        System.out.println("Quay 1 ban duoc: " + counter1.soldCount);
        System.out.println("Quay 2 ban duoc: " + counter2.soldCount);

        System.out.println("Ve con lai phong A: " + roomA.remainingTickets());
        System.out.println("Ve con lai phong B: " + roomB.remainingTickets());
    }
}

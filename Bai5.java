package Session6;

import java.util.*;

public class Bai5 {

    // Lớp vé
    static class Ticket {
        String id;
        boolean isVIP;
        boolean isSold = false;

        boolean isHeld = false;
        long holdExpiryTime = 0;

        public Ticket(String id, boolean isVIP) {
            this.id = id;
            this.isVIP = isVIP;
        }
    }

    // Kho vé của phòng
    static class TicketPool {

        String roomName;
        List<Ticket> tickets = new ArrayList<>();

        public TicketPool(String roomName, int total) {

            this.roomName = roomName;

            for (int i = 1; i <= total; i++) {
                tickets.add(new Ticket(roomName + "-" + String.format("%03d", i), false));
            }
        }

        // giữ vé
        public synchronized Ticket holdTicket(boolean vip) {

            for (Ticket t : tickets) {

                if (!t.isSold && !t.isHeld) {

                    t.isHeld = true;
                    t.isVIP = vip;
                    t.holdExpiryTime = System.currentTimeMillis() + 5000;

                    return t;
                }
            }
            return null;
        }

        // thanh toán vé đã giữ
        public synchronized boolean sellHeldTicket(Ticket t) {

            if (t != null && t.isHeld && !t.isSold) {
                t.isSold = true;
                t.isHeld = false;
                return true;
            }
            return false;
        }

        // trả vé nếu hết thời gian giữ
        public synchronized void releaseExpiredTickets() {

            long now = System.currentTimeMillis();

            for (Ticket t : tickets) {

                if (t.isHeld && !t.isSold && now > t.holdExpiryTime) {

                    t.isHeld = false;
                    System.out.println("TimeoutManager: Ve " + t.id + " het han giu, tra lai kho");
                }
            }
        }
    }

    //Quầy bán vé
    static class BookingCounter implements Runnable {

        String name;
        TicketPool[] pools;
        Random rand = new Random();

        public BookingCounter(String name, TicketPool[] pools) {
            this.name = name;
            this.pools = pools;
        }

        public void run() {

            while (true) {

                TicketPool pool = pools[rand.nextInt(pools.length)];
                boolean vip = rand.nextBoolean();

                Ticket t = pool.holdTicket(vip);

                if (t != null) {

                    System.out.println(name + ": Da giu ve " + t.id + (vip ? " (VIP)" : ""));

                    try {
                        Thread.sleep(3000); // khách suy nghĩ
                    } catch (Exception e) {}

                    if (pool.sellHeldTicket(t)) {
                        System.out.println(name + ": Thanh toan thanh cong " + t.id);
                    }

                } else {
                    try { Thread.sleep(1000); } catch (Exception e) {}
                }
            }
        }
    }

    //Thread kiểm tra vé hết hạn
    static class TimeoutManager implements Runnable {

        TicketPool[] pools;

        public TimeoutManager(TicketPool[] pools) {
            this.pools = pools;
        }

        public void run() {

            while (true) {

                for (TicketPool p : pools) {
                    p.releaseExpiredTickets();
                }

                try {
                    Thread.sleep(1000);
                } catch (Exception e) {}
            }
        }
    }

    //Main
    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 5);
        TicketPool roomC = new TicketPool("C", 5);

        TicketPool[] pools = {roomA, roomB, roomC};

        // 5 quầy bán vé
        for (int i = 1; i <= 5; i++) {
            new Thread(new BookingCounter("Quay " + i, pools)).start();
        }

        // thread quản lý timeout
        new Thread(new TimeoutManager(pools)).start();
    }
}
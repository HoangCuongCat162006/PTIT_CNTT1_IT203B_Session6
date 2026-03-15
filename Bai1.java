
package Session6;

public class Bai1 {

    // Lớp quầy bán vé
    static class BookingCounter implements Runnable {

        private String name;
        private Object roomA;
        private Object roomB;
        private boolean lockAFirst;

        public BookingCounter(String name, Object roomA, Object roomB, boolean lockAFirst) {
            this.name = name;
            this.roomA = roomA;
            this.roomB = roomB;
            this.lockAFirst = lockAFirst;
        }

        @Override
        public void run() {

            if (lockAFirst) {

                // khóa phòng A trước
                synchronized (roomA) {
                    System.out.println(name + " da lay khoa phong A");

                    try { Thread.sleep(500); } catch (Exception e) {}

                    synchronized (roomB) {
                        System.out.println(name + " da lay khoa phong B");
                        System.out.println(name + " ban combo thanh cong");
                    }
                }

            } else {

                // khóa phòng B trước
                synchronized (roomB) {
                    System.out.println(name + " da lay khoa phong B");

                    try { Thread.sleep(500); } catch (Exception e) {}

                    synchronized (roomA) {
                        System.out.println(name + " da lay khoa phong A");
                        System.out.println(name + " ban combo thanh cong");
                    }
                }
            }
        }
    }

    public static void main(String[] args) {

        Object roomA = new Object();
        Object roomB = new Object();

        // Quầy 1: khóa A -> B
        Thread t1 = new Thread(
                new BookingCounter("Quay 1", roomA, roomB, true)
        );

        // Quầy 2: khóa B -> A (gây deadlock)
        Thread t2 = new Thread(
                new BookingCounter("Quay 2", roomA, roomB, false)
        );

        t1.start();
        t2.start();
    }
}
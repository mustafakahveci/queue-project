import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final Queue<Caller> kuyruk = new ConcurrentLinkedDeque<>();
    // aynı anda hem ekleme hem de çıkarma işlemleri olduğu için;
    // ConCurrentLinkedQueue kullandık.
    // Çünkü thread safe (eş zamanlı erişime güvenli) çalışır.

    // Aynı anda zamanlanmış görevleri çalıştırmak için
    private static final ScheduledExecutorService zamanlayici = Executors.newScheduledThreadPool(2);

    private static final Random random = new Random();

    private static final String[] isimler = {
            "Ayşe","Mehmet","Ali","Merve","Can","Ece","Berk","Zeynep","Deniz","Okan",
            "Selin","Kerem","Naz","Arda","İrem","Umut","Aslı","Burak","Melis","Onur"
    };

    public static void main(String[] args) {
        /*
        kuyruk kullanarak çağrı merkezi sırası yapacağız.
        bir kuyruk olacak.
        0-10 saniye aralıklarla rastgele kullanıcı üretelim. ismi olsun yeter farklı class ile.
        görüşme süresi sabit olarak 7 saniye sürsün.
         */
        // 0 -10 sn aralıklarla caller üretelim ve kuyruğa ekleyelim.
        createCall();
        endCall();

    }

    private static void createCall(){
        int delay = 1000 + random.nextInt(9000);

        zamanlayici.schedule(() -> {
            Caller caller = new Caller(randomName());
            kuyruk.offer(caller);
            System.out.println(caller.getName() + " kuyruğa eklendi. Bekleyen kişi sayısı : " + kuyruk.size());
            createCall();
        },delay, TimeUnit.MILLISECONDS);
    }

    private static void endCall(){
        int delay = 3000 + random.nextInt(4000);

        zamanlayici.schedule(() -> {
            Caller callingPerson = kuyruk.poll();

            if(callingPerson != null){
                System.out.println(callingPerson.getName() + " adlı kişinin çağrısı sonlandı." +
                        "Bekleyen kişi sayısı : " + kuyruk.size());
            }
            endCall();

        },delay,TimeUnit.MILLISECONDS);
    }

    private static String randomName(){
        return isimler[random.nextInt(isimler.length)];
    }
}
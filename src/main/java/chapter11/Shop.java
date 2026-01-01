package chapter11;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

public class Shop {

    private String name;

    public Shop(String name) {
        this.name = name;
    }

    public double getPrice(String product) {
        return calculatePrice(product);
    }

    public Future<Double> getPriceAsync(String product) {
        CompletableFuture<Double> futurePrice = new CompletableFuture<>(); // 계산 결과를 포함할 CompletableFuture를 생성.
        new Thread(() -> {
            try {
                double price = calculatePrice(product); // 다른 스레드에서 비동기적으로 계산을 수행.
//                double price = calculatePriceException(product); // 계산 도중 에러 발생
                futurePrice.complete(price); // 오랜 시간이 걸리는 계산이 완료되면 Future에 값을 설정.
            } catch (Exception e) {
                futurePrice.completeExceptionally(e); // 도중에 문제가 발생하면 발생한 에러를 포함시켜 Future를 종료한다.
            }
        }).start();
        return futurePrice; // 계산 결과가 완료되길 기다리지않고 Future를 반환.
    }

    public static void delay() {
        try {
            Thread.sleep(1000L);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public double calculatePrice(String product) {
        delay();
        Random random = new Random();
        return random.nextDouble() * product.charAt(0) + product.charAt(1);
    }

    public double calculatePriceException(String product) {
        delay();
        throw new RuntimeException("Error calculating price");
    }
}

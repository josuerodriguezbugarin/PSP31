import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Scanner;

public class InspectorHTTP {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce una URL (ej. https://www.google.es): ");
        String url = sc.nextLine().trim();

        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }
}
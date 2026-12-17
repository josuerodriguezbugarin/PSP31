import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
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

        try {
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());

            int codigo = respuesta.statusCode();
            String cuerpo = respuesta.body();
            int caracteres = cuerpo.length();

            System.out.println("Código de estado: " + codigo);
            System.out.println("Significado: " + obtenerSignificado(codigo));
            System.out.println("Número de caracteres del cuerpo: " + caracteres);

            if (codigo == 200) {
                Files.writeString(Path.of("pagina.html"), cuerpo);
                System.out.println("HTML guardado en pagina.html");
            }
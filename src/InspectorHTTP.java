import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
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

        } catch (IllegalArgumentException e) {
            System.out.println("La URL no es válida. ¿Falta https:// o hay espacios?");
        } catch (HttpConnectTimeoutException e) {
            System.out.println("Se agotó el tiempo para conectar con el servidor.");
        } catch (HttpTimeoutException e) {
            System.out.println("El servidor tardó demasiado en responder (más de 4 segundos).");
        } catch (ConnectException e) {
            System.out.println("No se pudo conectar con el servidor. Revisa el nombre o tu conexión.");
        } catch (IOException e) {
            System.out.println("Error de red o al guardar el fichero: " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Petición interrumpida.");
        } finally {
            sc.close();
        }
    }

    private static String obtenerSignificado(int codigo) {
        if (codigo >= 200 && codigo < 300) {
            return "Éxito";
        } else if (codigo >= 300 && codigo < 400) {
            return "Redirección";
        } else if (codigo >= 400 && codigo < 500) {
            return "Error del cliente";
        } else if (codigo >= 500 && codigo < 600) {
            return "Error del servidor";
        } else {
            return "Otro código";
        }
    }
}
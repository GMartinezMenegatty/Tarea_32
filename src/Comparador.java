import java.util.Scanner;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;


public class Comparador {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Introduce una URL: ");
        String url1 = sc.nextLine();

        System.out.print("Introduce otra URL: ");
        String url2 = sc.nextLine();

        HttpClient cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();

        double tiempoTotal1 = 0;
        double tiempoTotal2 = 0;

        int caracteres1 = 0;
        int caracteres2 = 0;

        boolean url1_bien = false;
        boolean url2_bien = false;

        try {
            for (int i = 1; i <= 3; i++) {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url1))
                        .timeout(Duration.ofSeconds(4))
                        .GET()
                        .build();

                long inicio = System.nanoTime();

                HttpResponse<String> respuesta = cliente.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

                long fin = System.nanoTime();

                double tiempo = (fin - inicio) / 1_000_000.0;

                tiempoTotal1 = tiempoTotal1 + tiempo;
                caracteres1 = respuesta.body().length();

                System.out.println("URL 1 - Petición " + i);
                System.out.println("Código HTTP: " + respuesta.statusCode());
                System.out.println("Tiempo: " + tiempo + " ms");
                System.out.println("Caracteres: " + respuesta.body().length());
                System.out.println("--------------------------------");
            }
            url1_bien = true;

        } catch (HttpTimeoutException e) {
            System.out.println("Error en URL 1 (" + url1 + "): se ha superado el tiempo máximo de espera.");
        } catch (IOException e) {
            System.out.println("Error de conexión en URL 1 (" + url1 + ").");
        } catch (InterruptedException e) {
            System.out.println("La petición a URL 1 fue interrumpida.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: URL 1 no válida.");
        }

        try {
            for (int i = 1; i <= 3; i++) {

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url2))
                        .timeout(Duration.ofSeconds(4))
                        .GET()
                        .build();

                long inicio = System.nanoTime();

                HttpResponse<String> response = cliente.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

                long fin = System.nanoTime();

                double tiempo = (fin - inicio) / 1_000_000.0;

                tiempoTotal2 = tiempoTotal2 + tiempo;
                caracteres2 = response.body().length();

                System.out.println("URL 2 - Petición " + i);
                System.out.println("Código HTTP: " + response.statusCode());
                System.out.println("Tiempo: " + tiempo + " ms");
                System.out.println("Caracteres: " + response.body().length());
                System.out.println("--------------------------------");
            }
            url2_bien = true;

        } catch (HttpTimeoutException e) {
            System.out.println("Error en URL 2 (" + url2 + "): se ha superado el tiempo máximo de espera.");
        } catch (IOException e) {
            System.out.println("Error de conexión en URL 2 (" + url2 + ").");
        } catch (InterruptedException e) {
            System.out.println("La petición a URL 2 fue interrumpida.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: URL 2 no válida.");
        }

            double media1 = tiempoTotal1 / 3;
            double media2 = tiempoTotal2 / 3;

        if (url1_bien && url2_bien) {
            System.out.println("Tiempo medio URL 1: " + media1 + " ms");
            System.out.println("Tiempo medio URL 2: " + media2 + " ms");

            if (media1 < media2) {
                System.out.println("La web más rápida ha sido: " + url1 + " con una media de " + media1 + " ms");
            } else if (media2 < media1) {
                System.out.println("La web más rápida ha sido: " + url2 + " con una media de " + media2 + " ms");
            } else {
                System.out.println("Las dos páginas tienen el mismo tiempo medio: " + media1 + " ms");
            }

            if (caracteres1 > caracteres2) {
                System.out.println("La web con más contenido ha sido: " + url1 + " con " + caracteres1 + " caracteres");
            } else if (caracteres2 > caracteres1) {
                System.out.println("La web con más contenido ha sido: " + url2 + " con " + caracteres2 + " caracteres");
            } else {
                System.out.println("Las dos páginas devuelven la misma cantidad de caracteres: " + caracteres1);
            }

        } else if (url1_bien && !url2_bien) {
            System.out.println("No cuenta " + url2 + " porque no respondió.");
            System.out.println("La web más rápida ha sido: " + url1 + " con una media de " + media1 + " ms");
            System.out.println("La web con más contenido ha sido: " + url1 + " con " + caracteres1 + " caracteres");

        } else if (!url1_bien && url2_bien) {
            System.out.println("No se tendrá en cuenta " + url1 + " porque no ha respondido.");
            System.out.println("La web más rápida ha sido: " + url2 + " con una media de " + media2 + " ms");
            System.out.println("La web con más contenido ha sido: " + url2 + " con " + caracteres2 + " caracteres");

        } else {
            System.out.println("Ninguna de las dos webs ha respondido. No se puede realizar la comparación.");
        }

        sc.close();
    }
}


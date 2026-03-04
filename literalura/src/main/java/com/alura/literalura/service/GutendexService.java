package com.alura.literalura.service;

import com.alura.literalura.model.GutendexResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class GutendexService {
    private final RestTemplate restTemplate;
    private static final String BASE_URL = "https://gutendex.com/books";

    public GutendexService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Busca un libro en la API Gutendex por título
     * @param titulo El título del libro a buscar
     * @return GutendexResponse con los resultados encontrados, o null si hay error
     */
    public GutendexResponse buscarLibro(String titulo) {
        try {
            // Codificar el título para la URL (reemplaza espacios y caracteres especiales)
            String tituloCodeado = URLEncoder.encode(titulo, StandardCharsets.UTF_8);
            String url = BASE_URL + "?search=" + tituloCodeado;

            System.out.println(" Conectando a: " + url);

            // Hacer la petición GET a Gutendex
            GutendexResponse response = restTemplate.getForObject(url, GutendexResponse.class);

            if (response != null && response.getCount() != null && response.getCount() > 0) {
                System.out.println(" Se encontraron " + response.getCount() + " resultado(s)");
                return response;
            } else {
                System.out.println("  No se encontraron resultados para: " + titulo);
                return response;
            }

        } catch (RestClientException e) {
            System.out.println(" Error de conexión con la API Gutendex");
            System.out.println("   Detalles: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println(" Error inesperado: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Busca múltiples libros por página (útil para explorar)
     * @param pagina Número de página (inicio en 1)
     * @return GutendexResponse con los resultados paginados
     */
    public GutendexResponse buscarPorPagina(Integer pagina) {
        try {
            String url = BASE_URL + "?page=" + pagina;
            System.out.println("🔗 Conectando a: " + url);

            GutendexResponse response = restTemplate.getForObject(url, GutendexResponse.class);

            if (response != null) {
                System.out.println(" Página " + pagina + " cargada exitosamente");
            }

            return response;

        } catch (RestClientException e) {
            System.out.println(" Error de conexión con la API Gutendex (página)");
            System.out.println("   Detalles: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println(" Error inesperado: " + e.getMessage());
            return null;
        }
    }

    /**
     * Busca libros por autor
     * @param autor El nombre del autor a buscar
     * @return GutendexResponse con los libros del autor
     */
    public GutendexResponse buscarPorAutor(String autor) {
        try {
            String autorCodeado = URLEncoder.encode(autor, StandardCharsets.UTF_8);
            String url = BASE_URL + "?author_name=" + autorCodeado;

            System.out.println("🔗 Buscando libros del autor: " + autor);

            GutendexResponse response = restTemplate.getForObject(url, GutendexResponse.class);

            if (response != null && response.getCount() != null && response.getCount() > 0) {
                System.out.println(" Se encontraron " + response.getCount() + " libro(s) de " + autor);
                return response;
            } else {
                System.out.println("  No se encontraron libros de: " + autor);
                return response;
            }

        } catch (RestClientException e) {
            System.out.println(" Error de conexión con la API Gutendex");
            System.out.println("   Detalles: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println(" Error inesperado: " + e.getMessage());
            return null;
        }
    }

    /**
     * Valida si la API está disponible
     * @return true si la API responde, false en caso contrario
     */
    public boolean verificarConexion() {
        try {
            System.out.println("🔍 Verificando conexión con Gutendex...");
            GutendexResponse response = restTemplate.getForObject(BASE_URL, GutendexResponse.class);

            if (response != null) {
                System.out.println(" Conexión con Gutendex exitosa");
                return true;
            }

        } catch (Exception e) {
            System.out.println(" No se puede conectar con Gutendex");
        }

        return false;
    }
}

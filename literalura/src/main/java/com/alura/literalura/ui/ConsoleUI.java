package com.alura.literalura.ui;

import com.alura.literalura.model.*;
import com.alura.literalura.service.GutendexService;
import com.alura.literalura.service.LibroService;
import com.alura.literalura.service.AutorService;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class ConsoleUI {
    private final GutendexService gutendexService;
    private final LibroService libroService;
    private final AutorService autorService;
    private final Scanner scanner;

    public ConsoleUI(GutendexService gutendexService, LibroService libroService,
                     AutorService autorService) {
        this.gutendexService = gutendexService;
        this.libroService = libroService;
        this.autorService = autorService;
        this.scanner = new Scanner(System.in);
    }

    public void mostrarMenu() {
        boolean continuar = true;

        while (continuar) {
            mostrarOpciones();

            try {
                int opcion = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer

                switch (opcion) {
                    case 1:
                        buscarLibroYRegistrar();
                        break;
                    case 2:
                        listarLibrosRegistrados();
                        break;
                    case 3:
                        listarAutoresRegistrados();
                        break;
                    case 4:
                        listarAutoresVivosPorAnio();
                        break;
                    case 5:
                        listarLibrosPorIdioma();
                        break;
                    case 0:
                        continuar = false;
                        System.out.println("\n¡Gracias por usar Literalura! ¡Hasta luego!");
                        break;
                    default:
                        System.out.println("\n Opción no válida. Por favor, intenta de nuevo.");
                }
            } catch (Exception e) {
                System.out.println(" Entrada inválida. Por favor, ingresa un número.");
                scanner.nextLine(); // Limpiar buffer
            }
        }
    }

    private void mostrarOpciones() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║        LITERALURA - MENÚ       ║");
        System.out.println("╚════════════════════════════════════╝");
        System.out.println("1.  Buscar libro por título");
        System.out.println("2.  Listar libros registrados");
        System.out.println("3.  Listar autores registrados");
        System.out.println("4.  Listar autores vivos en un año");
        System.out.println("5.  Listar libros por idioma");
        System.out.println("0.  Salir");
        System.out.print("\nElige una opción: ");
    }

    // ===== FUNCIONALIDAD 1: Buscar libro y registrar =====
    private void buscarLibroYRegistrar() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║    BUSCAR LIBRO POR TÍTULO     ║");
        System.out.println("╚════════════════════════════════════╝");

        System.out.print("Ingresa el título del libro: ");
        String titulo = scanner.nextLine().trim();

        if (titulo.isEmpty()) {
            System.out.println(" El título no puede estar vacío.");
            return;
        }

        // Verificar si el libro ya existe
        Optional<Libro> libroExistente = libroService.buscarPorTitulo(titulo);
        if (libroExistente.isPresent()) {
            System.out.println("  El libro ya está registrado en la base de datos.");
            System.out.println(libroExistente.get());
            return;
        }

        System.out.println(" Buscando en la API Gutendex...");

        // Buscar en Gutendex
        GutendexResponse response = gutendexService.buscarLibro(titulo);

        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            System.out.println(" El libro no fue encontrado en la API Gutendex.");
            return;
        }

        // Tomar el primer resultado
        GutendexResponse.LibroDTO libroDTO = response.getResults().get(0);

        // Obtener información del autor
        Autor autor = null;
        if (libroDTO.getAuthors() != null && !libroDTO.getAuthors().isEmpty()) {
            GutendexResponse.AutorDTO autorDTO = libroDTO.getAuthors().get(0);

            // Buscar si el autor ya existe
            Optional<Autor> autorExistente = autorService.buscarPorNombre(autorDTO.getName());
            if (autorExistente.isPresent()) {
                autor = autorExistente.get();
            } else {
                // Crear nuevo autor
                autor = new Autor(
                        autorDTO.getName(),
                        autorDTO.getBirthYear(),
                        autorDTO.getDeathYear()
                );
                autor = autorService.guardarAutor(autor);
            }
        }

        // Obtener idioma (primer idioma de la lista)
        String idioma = "Desconocido";
        if (libroDTO.getLanguages() != null && !libroDTO.getLanguages().isEmpty()) {
            idioma = libroDTO.getLanguages().get(0);
        }

        // Crear y guardar el libro
        Libro libro = new Libro(
                libroDTO.getTitle(),
                idioma,
                libroDTO.getDownloadCount() != null ? libroDTO.getDownloadCount() : 0,
                autor
        );

        libro = libroService.guardarLibro(libro);

        System.out.println("\n ¡Libro registrado exitosamente!");
        System.out.println(libro);
    }

    // ===== FUNCIONALIDAD 2: Listar libros registrados =====
    private void listarLibrosRegistrados() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║     LIBROS REGISTRADOS         ║");
        System.out.println("╚════════════════════════════════════╝");

        List<Libro> libros = libroService.listarTodos();

        if (libros.isEmpty()) {
            System.out.println("  No hay libros registrados aún.");
            return;
        }

        System.out.println("\nTotal de libros: " + libros.size() + "\n");
        libros.forEach(System.out::println);
    }

    // ===== FUNCIONALIDAD 3: Listar autores registrados =====
    private void listarAutoresRegistrados() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║     AUTORES REGISTRADOS        ║");
        System.out.println("╚════════════════════════════════════╝");

        List<Autor> autores = autorService.listarTodos();

        if (autores.isEmpty()) {
            System.out.println("  No hay autores registrados aún.");
            return;
        }

        System.out.println("\nTotal de autores: " + autores.size() + "\n");

        for (Autor autor : autores) {
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("Nombre: " + autor.getNombre());
            System.out.println("Nacimiento: " + (autor.getFechaNacimiento() != null ? autor.getFechaNacimiento() : "Desconocido"));
            System.out.println("Fallecimiento: " + (autor.getFechaMuerte() != null ? autor.getFechaMuerte() : "Vivo"));
            System.out.println("Libros: " + autor.getLibros().size());

            if (!autor.getLibros().isEmpty()) {
                System.out.println("  Títulos:");
                autor.getLibros().forEach(libro ->
                        System.out.println("    - " + libro.getTitulo())
                );
            }
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        }
    }

    // ===== FUNCIONALIDAD 4: Listar autores vivos en un año =====
    private void listarAutoresVivosPorAnio() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║  AUTORES VIVOS POR AÑO       ║");
        System.out.println("╚════════════════════════════════════╝");

        System.out.print("Ingresa el año: ");
        try {
            Integer anio = scanner.nextInt();
            scanner.nextLine();

            List<Autor> autoresVivos = autorService.listarAutoresVivosPorAnio(anio);

            if (autoresVivos.isEmpty()) {
                System.out.println("  No hay autores vivos en el año " + anio + ".");
                return;
            }

            System.out.println("\nAutores vivos en " + anio + ": " + autoresVivos.size() + "\n");

            for (Autor autor : autoresVivos) {
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                System.out.println("Nombre: " + autor.getNombre());
                System.out.println("Nacimiento: " + autor.getFechaNacimiento());
                System.out.println("Fallecimiento: " + (autor.getFechaMuerte() != null ? autor.getFechaMuerte() : "Vivo"));
                System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            }
        } catch (Exception e) {
            System.out.println(" Por favor, ingresa un año válido.");
            scanner.nextLine();
        }
    }

    // ===== FUNCIONALIDAD 5: Listar libros por idioma =====
    private void listarLibrosPorIdioma() {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║     LIBROS POR IDIOMA          ║");
        System.out.println("╚════════════════════════════════════╝");
        System.out.println("Idiomas disponibles:");
        System.out.println("  ES - Español");
        System.out.println("  EN - Inglés");
        System.out.println("  FR - Francés");
        System.out.println("  PT - Portugués");

        System.out.print("\nIngresa el código del idioma: ");
        String idioma = scanner.nextLine().trim().toUpperCase();

        // Validar código de idioma
        if (!idioma.matches("ES|EN|FR|PT")) {
            System.out.println( Código de idioma no válido.");
            return;
        }

        List<Libro> libros = libroService.listarPorIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("  No hay libros registrados en " + obtenerNombreIdioma(idioma) + ".");
            return;
        }

        System.out.println("\nLibros en " + obtenerNombreIdioma(idioma) + ": " + libros.size() + "\n");
        libros.forEach(System.out::println);
    }

    // Método auxiliar para obtener el nombre del idioma
    private String obtenerNombreIdioma(String codigo) {
        return switch (codigo) {
            case "ES" -> "Español";
            case "EN" -> "Inglés";
            case "FR" -> "Francés";
            case "PT" -> "Portugués";
            default -> "Desconocido";
        };
    }
}

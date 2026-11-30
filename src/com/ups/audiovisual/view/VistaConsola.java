package com.ups.audiovisual.view;

import com.ups.audiovisual.model.ContenidoAudiovisual;

import java.util.List;
import java.util.Scanner;

/**
 * Vista de usuario en consola encargada estrictamente de la presentación e interacción (I/O).
 * No contiene lógica de negocio ni dependencias con la capa de persistencia (MVC).
 */
public class VistaConsola {
    private final Scanner scanner;

    public VistaConsola() {
        this.scanner = new Scanner(System.in);
    }

    public void mostrarBanner() {
        System.out.println("================================================================================");
        System.out.println("    SISTEMA DE GESTIÓN DE CONTENIDOS AUDIOVISUALES (ARQUITECTURA LIMPIA - MVC) ");
        System.out.println("    Universidad Politécnica Salesiana - Programación Orientada a Objetos       ");
        System.out.println("================================================================================");
    }

    public void mostrarMenuPrincipal() {
        System.out.println("\n---------------------------- MENÚ DE OPERACIONES ----------------------------");
        System.out.println(" 1. Listar catálogo completo de contenidos");
        System.out.println(" 2. Consultar ficha técnica detallada por ID");
        System.out.println(" 3. Buscar contenidos por coincidencia en título");
        System.out.println(" 4. Filtrar contenidos por tipo (Película / Serie / Documental)");
        System.out.println(" 5. Registrar nueva Película");
        System.out.println(" 6. Registrar nueva Serie de TV");
        System.out.println(" 7. Registrar nuevo Documental");
        System.out.println(" 8. Recargar datos desde archivos CSV");
        System.out.println(" 9. Forzar sincronización y guardado en archivos CSV");
        System.out.println(" 0. Salir de la aplicación");
        System.out.println("------------------------------------------------------------------------------");
        System.out.print("Seleccione una opción: ");
    }

    public void mostrarCatalogo(List<ContenidoAudiovisual> lista) {
        System.out.println("\n======================== CATÁLOGO AUDIOVISUAL REGISTRADO ========================");
        if (lista.isEmpty()) {
            System.out.println(" (No existen contenidos registrados en el sistema)");
            System.out.println("=================================================================================");
            return;
        }

        System.out.printf("%-5s | %-15s | %-32s | %-10s | %-15s%n", "ID", "TIPO", "TÍTULO", "DURACIÓN", "GÉNERO");
        System.out.println("---------------------------------------------------------------------------------");
        for (ContenidoAudiovisual c : lista) {
            System.out.printf("%-5d | %-15s | %-32s | %4d min   | %-15s%n",
                    c.getId(),
                    c.getTipo(),
                    truncar(c.getTitulo(), 32),
                    c.getDuracionEnMinutos(),
                    truncar(c.getGenero(), 15));
        }
        System.out.println("=================================================================================");
        System.out.println(" Total registrados: " + lista.size());
    }

    public void mostrarFichaTecnica(ContenidoAudiovisual contenido) {
        System.out.println("\n" + contenido.obtenerFichaTecnica());
    }

    public void mostrarMensajeExito(String mensaje) {
        System.out.println("\n[ÉXITO] " + mensaje);
    }

    public void mostrarMensajeAlerta(String mensaje) {
        System.out.println("\n[AVISO] " + mensaje);
    }

    public void mostrarMensajeError(String mensaje) {
        System.err.println("\n[ERROR] " + mensaje);
    }

    public int leerEntero(String prompt) {
        while (true) {
            System.out.print(prompt);
            String linea = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Formato inválido. Debe ingresar un número entero.");
            }
        }
    }

    public String leerTexto(String prompt) {
        while (true) {
            System.out.print(prompt);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El campo no puede estar en blanco.");
        }
    }

    public void pausar() {
        System.out.print("\nPresione [ENTER] para continuar...");
        scanner.nextLine();
    }

    private String truncar(String texto, int longitud) {
        if (texto.length() <= longitud) return texto;
        return texto.substring(0, longitud - 3) + "...";
    }
}

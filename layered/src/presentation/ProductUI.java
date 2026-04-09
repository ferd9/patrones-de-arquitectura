package presentation;

import business.ProductService;
import model.Product;

import java.util.List;
import java.util.Scanner;

/**
 * CAPA: Presentación (Presentation Layer)
 *
 * Es la capa más externa. Se encarga de:
 *   1. Recibir la entrada del usuario.
 *   2. Llamar a la capa de negocio para procesarla.
 *   3. Mostrar los resultados al usuario.
 *
 * Principio clave:
 *   - NUNCA contiene lógica de negocio.
 *   - NUNCA accede directamente a la base de datos.
 *   - Solo conoce ProductService (interfaz), nunca ProductServiceImpl.
 */
public class ProductUI {

    private final ProductService service;
    private final Scanner scanner;

    public ProductUI(ProductService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    // ─── Menú principal ───────────────────────────────────────────────────────

    public void start() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║    Sistema de Gestión de Productos   ║");
        System.out.println("║       [Patrón: Layered / N-Tier]     ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("Selecciona una opción: ");

            switch (option) {
                case 1  -> showAllAvailable();
                case 2  -> showByCategory();
                case 3  -> showById();
                case 4  -> addProduct();
                case 5  -> applyDiscount();
                case 6  -> restockProduct();
                case 7  -> removeProduct();
                case 0  -> running = false;
                default -> System.out.println("⚠ Opción no válida. Intenta de nuevo.");
            }
        }

        System.out.println("\n👋 ¡Hasta luego!");
        scanner.close();
    }

    // ─── Opciones del menú ────────────────────────────────────────────────────

    private void showAllAvailable() {
        List<Product> products = service.getAvailableProducts();
        System.out.println("\n📦 Productos disponibles (" + products.size() + "):");
        printTable(products);
    }

    private void showByCategory() {
        String category = readString("Ingresa la categoría: ");
        List<Product> products = service.getProductsByCategory(category);
        if (products.isEmpty()) {
            System.out.println("⚠ No se encontraron productos en esa categoría.");
        } else {
            System.out.println("\n📦 Productos en categoría '" + category + "':");
            printTable(products);
        }
    }

    private void showById() {
        int id = readInt("Ingresa el ID del producto: ");
        withErrorHandling(() -> {
            Product p = service.getProductById(id);
            System.out.println("\n✅ Producto encontrado:");
            System.out.println("   " + p);
        });
    }

    private void addProduct() {
        System.out.println("\n── Nuevo Producto ──");
        String name     = readString("Nombre:     ");
        String category = readString("Categoría:  ");
        double price    = readDouble("Precio:     $");
        int    stock    = readInt   ("Stock:       ");

        withErrorHandling(() -> {
            Product p = service.registerProduct(name, category, price, stock);
            System.out.println("✅ Producto registrado: " + p);
        });
    }

    private void applyDiscount() {
        int    id       = readInt   ("ID del producto:       ");
        double discount = readDouble("Descuento a aplicar (%): ");

        withErrorHandling(() -> {
            Product p = service.applyDiscount(id, discount);
            System.out.println("✅ Descuento aplicado. Nuevo precio: $" + p.getPrice());
        });
    }

    private void restockProduct() {
        int id       = readInt("ID del producto: ");
        int quantity = readInt("Cantidad a agregar: ");

        withErrorHandling(() -> {
            Product p = service.restockProduct(id, quantity);
            System.out.println("✅ Stock actualizado. Nuevo stock: " + p.getStock());
        });
    }

    private void removeProduct() {
        int id = readInt("ID del producto a eliminar: ");
        withErrorHandling(() -> {
            boolean removed = service.removeProduct(id);
            System.out.println(removed ? "✅ Producto eliminado." : "⚠ No se pudo eliminar.");
        });
    }

    // ─── Helpers de I/O ───────────────────────────────────────────────────────

    private void printMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│           MENÚ              │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│  1. Ver productos disponibles│");
        System.out.println("│  2. Ver por categoría        │");
        System.out.println("│  3. Buscar por ID            │");
        System.out.println("│  4. Agregar producto         │");
        System.out.println("│  5. Aplicar descuento        │");
        System.out.println("│  6. Reponer stock            │");
        System.out.println("│  7. Eliminar producto        │");
        System.out.println("│  0. Salir                    │");
        System.out.println("└─────────────────────────────┘");
    }

    private void printTable(List<Product> products) {
        System.out.println("  ┌────┬────────────────────────────┬──────────────┬──────────┬───────┐");
        System.out.println("  │ ID │ Nombre                     │ Categoría    │  Precio  │ Stock │");
        System.out.println("  ├────┼────────────────────────────┼──────────────┼──────────┼───────┤");
        for (Product p : products) {
            System.out.printf("  │ %-2d │ %-26s │ %-12s │ $%7.2f │ %5d │%n",
                    p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStock());
        }
        System.out.println("  └────┴────────────────────────────┴──────────────┴──────────┴───────┘");
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("⚠ Ingresa un número entero válido.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠ Ingresa un número decimal válido (ej: 29.99).");
            }
        }
    }

    private void withErrorHandling(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Error de negocio: " + e.getMessage());
        }
    }
}

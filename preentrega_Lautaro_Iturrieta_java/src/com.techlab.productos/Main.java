import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

abstract class Articulo {
    protected int id;
    protected String descripcion;
    protected double precio;
    protected static int contadorIds = 1;

    public Articulo(String descripcion, double precio) {
        this.id = contadorIds++;
        this.descripcion = descripcion;
        this.precio = precio;
    }

    public int getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public double getPrecio() { return precio; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setPrecio(double precio) { this.precio = precio; }

    public abstract String getTipo();

    @Override
    public String toString() {
        return String.format("[%d] %s - %s - $%.2f", id, getTipo(), descripcion, precio);
    }
}

class Producto extends Articulo {
    private int stock;

    public Producto(String descripcion, double precio, int stock) {
        super(descripcion, precio);
        this.stock = stock;
    }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        this.stock = stock;
    }

    @Override
    public String getTipo() { return "Producto"; }

    public String detalle() {
        return String.format("%s - Stock: %d", super.toString(), stock);
    }
}

class LineaPedido {
    private Producto producto;
    private int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getSubtotal() { return producto.getPrecio() * cantidad; }

    @Override
    public String toString() {
        return String.format("%s x%d -> $%.2f", producto.getDescripcion(), cantidad, getSubtotal());
    }
}

class Pedido {
    private static int contador = 1;
    private int id;
    private List<LineaPedido> lineas = new ArrayList<>();
    private boolean confirmado = false;

    public Pedido() {
        this.id = contador++;
    }

    public int getId() { return id; }
    public List<LineaPedido> getLineas() { return lineas; }

    public void agregarLinea(LineaPedido linea) { lineas.add(linea); }

    public double calcularTotal() {
        double total = 0;
        for (LineaPedido l : lineas) total += l.getSubtotal();
        return total;
    }

    public void confirmar() { confirmado = true; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Pedido #%d | Confirmado: %s\n", id, confirmado ? "Sí" : "No"));
        for (LineaPedido l : lineas) sb.append("  - ").append(l.toString()).append("\n");
        sb.append(String.format("Total: $%.2f", calcularTotal()));
        return sb.toString();
    }
}

class ProductoService {
    private List<Producto> productos = new ArrayList<>();

    public void agregarProducto(Producto p) { productos.add(p); }
    public List<Producto> listar() { return productos; }

    public Producto buscarPorId(int id) {
        for (Producto p : productos)
            if (p.getId() == id) return p;
        return null;
    }

    public Producto buscarPorNombre(String nombre) {
        for (Producto p : productos)
            if (p.getDescripcion().equalsIgnoreCase(nombre.trim())) return p;
        return null;
    }

    public boolean eliminarPorId(int id) {
        Producto p = buscarPorId(id);
        if (p != null) return productos.remove(p);
        return false;
    }
}

class PedidoService {
    private List<Pedido> pedidos = new ArrayList<>();

    public Pedido crearPedido() {
        Pedido pedido = new Pedido();
        pedidos.add(pedido);
        return pedido;
    }

    public boolean agregarLineaAPedido(Pedido pedido, Producto producto, int cantidad) {
        if (producto.getStock() < cantidad) {
            System.out.println("Stock insuficiente. Disponible: " + producto.getStock());
            return false;
        }
        pedido.agregarLinea(new LineaPedido(producto, cantidad));
        return true;
    }

    public void confirmarPedido(Pedido pedido) {
        for (LineaPedido linea : pedido.getLineas()) {
            Producto prod = linea.getProducto();
            prod.setStock(prod.getStock() - linea.getCantidad());
        }
        pedido.confirmar();
    }

    public List<Pedido> listarPedidos() { return pedidos; }
}

public class Main {
    private static ProductoService productoService = new ProductoService();
    private static PedidoService pedidoService = new PedidoService();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
       
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            String opcion = sc.nextLine().trim();
            switch (opcion) {
                case "1": agregarProducto(); break;
                case "2": listarProductos(); break;
                case "3": buscarActualizarProducto(); break;
                case "4": eliminarProducto(); break;
                case "5": crearPedido(); break;
                case "6": listarPedidos(); break;
                case "7": salir = true;  break;
                default: System.out.println("Opción inválida."); break;
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n1) Agregar producto");
        System.out.println("2) Lista de productos");
        System.out.println("3) Buscar/Actualizar producto");
        System.out.println("4) Eliminar producto");
        System.out.println("5) Crear un pedido");
        System.out.println("6) Lista de pedidos");
        System.out.println("7) Salir");
        System.out.print("Elija una opción: ");
    }

    private static void agregarProducto() {
        try {
            System.out.print("Descripción: ");
            String desc = sc.nextLine().trim();
            System.out.print("Precio: ");
            double precio = Double.parseDouble(sc.nextLine().trim());
            System.out.print("Stock: ");
            int stock = Integer.parseInt(sc.nextLine().trim());

            productoService.agregarProducto(new Producto(desc, precio, stock));
            System.out.println("Producto agregado.");
        } catch (NumberFormatException e) {
            System.out.println("Error: debe ingresar números válidos.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void listarProductos() {
        System.out.println("\n    Productos ");
        if (productoService.listar().isEmpty()) {
            System.out.println("No hay productos.");
            return;
        }
        for (Producto p : productoService.listar())
            System.out.println(p.detalle());
    }

    private static void buscarActualizarProducto() {
        System.out.print("Buscar por ID o nombre (id/nombre): ");
        String modo = sc.nextLine().trim();
        Producto p = null;
        try {
            if (modo.equalsIgnoreCase("id")) {
                System.out.print("ID: ");
                int id = Integer.parseInt(sc.nextLine().trim());
                p = productoService.buscarPorId(id);
            } else {
                System.out.print("Nombre: ");
                String nombre = sc.nextLine().trim();
                p = productoService.buscarPorNombre(nombre);
            }
            if (p == null) {
                System.out.println("Producto no encontrado.");
                return;
            }

            System.out.println("Encontrado: " + p.detalle());
            System.out.print("Actualizar (precio/stock/ninguno): ");
            String opt = sc.nextLine().trim();
            if (opt.equalsIgnoreCase("precio")) {
                System.out.print("Nuevo precio: ");
                double np = Double.parseDouble(sc.nextLine().trim());
                p.setPrecio(np);
                System.out.println("Precio actualizado.");
            } else if (opt.equalsIgnoreCase("stock")) {
                System.out.print("Nuevo stock: ");
                int ns = Integer.parseInt(sc.nextLine().trim());
                p.setStock(ns);
                System.out.println("Stock actualizado.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: entrada numérica inválida.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void eliminarProducto() {
        try {
            System.out.print("ID del producto a eliminar: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            Producto p = productoService.buscarPorId(id);
            if (p == null) {
                System.out.println("No hay un producto con ese id");
                return;
            }
            System.out.print("Confirma eliminación? (si/no): ");
            String conf = sc.nextLine().trim();
            if (conf.equalsIgnoreCase("s")) {
                productoService.eliminarPorId(id);
                System.out.println("Producto eliminado");
            } else {
                System.out.println("Cancelado.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: ID inválido.");
        }
    }

    private static void crearPedido() {
        Pedido pedido = pedidoService.crearPedido();
        System.out.println("Creando pedido #" + pedido.getId());
        boolean seguir = true;

        while (seguir) {
            try {
                listarProductos();
                System.out.print("ID producto (0 para terminar): ");
                int id = Integer.parseInt(sc.nextLine().trim());
                if (id == 0) break;

                Producto p = productoService.buscarPorId(id);
                if (p == null) {
                    System.out.println("Producto no encontrado.");
                    continue;
                }

                System.out.print("Cantidad: ");
                int cant = Integer.parseInt(sc.nextLine().trim());
                if (cant <= 0) {
                    System.out.println("Cantidad inválida.");
                    continue;
                }

                pedidoService.agregarLineaAPedido(pedido, p, cant);
            } catch (NumberFormatException e) {
                System.out.println("Error: ingrese un número válido.");
            }

            System.out.print("Agregar otro producto? (si/no): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("si"))
                seguir = false;
        }

        if (pedido.getLineas().isEmpty()) {
            System.out.println("Pedido vacío.");
            return;
        }

        System.out.println("\nResumen del pedido:");
        System.out.println(pedido.toString());
        System.out.print("\nConfirmar pedido? (si/no): ");
        if (sc.nextLine().trim().equalsIgnoreCase("si")) {
            pedidoService.confirmarPedido(pedido);
            System.out.println("Pedido confirmado y stock actualizado.");
        } else {
            System.out.println("Pedido no confirmado");
        }
    }

    private static void listarPedidos() {
        System.out.println("\n Pedidos");
        if (pedidoService.listarPedidos().isEmpty()) {
            System.out.println("No hay pedidos.");
            return;
        }
        for (Pedido p : pedidoService.listarPedidos()) {
            System.out.println(p.toString());
            System.out.println("-------------------");
        }
    }

    
}

package techstore;

import java.sql.*;
import java.util.Scanner;

public class TechStore {
    private static DatabaseConnection dbConnection;
    private static Scanner entrada;
    
    public static void main(String[] args) {
        dbConnection = DatabaseConnection.getInstance();
        entrada = new Scanner(System.in);
        
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     BIENVENIDO A " + Configuracion.APP_NAME + " " + Configuracion.APP_VERSION + "                    ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        
        try (Connection conexion = dbConnection.getConnection()) {
            System.out.println("✓ Conectado a la base de datos exitosamente\n");
            
            int opcion;
            do {
                mostrarMenuPrincipal();
                opcion = leerOpcion();
                
                switch (opcion) {
                    case 1:
                        mostrarMenuConsultas(conexion);
                        break;
                    case 2:
                        mostrarMenuInserciones(conexion);
                        break;
                    case 3:
                        Metodos.menuBusqueda(conexion, entrada);
                        break;
                    case 4:
                        System.out.println("\nGracias por usar " + Configuracion.APP_NAME);
                        System.out.println("¡Hasta pronto!");
                        break;
                    default:
                        System.err.println("❌ Opción incorrecta");
                }
            } while (opcion != 4);
            
        } catch (SQLException e) {
            System.err.println("❌ Error de conexión: " + e.getMessage());
        } finally {
            entrada.close();
            dbConnection.closeConnection();
        }
    }
    
    private static void mostrarMenuPrincipal() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                    MENÚ PRINCIPAL                           ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  1 - Consultar información                                 ║");
        System.out.println("║  2 - Insertar nuevos registros                             ║");
        System.out.println("║  3 - Búsqueda avanzada                                     ║");
        System.out.println("║  4 - Salir                                                 ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.print("➤ Seleccione una opción: ");
    }
    
    private static void mostrarMenuConsultas(Connection conexion) {
        int opcion;
        do {
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                  CONSULTAR INFORMACIÓN                       ║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.println("║  1 - Mostrar todos los productos                           ║");
            System.out.println("║  2 - Mostrar todos los usuarios                            ║");
            System.out.println("║  3 - Mostrar todos los clientes                            ║");
            System.out.println("║  4 - Mostrar todos los pedidos                             ║");
            System.out.println("║  5 - Mostrar todos los alquileres                          ║");
            System.out.println("║  6 - Mostrar todas las reparaciones                        ║");
            System.out.println("║  7 - Ver alquileres activos                                ║");
            System.out.println("║  8 - Ver productos en reparación                           ║");
            System.out.println("║  9 - Ver productos con stock bajo                          ║");
            System.out.println("║ 10 - Ver estadísticas y reportes                           ║");
            System.out.println("║ 11 - Volver al menú principal                              ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.print("➤ Seleccione una opción: ");
            
            opcion = leerOpcion();
            
            switch (opcion) {
                case 1: Metodos.mostrarTabla(conexion, "v_productos_completo"); break;
                case 2: Metodos.mostrarUsuarios(conexion); break;
                case 3: Metodos.mostrarClientes(conexion); break;
                case 4: Metodos.mostrarPedidos(conexion); break;
                case 5: Metodos.mostrarAlquileres(conexion); break;
                case 6: Metodos.mostrarReparaciones(conexion); break;
                case 7: Metodos.mostrarAlquileresActivos(conexion); break;
                case 8: Metodos.mostrarReparacionesPendientes(conexion); break;
                case 9: Metodos.mostrarProductosStockBajo(conexion); break;
                case 10: Metodos.mostrarEstadisticas(conexion); break;
                case 11: System.out.println("🔙 Volviendo..."); break;
                default: System.err.println("❌ Opción no válida");
            }
        } while (opcion != 11);
    }
    
    private static void mostrarMenuInserciones(Connection conexion) {
        int opcion;
        do {
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                  INSERTAR NUEVOS REGISTROS                   ║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.println("║  1 - Insertar nuevo usuario                                 ║");
            System.out.println("║  2 - Insertar nuevo cliente                                 ║");
            System.out.println("║  3 - Insertar nuevo producto                                ║");
            System.out.println("║  4 - Crear nuevo pedido                                     ║");
            System.out.println("║  5 - Registrar nuevo alquiler                               ║");
            System.out.println("║  6 - Registrar nueva reparación                             ║");
            System.out.println("║  7 - Volver al menú principal                               ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.print("➤ Seleccione una opción: ");
            
            opcion = leerOpcion();
            
            switch (opcion) {
                case 1: Metodos.insertarUsuario(conexion, entrada); break;
                case 2: Metodos.insertarCliente(conexion, entrada); break;
                case 3: Metodos.insertarProducto(conexion, entrada); break;
                case 4: Metodos.crearPedido(conexion, entrada); break;
                case 5: Metodos.insertarAlquiler(conexion, entrada); break;
                case 6: Metodos.insertarReparacion(conexion, entrada); break;
                case 7: System.out.println("🔙 Volviendo..."); break;
                default: System.err.println("❌ Opción no válida");
            }
        } while (opcion != 7);
    }
    
    private static int leerOpcion() {
        try {
            int opcion = entrada.nextInt();
            entrada.nextLine();
            return opcion;
        } catch (Exception e) {
            entrada.nextLine();
            return -1;
        }
    }
}
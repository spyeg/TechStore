package techstore;

import java.sql.*;
import java.util.Scanner;
import java.util.InputMismatchException;

public class Metodos {
    
    // ==============================================
    // MÉTODOS PARA MOSTRAR TABLAS Y CONSULTAS
    // ==============================================
    
    public static void mostrarTabla(Connection conexion, String tabla) {
        String query = "SELECT * FROM " + tabla + " LIMIT 50";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║  TABLA: " + tabla.toUpperCase() + String.format("%" + (50 - tabla.length()) + "s", " ") + "║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.println("\n📌 Registro #" + contador);
                System.out.println("────────────────────────────────────────────────────────");
                for (int i = 1; i <= columnas; i++) {
                    String nombreColumna = meta.getColumnName(i);
                    String valor = rs.getString(i);
                    if (valor != null && valor.length() > 50) {
                        valor = valor.substring(0, 47) + "...";
                    }
                    System.out.printf("  %-20s: %s%n", nombreColumna, valor != null ? valor : "NULL");
                }
            }
            
            if (contador == 0) {
                System.out.println("\n⚠️  No hay registros en la tabla " + tabla);
            } else {
                System.out.println("\n✅ Total de registros: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarUsuarios(Connection conexion) {
        String query = "SELECT dni, nombre, email, telefono, edad, nacionalidad FROM usuarios WHERE activo = TRUE ORDER BY nombre";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    LISTA DE USUARIOS                         ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n👤 %s - %s%n", rs.getString("dni"), rs.getString("nombre"));
                System.out.printf("   📧 %s | 📞 %s%n", rs.getString("email"), rs.getString("telefono"));
                System.out.printf("   🎂 %d años | 🌍 %s%n", rs.getInt("edad"), rs.getString("nacionalidad"));
            }
            
            if (contador == 0) {
                System.out.println("\n⚠️  No hay usuarios registrados");
            } else {
                System.out.println("\n✅ Total de usuarios: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarClientes(Connection conexion) {
        String query = "SELECT u.dni, u.nombre, u.email, u.telefono, c.direccion FROM usuarios u " +
                      "INNER JOIN cliente c ON u.dni = c.dni WHERE u.activo = TRUE ORDER BY u.nombre";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    LISTA DE CLIENTES                         ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n🏪 %s - %s%n", rs.getString("dni"), rs.getString("nombre"));
                System.out.printf("   📧 %s | 📞 %s%n", rs.getString("email"), rs.getString("telefono"));
                System.out.printf("   🏠 %s%n", rs.getString("direccion"));
            }
            
            if (contador == 0) {
                System.out.println("\n⚠️  No hay clientes registrados");
            } else {
                System.out.println("\n✅ Total de clientes: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarPedidos(Connection conexion) {
        String query = "SELECT * FROM v_pedidos_detalle LIMIT 50";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                    LISTA DE PEDIDOS                          ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n📦 Pedido #%d%n", rs.getInt("id_pedido"));
                System.out.printf("   Cliente: %s%n", rs.getString("cliente"));
                System.out.printf("   Fecha: %s | Total: %.2f €%n", rs.getDate("fecha"), rs.getDouble("total"));
                System.out.printf("   Estado: %s%n", rs.getString("estado"));
            }
            
            if (contador == 0) {
                System.out.println("\n⚠️  No hay pedidos registrados");
            } else {
                System.out.println("\n✅ Total de pedidos: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarAlquileres(Connection conexion) {
        String query = "SELECT * FROM v_alquileres_detalle LIMIT 50";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                   LISTA DE ALQUILERES                        ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n📅 Alquiler #%d%n", rs.getInt("id_alquiler"));
                System.out.printf("   Cliente: %s%n", rs.getString("cliente"));
                System.out.printf("   Producto: %s%n", rs.getString("producto"));
                System.out.printf("   Período: %s al %s%n", rs.getDate("fecha_inicio"), rs.getDate("fecha_fin"));
                System.out.printf("   Precio: %.2f € | Estado: %s%n", rs.getDouble("precio"), rs.getString("estado"));
            }
            
            if (contador == 0) {
                System.out.println("\n⚠️  No hay alquileres registrados");
            } else {
                System.out.println("\n✅ Total de alquileres: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarReparaciones(Connection conexion) {
        String query = "SELECT * FROM v_reparaciones_detalle LIMIT 50";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                  LISTA DE REPARACIONES                       ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n🔧 Reparación #%d%n", rs.getInt("id_reparacion"));
                System.out.printf("   Cliente: %s%n", rs.getString("cliente"));
                System.out.printf("   Producto: %s%n", rs.getString("producto"));
                System.out.printf("   Problema: %s%n", rs.getString("descripcion_problema"));
                System.out.printf("   Coste: %.2f € | Estado: %s%n", rs.getDouble("coste"), rs.getString("estado"));
            }
            
            if (contador == 0) {
                System.out.println("\n⚠️  No hay reparaciones registradas");
            } else {
                System.out.println("\n✅ Total de reparaciones: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarAlquileresActivos(Connection conexion) {
        String query = "SELECT * FROM v_alquileres_detalle WHERE estado = 'ACTIVO' ORDER BY fecha_fin ASC";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                 ALQUILERES ACTIVOS                           ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n📅 Alquiler #%d%n", rs.getInt("id_alquiler"));
                System.out.printf("   Cliente: %s (%s)%n", rs.getString("cliente"), rs.getString("telefono"));
                System.out.printf("   Producto: %s%n", rs.getString("producto"));
                System.out.printf("   Período: %s al %s%n", rs.getDate("fecha_inicio"), rs.getDate("fecha_fin"));
                int diasRestantes = rs.getInt("dias_restantes");
                if (diasRestantes > 0) {
                    System.out.printf("   ⏰ Días restantes: %d%n", diasRestantes);
                } else {
                    System.out.printf("   ⚠️  Alquiler vencido hace %d días%n", Math.abs(diasRestantes));
                }
                System.out.printf("   💰 Precio: %.2f €%n", rs.getDouble("precio"));
            }
            
            if (contador == 0) {
                System.out.println("\n✅ No hay alquileres activos en este momento.");
            } else {
                System.out.println("\n📊 Total de alquileres activos: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarReparacionesPendientes(Connection conexion) {
        String query = "SELECT * FROM v_reparaciones_detalle WHERE estado IN ('PENDIENTE', 'EN_REVISION', 'REPARANDO') ORDER BY fecha_solicitud ASC";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║              REPARACIONES EN PROCESO                         ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n🔧 Reparación #%d%n", rs.getInt("id_reparacion"));
                System.out.printf("   Cliente: %s (%s)%n", rs.getString("cliente"), rs.getString("telefono"));
                System.out.printf("   Producto: %s%n", rs.getString("producto"));
                System.out.printf("   Problema: %s%n", rs.getString("descripcion_problema"));
                System.out.printf("   Estado: %s | Días en proceso: %d%n", 
                                 rs.getString("estado"), rs.getInt("dias_en_proceso"));
                System.out.printf("   Coste estimado: %.2f €%n", rs.getDouble("coste"));
            }
            
            if (contador == 0) {
                System.out.println("\n✅ No hay reparaciones pendientes en este momento.");
            } else {
                System.out.println("\n🔧 Total de reparaciones en proceso: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void mostrarProductosStockBajo(Connection conexion) {
        String query = "SELECT id_producto, nombre, stock, stock_minimo, categoria FROM producto " +
                      "WHERE stock <= stock_minimo AND activo = TRUE ORDER BY stock ASC";
        
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║              PRODUCTOS CON STOCK BAJO                        ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                System.out.printf("\n⚠️  %s%n", rs.getString("nombre"));
                System.out.printf("   ID: %d | Categoría: %s%n", rs.getInt("id_producto"), rs.getString("categoria"));
                System.out.printf("   Stock actual: %d | Mínimo requerido: %d%n", 
                                 rs.getInt("stock"), rs.getInt("stock_minimo"));
            }
            
            if (contador == 0) {
                System.out.println("\n✅ Todos los productos tienen stock adecuado.");
            } else {
                System.out.println("\n⚠️  Total de productos con problemas de stock: " + contador);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    // ==============================================
    // MÉTODOS PARA INSERTAR REGISTROS
    // ==============================================
    
    public static void insertarUsuario(Connection conexion, Scanner entrada) {
        try {
            System.out.println("\n📝 REGISTRO DE NUEVO USUARIO");
            System.out.println("────────────────────────────────────────");
            
            System.out.print("DNI: ");
            String dni = entrada.nextLine();
            if (dni.trim().isEmpty()) {
                System.err.println("❌ Error: El DNI no puede estar vacío");
                return;
            }
            
            System.out.print("Nombre: ");
            String nombre = entrada.nextLine();
            if (nombre.trim().isEmpty()) {
                System.err.println("❌ Error: El nombre no puede estar vacío");
                return;
            }
            
            System.out.print("Password: ");
            String password = entrada.nextLine();
            if (password.length() < 4) {
                System.err.println("❌ Error: La contraseña debe tener al menos 4 caracteres");
                return;
            }
            
            System.out.print("Edad: ");
            int edad = 0;
            try {
                edad = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: La edad debe ser un número");
                entrada.nextLine();
                return;
            }
            
            if (edad < 18) {
                System.err.println("❌ Error: Debe ser mayor de 18 años");
                return;
            }
            
            System.out.print("Teléfono: ");
            String telefono = entrada.nextLine();
            System.out.print("Email: ");
            String email = entrada.nextLine();
            System.out.print("Nacionalidad: ");
            String nacionalidad = entrada.nextLine();
            
            PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO usuarios(dni, nombre, password, edad, telefono, email, nacionalidad) VALUES(?,?,?,?,?,?,?)"
            );
            ps.setString(1, dni);
            ps.setString(2, nombre);
            ps.setString(3, password);
            ps.setInt(4, edad);
            ps.setString(5, telefono);
            ps.setString(6, email);
            ps.setString(7, nacionalidad);
            ps.executeUpdate();
            
            System.out.println("✅ Usuario registrado exitosamente.");
            
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("❌ Ya existe un usuario con ese DNI, teléfono o email");
            } else {
                System.err.println("❌ Error: " + e.getMessage());
            }
        }
    }
    
    public static void insertarCliente(Connection conexion, Scanner entrada) {
        try {
            System.out.println("\n📝 REGISTRO DE CLIENTE");
            System.out.println("────────────────────────────────────────");
            
            System.out.print("DNI del cliente: ");
            String dni = entrada.nextLine();
            if (dni.trim().isEmpty()) {
                System.err.println("❌ Error: El DNI no puede estar vacío");
                return;
            }
            
            PreparedStatement check = conexion.prepareStatement("SELECT dni FROM usuarios WHERE dni = ?");
            check.setString(1, dni);
            ResultSet rs = check.executeQuery();
            
            if (!rs.next()) {
                System.err.println("❌ El usuario con DNI " + dni + " no existe.");
                System.out.print("¿Desea registrar al usuario ahora? (s/n): ");
                if (entrada.nextLine().equalsIgnoreCase("s")) {
                    insertarUsuario(conexion, entrada);
                } else {
                    return;
                }
            }
            
            System.out.print("Dirección: ");
            String direccion = entrada.nextLine();
            if (direccion.trim().isEmpty()) {
                System.err.println("❌ Error: La dirección no puede estar vacía");
                return;
            }
            
            PreparedStatement ps = conexion.prepareStatement("INSERT INTO cliente(dni, direccion) VALUES(?, ?)");
            ps.setString(1, dni);
            ps.setString(2, direccion);
            ps.executeUpdate();
            
            System.out.println("✅ Cliente registrado exitosamente.");
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void insertarProducto(Connection conexion, Scanner entrada) {
        try {
            System.out.println("\n📦 REGISTRO DE PRODUCTO");
            System.out.println("────────────────────────────────────────");
            
            System.out.print("Nombre: ");
            String nombre = entrada.nextLine();
            if (nombre.trim().isEmpty()) {
                System.err.println("❌ Error: El nombre no puede estar vacío");
                return;
            }
            
            System.out.print("Descripción: ");
            String descripcion = entrada.nextLine();
            
            System.out.print("Precio compra (€): ");
            double precioCompra = 0;
            try {
                precioCompra = entrada.nextDouble();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: El precio debe ser un número");
                entrada.nextLine();
                return;
            }
            
            System.out.print("Precio alquiler (€/día): ");
            double precioAlquiler = 0;
            try {
                precioAlquiler = entrada.nextDouble();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: El precio debe ser un número");
                entrada.nextLine();
                return;
            }
            
            System.out.print("Stock: ");
            int stock = 0;
            try {
                stock = entrada.nextInt();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: El stock debe ser un número");
                entrada.nextLine();
                return;
            }
            
            System.out.print("Stock mínimo: ");
            int stockMinimo = 0;
            try {
                stockMinimo = entrada.nextInt();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: El stock mínimo debe ser un número");
                entrada.nextLine();
                return;
            }
            entrada.nextLine();
            
            System.out.print("Categoría: ");
            String categoria = entrada.nextLine();
            
            if (precioCompra < 0 || precioAlquiler < 0 || stock < 0) {
                System.err.println("❌ Error: Los precios y stock no pueden ser negativos");
                return;
            }
            
            PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO producto(nombre, descripcion, precio_compra, precio_alquiler, stock, stock_minimo, categoria) VALUES(?,?,?,?,?,?,?)"
            );
            ps.setString(1, nombre);
            ps.setString(2, descripcion);
            ps.setDouble(3, precioCompra);
            ps.setDouble(4, precioAlquiler);
            ps.setInt(5, stock);
            ps.setInt(6, stockMinimo);
            ps.setString(7, categoria);
            ps.executeUpdate();
            
            System.out.println("✅ Producto registrado exitosamente.");
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void crearPedido(Connection conexion, Scanner entrada) {
        try {
            System.out.print("\n📝 DNI del cliente: ");
            String dniCliente = entrada.nextLine();
            if (dniCliente.trim().isEmpty()) {
                System.err.println("❌ Error: El DNI no puede estar vacío");
                return;
            }
            
            CallableStatement cs = conexion.prepareCall("{ CALL sp_crear_pedido(?, ?, ?) }");
            cs.setString(1, dniCliente);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.execute();
            
            int idPedido = cs.getInt(2);
            String mensaje = cs.getString(3);
            
            if (idPedido == -1) {
                System.err.println("❌ " + mensaje);
                return;
            }
            
            System.out.println("✅ " + mensaje + " (ID: " + idPedido + ")");
            
            boolean agregarMas = true;
            double totalPedido = 0;
            
            while (agregarMas) {
                System.out.print("\nID del producto: ");
                int idProducto = 0;
                try {
                    idProducto = entrada.nextInt();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: El ID debe ser un número");
                    entrada.nextLine();
                    continue;
                }
                
                System.out.print("Cantidad: ");
                int cantidad = 0;
                try {
                    cantidad = entrada.nextInt();
                    entrada.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: La cantidad debe ser un número");
                    entrada.nextLine();
                    continue;
                }
                
                double precioUnitario = obtenerPrecioProducto(conexion, idProducto);
                if (precioUnitario <= 0) {
                    System.err.println("❌ Producto no encontrado");
                    continue;
                }
                
                System.out.println("💰 Precio unitario: " + precioUnitario + " €");
                
                PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES (?,?,?,?)"
                );
                ps.setInt(1, idPedido);
                ps.setInt(2, idProducto);
                ps.setInt(3, cantidad);
                ps.setDouble(4, precioUnitario);
                ps.executeUpdate();
                
                totalPedido += cantidad * precioUnitario;
                
                System.out.print("¿Agregar otro producto? (s/n): ");
                agregarMas = entrada.nextLine().equalsIgnoreCase("s");
            }
            
            System.out.printf("✅ Pedido completado. Total: %.2f €%n", totalPedido);
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void insertarAlquiler(Connection conexion, Scanner entrada) {
        try {
            System.out.println("\n📅 REGISTRO DE ALQUILER");
            System.out.println("────────────────────────────────────────");
            
            System.out.print("DNI del usuario: ");
            String dni = entrada.nextLine();
            if (dni.trim().isEmpty()) {
                System.err.println("❌ Error: El DNI no puede estar vacío");
                return;
            }
            
            System.out.print("ID del producto: ");
            int idProd = 0;
            try {
                idProd = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: El ID debe ser un número");
                entrada.nextLine();
                return;
            }
            
            System.out.print("Fecha inicio (YYYY-MM-DD): ");
            String fInicio = entrada.next();
            System.out.print("Fecha fin (YYYY-MM-DD): ");
            String fFin = entrada.next();
            entrada.nextLine();
            
            CallableStatement cs = conexion.prepareCall("{ CALL sp_registrar_alquiler(?, ?, ?, ?, ?, ?, ?) }");
            cs.setString(1, dni);
            cs.setInt(2, idProd);
            cs.setString(3, fInicio);
            cs.setString(4, fFin);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.registerOutParameter(6, Types.DECIMAL);
            cs.registerOutParameter(7, Types.VARCHAR);
            cs.execute();
            
            int idAlquiler = cs.getInt(5);
            double precio = cs.getDouble(6);
            String mensaje = cs.getString(7);
            
            if (idAlquiler == -1) {
                System.err.println("❌ " + mensaje);
            } else {
                System.out.printf("✅ %s (ID: %d, Precio: %.2f €/día)%n", mensaje, idAlquiler, precio);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    public static void insertarReparacion(Connection conexion, Scanner entrada) {
        try {
            System.out.println("\n🔧 REGISTRO DE REPARACIÓN");
            System.out.println("────────────────────────────────────────");
            
            System.out.print("DNI del usuario: ");
            String dni = entrada.nextLine();
            if (dni.trim().isEmpty()) {
                System.err.println("❌ Error: El DNI no puede estar vacío");
                return;
            }
            
            System.out.print("ID del producto: ");
            int idProd = 0;
            try {
                idProd = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: El ID debe ser un número");
                entrada.nextLine();
                return;
            }
            
            double precioCompra = obtenerPrecioCompraProducto(conexion, idProd);
            if (precioCompra <= 0) {
                System.err.println("❌ Producto no encontrado");
                return;
            }
            
            double costeBase = precioCompra * Configuracion.REPARACION_FACTOR;
            System.out.printf("💰 Coste base sugerido: %.2f €%n", costeBase);
            
            System.out.print("Fecha solicitud (YYYY-MM-DD): ");
            String fecha = entrada.next();
            entrada.nextLine();
            System.out.print("Estado (PENDIENTE/EN_REVISION/REPARANDO): ");
            String estado = entrada.nextLine();
            System.out.print("Descripción del problema: ");
            String desc = entrada.nextLine();
            
            System.out.print("¿Desea modificar el coste? (s/n): ");
            double costeFinal = costeBase;
            if (entrada.nextLine().equalsIgnoreCase("s")) {
                try {
                    System.out.print("Ingrese el coste final (€): ");
                    costeFinal = entrada.nextDouble();
                    entrada.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: El coste debe ser un número");
                    entrada.nextLine();
                    return;
                }
            }
            
            PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO reparacion(id_usuario, id_producto, fecha_solicitud, estado, descripcion_problema, coste) VALUES(?,?,?,?,?,?)"
            );
            ps.setString(1, dni);
            ps.setInt(2, idProd);
            ps.setString(3, fecha);
            ps.setString(4, estado);
            ps.setString(5, desc);
            ps.setDouble(6, costeFinal);
            ps.executeUpdate();
            
            System.out.printf("✅ Reparación registrada con coste: %.2f €%n", costeFinal);
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    // ==============================================
    // MÉTODOS DE BÚSQUEDA AVANZADA
    // ==============================================
    
    public static void menuBusqueda(Connection conexion, Scanner entrada) {
        int opcion;
        do {
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║              🔍 SISTEMA DE BÚSQUEDA AVANZADA               ║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.println("║  1 - Buscar productos                                      ║");
            System.out.println("║  2 - Buscar clientes/usuarios                              ║");
            System.out.println("║  3 - Buscar pedidos                                        ║");
            System.out.println("║  4 - Buscar alquileres                                     ║");
            System.out.println("║  5 - Buscar reparaciones                                   ║");
            System.out.println("║  6 - Búsqueda global                                       ║");
            System.out.println("║  7 - Volver                                                ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.print("➤ Seleccione opción: ");
            
            try {
                opcion = entrada.nextInt();
                entrada.nextLine();
            } catch (InputMismatchException e) {
                System.err.println("❌ Error: Debe ingresar un número válido (1-7)");
                entrada.nextLine();
                opcion = 0;
                continue;
            }
            
            switch (opcion) {
                case 1: buscarProductos(conexion, entrada); break;
                case 2: buscarUsuariosClientes(conexion, entrada); break;
                case 3: buscarPedidos(conexion, entrada); break;
                case 4: buscarAlquileres(conexion, entrada); break;
                case 5: buscarReparaciones(conexion, entrada); break;
                case 6: busquedaGlobal(conexion, entrada); break;
                case 7: System.out.println("🔙 Volviendo..."); break;
                default: System.err.println("❌ Opción no válida. Use 1-7");
            }
        } while (opcion != 7);
    }
    
    public static void buscarProductos(Connection conexion, Scanner entrada) {
        System.out.println("\n🔍 BÚSQUEDA DE PRODUCTOS");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("  1 - Por ID");
        System.out.println("  2 - Por nombre");
        System.out.println("  3 - Por categoría");
        System.out.print("➤ Seleccione criterio: ");
        
        int criterio = 0;
        try {
            criterio = entrada.nextInt();
            entrada.nextLine();
        } catch (InputMismatchException e) {
            System.err.println("❌ Error: Debe ingresar un número válido (1, 2 o 3)");
            entrada.nextLine();
            return;
        }
        
        switch (criterio) {
            case 1:
                System.out.print("ID: ");
                int id = 0;
                try {
                    id = entrada.nextInt();
                    entrada.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: El ID debe ser un número entero");
                    entrada.nextLine();
                    return;
                }
                String query = "SELECT * FROM v_productos_completo WHERE id_producto = ?";
                buscarYMostrar(conexion, query, id, "PRODUCTO");
                break;
            case 2:
                System.out.print("Nombre: ");
                String nombre = entrada.nextLine();
                if (nombre.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un nombre para buscar");
                    return;
                }
                query = "SELECT * FROM v_productos_completo WHERE nombre LIKE ? ORDER BY nombre";
                buscarYMostrar(conexion, query, "%" + nombre + "%", "PRODUCTOS");
                break;
            case 3:
                System.out.print("Categoría: ");
                String categoria = entrada.nextLine();
                if (categoria.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar una categoría para buscar");
                    return;
                }
                query = "SELECT * FROM v_productos_completo WHERE categoria LIKE ? ORDER BY nombre";
                buscarYMostrar(conexion, query, "%" + categoria + "%", "PRODUCTOS POR CATEGORÍA");
                break;
            default:
                System.err.println("❌ Criterio no válido. Use 1, 2 o 3");
        }
    }
    
    public static void buscarUsuariosClientes(Connection conexion, Scanner entrada) {
        System.out.println("\n👤 BÚSQUEDA DE USUARIOS/CLIENTES");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("  1 - Por DNI");
        System.out.println("  2 - Por nombre");
        System.out.println("  3 - Por email");
        System.out.print("➤ Seleccione criterio: ");
        
        int criterio = 0;
        try {
            criterio = entrada.nextInt();
            entrada.nextLine();
        } catch (InputMismatchException e) {
            System.err.println("❌ Error: Debe ingresar un número válido (1, 2 o 3)");
            entrada.nextLine();
            return;
        }
        
        String query = "SELECT u.*, c.direccion FROM usuarios u LEFT JOIN cliente c ON u.dni = c.dni WHERE ";
        
        switch (criterio) {
            case 1:
                System.out.print("DNI: ");
                String dni = entrada.nextLine();
                if (dni.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un DNI");
                    return;
                }
                query += "u.dni = ?";
                buscarYMostrar(conexion, query, dni, "USUARIO");
                break;
            case 2:
                System.out.print("Nombre: ");
                String nombre = entrada.nextLine();
                if (nombre.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un nombre");
                    return;
                }
                query += "u.nombre LIKE ? ORDER BY u.nombre";
                buscarYMostrar(conexion, query, "%" + nombre + "%", "USUARIOS");
                break;
            case 3:
                System.out.print("Email: ");
                String email = entrada.nextLine();
                if (email.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un email");
                    return;
                }
                query += "u.email LIKE ?";
                buscarYMostrar(conexion, query, "%" + email + "%", "USUARIOS");
                break;
            default:
                System.err.println("❌ Criterio no válido. Use 1, 2 o 3");
        }
    }
    
    public static void buscarPedidos(Connection conexion, Scanner entrada) {
        System.out.println("\n📦 BÚSQUEDA DE PEDIDOS");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("  1 - Por ID de pedido");
        System.out.println("  2 - Por cliente");
        System.out.print("➤ Seleccione criterio: ");
        
        int criterio = 0;
        try {
            criterio = entrada.nextInt();
            entrada.nextLine();
        } catch (InputMismatchException e) {
            System.err.println("❌ Error: Debe ingresar un número válido (1 o 2)");
            entrada.nextLine();
            return;
        }
        
        switch (criterio) {
            case 1:
                System.out.print("ID de pedido: ");
                int id = 0;
                try {
                    id = entrada.nextInt();
                    entrada.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: El ID debe ser un número entero");
                    entrada.nextLine();
                    return;
                }
                String query = "SELECT * FROM v_pedidos_detalle WHERE id_pedido = ?";
                buscarYMostrar(conexion, query, id, "PEDIDO");
                break;
            case 2:
                System.out.print("Nombre del cliente: ");
                String cliente = entrada.nextLine();
                if (cliente.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un nombre");
                    return;
                }
                query = "SELECT * FROM v_pedidos_detalle WHERE cliente LIKE ? ORDER BY fecha DESC";
                buscarYMostrar(conexion, query, "%" + cliente + "%", "PEDIDOS");
                break;
            default:
                System.err.println("❌ Criterio no válido. Use 1 o 2");
        }
    }
    
    public static void buscarAlquileres(Connection conexion, Scanner entrada) {
        System.out.println("\n📅 BÚSQUEDA DE ALQUILERES");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("  1 - Por ID");
        System.out.println("  2 - Por cliente");
        System.out.print("➤ Seleccione criterio: ");
        
        int criterio = 0;
        try {
            criterio = entrada.nextInt();
            entrada.nextLine();
        } catch (InputMismatchException e) {
            System.err.println("❌ Error: Debe ingresar un número válido (1 o 2)");
            entrada.nextLine();
            return;
        }
        
        switch (criterio) {
            case 1:
                System.out.print("ID de alquiler: ");
                int id = 0;
                try {
                    id = entrada.nextInt();
                    entrada.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: El ID debe ser un número entero");
                    entrada.nextLine();
                    return;
                }
                String query = "SELECT * FROM v_alquileres_detalle WHERE id_alquiler = ?";
                buscarYMostrar(conexion, query, id, "ALQUILER");
                break;
            case 2:
                System.out.print("Nombre del cliente: ");
                String cliente = entrada.nextLine();
                if (cliente.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un nombre");
                    return;
                }
                query = "SELECT * FROM v_alquileres_detalle WHERE cliente LIKE ? ORDER BY fecha_inicio DESC";
                buscarYMostrar(conexion, query, "%" + cliente + "%", "ALQUILERES");
                break;
            default:
                System.err.println("❌ Criterio no válido. Use 1 o 2");
        }
    }
    
    public static void buscarReparaciones(Connection conexion, Scanner entrada) {
        System.out.println("\n🔧 BÚSQUEDA DE REPARACIONES");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.println("  1 - Por ID");
        System.out.println("  2 - Por cliente");
        System.out.print("➤ Seleccione criterio: ");
        
        int criterio = 0;
        try {
            criterio = entrada.nextInt();
            entrada.nextLine();
        } catch (InputMismatchException e) {
            System.err.println("❌ Error: Debe ingresar un número válido (1 o 2)");
            entrada.nextLine();
            return;
        }
        
        switch (criterio) {
            case 1:
                System.out.print("ID de reparación: ");
                int id = 0;
                try {
                    id = entrada.nextInt();
                    entrada.nextLine();
                } catch (InputMismatchException e) {
                    System.err.println("❌ Error: El ID debe ser un número entero");
                    entrada.nextLine();
                    return;
                }
                String query = "SELECT * FROM v_reparaciones_detalle WHERE id_reparacion = ?";
                buscarYMostrar(conexion, query, id, "REPARACIÓN");
                break;
            case 2:
                System.out.print("Nombre del cliente: ");
                String cliente = entrada.nextLine();
                if (cliente.trim().isEmpty()) {
                    System.err.println("❌ Error: Debe ingresar un nombre");
                    return;
                }
                query = "SELECT * FROM v_reparaciones_detalle WHERE cliente LIKE ? ORDER BY fecha_solicitud DESC";
                buscarYMostrar(conexion, query, "%" + cliente + "%", "REPARACIONES");
                break;
            default:
                System.err.println("❌ Criterio no válido. Use 1 o 2");
        }
    }
    
    public static void busquedaGlobal(Connection conexion, Scanner entrada) {
        System.out.println("\n🌐 BÚSQUEDA GLOBAL");
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.print("Ingrese término de búsqueda: ");
        String termino = entrada.nextLine();
        
        if (termino.trim().isEmpty()) {
            System.err.println("❌ Error: Debe ingresar un término de búsqueda");
            return;
        }
        
        System.out.println("\n🔍 RESULTADOS PARA: \"" + termino + "\"");
        System.out.println("════════════════════════════════════════════════════════════\n");
        
        // Productos
        System.out.println("📦 PRODUCTOS:");
        String queryProd = "SELECT id_producto, nombre, precio_compra, stock FROM producto WHERE nombre LIKE ? LIMIT 10";
        buscarYMostrarSimple(conexion, queryProd, "%" + termino + "%", 
                             new String[]{"ID", "NOMBRE", "PRECIO", "STOCK"});
        
        // Usuarios
        System.out.println("\n👤 USUARIOS:");
        String queryUser = "SELECT dni, nombre, email, telefono FROM usuarios WHERE nombre LIKE ? OR dni LIKE ? LIMIT 10";
        buscarYMostrarSimpleDosParam(conexion, queryUser, "%" + termino + "%", "%" + termino + "%",
                                      new String[]{"DNI", "NOMBRE", "EMAIL", "TELÉFONO"});
        
        // Alquileres activos
        System.out.println("\n📅 ALQUILERES ACTIVOS:");
        String queryAlq = "SELECT id_alquiler, cliente, producto, dias_restantes FROM v_alquileres_detalle " +
                          "WHERE (cliente LIKE ? OR producto LIKE ?) AND estado = 'ACTIVO' LIMIT 10";
        buscarYMostrarSimpleDosParam(conexion, queryAlq, "%" + termino + "%", "%" + termino + "%",
                                      new String[]{"ID", "CLIENTE", "PRODUCTO", "DÍAS REST"});
        
        // Reparaciones pendientes
        System.out.println("\n🔧 REPARACIONES EN PROCESO:");
        String queryRep = "SELECT id_reparacion, cliente, producto, estado FROM v_reparaciones_detalle " +
                          "WHERE (cliente LIKE ? OR producto LIKE ?) AND estado != 'FINALIZADA' LIMIT 10";
        buscarYMostrarSimpleDosParam(conexion, queryRep, "%" + termino + "%", "%" + termino + "%",
                                      new String[]{"ID", "CLIENTE", "PRODUCTO", "ESTADO"});
        
        System.out.println("\n✅ Búsqueda completada");
    }
    
    public static void mostrarEstadisticas(Connection conexion) {
        System.out.println("\n📊 ESTADÍSTICAS DEL SISTEMA");
        System.out.println("════════════════════════════════════════════════════════════");
        
        try {
            Statement stmt = conexion.createStatement();
            
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM producto WHERE activo = TRUE");
            rs.next();
            System.out.printf("📦 Productos activos: %d%n", rs.getInt("total"));
            
            rs = stmt.executeQuery("SELECT COUNT(*) as total FROM producto WHERE stock <= stock_minimo");
            rs.next();
            System.out.printf("⚠️  Productos con stock bajo: %d%n", rs.getInt("total"));
            
            rs = stmt.executeQuery("SELECT COUNT(*) as total FROM usuarios WHERE activo = TRUE");
            rs.next();
            System.out.printf("👤 Usuarios activos: %d%n", rs.getInt("total"));
            
            rs = stmt.executeQuery("SELECT COUNT(*) as total FROM cliente");
            rs.next();
            System.out.printf("🏪 Clientes registrados: %d%n", rs.getInt("total"));
            
            rs = stmt.executeQuery("SELECT COUNT(*) as total FROM alquiler WHERE estado = 'ACTIVO'");
            rs.next();
            System.out.printf("📅 Alquileres activos: %d%n", rs.getInt("total"));
            
            rs = stmt.executeQuery("SELECT COUNT(*) as total FROM reparacion WHERE estado IN ('PENDIENTE', 'EN_REVISION', 'REPARANDO')");
            rs.next();
            System.out.printf("🔧 Reparaciones en proceso: %d%n", rs.getInt("total"));
            
            rs = stmt.executeQuery("SELECT SUM(total) as total FROM pedido WHERE estado != 'CANCELADO'");
            rs.next();
            System.out.printf("\n💰 Ingresos por ventas: %.2f €%n", rs.getDouble("total"));
            
            rs = stmt.executeQuery("SELECT SUM(precio) as total FROM alquiler WHERE estado IN ('ACTIVO', 'FINALIZADO')");
            rs.next();
            System.out.printf("💰 Ingresos por alquileres: %.2f €%n", rs.getDouble("total"));
            
            rs = stmt.executeQuery("SELECT SUM(coste) as total FROM reparacion WHERE estado = 'FINALIZADA'");
            rs.next();
            System.out.printf("💰 Ingresos por reparaciones: %.2f €%n", rs.getDouble("total"));
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    // ==============================================
    // MÉTODOS AUXILIARES PRIVADOS
    // ==============================================
    
    private static double obtenerPrecioProducto(Connection conexion, int idProducto) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("SELECT precio_compra FROM producto WHERE id_producto = ?");
        ps.setInt(1, idProducto);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getDouble("precio_compra");
        }
        return 0;
    }
    
    private static double obtenerPrecioCompraProducto(Connection conexion, int idProducto) throws SQLException {
        PreparedStatement ps = conexion.prepareStatement("SELECT precio_compra FROM producto WHERE id_producto = ?");
        ps.setInt(1, idProducto);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getDouble("precio_compra");
        }
        return 0;
    }
    
    private static void buscarYMostrar(Connection conexion, String query, Object parametro, String titulo) {
        try (PreparedStatement ps = conexion.prepareStatement(query)) {
            if (parametro != null) {
                if (parametro instanceof Integer) {
                    ps.setInt(1, (Integer) parametro);
                } else {
                    ps.setString(1, parametro.toString());
                }
            }
            ResultSet rs = ps.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();
            
            System.out.println("\n📌 " + titulo);
            System.out.println("────────────────────────────────────────────────────────");
            
            int contador = 0;
            while (rs.next()) {
                contador++;
                for (int i = 1; i <= columnas; i++) {
                    String valor = rs.getString(i);
                    if (valor == null) valor = "NULL";
                    if (valor.length() > 50) valor = valor.substring(0, 47) + "...";
                    System.out.printf("  %-20s: %s%n", meta.getColumnName(i), valor);
                }
                System.out.println("────────────────────────────────────────────────────────");
            }
            
            if (contador == 0) {
                System.out.println("  No se encontraron resultados");
            } else {
                System.out.println("  Total: " + contador + " registro(s)");
            }
            
            rs.close();
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
    }
    
    private static void buscarYMostrarSimple(Connection conexion, String query, Object param, String[] columnas) {
        try (PreparedStatement ps = conexion.prepareStatement(query)) {
            if (param != null) {
                ps.setString(1, param.toString());
            }
            
            ResultSet rs = ps.executeQuery();
            boolean hasResults = false;
            
            while (rs.next()) {
                hasResults = true;
                for (int i = 0; i < columnas.length; i++) {
                    String valor = rs.getString(i + 1);
                    if (valor == null) valor = "NULL";
                    if (valor.length() > 25) valor = valor.substring(0, 22) + "...";
                    System.out.printf("   %s: %s | ", columnas[i], valor);
                }
                System.out.println();
            }
            
            if (!hasResults) {
                System.out.println("   No se encontraron resultados");
            }
            
            rs.close();
        } catch (SQLException e) {
            System.err.println("   Error: " + e.getMessage());
        }
    }
    
    private static void buscarYMostrarSimpleDosParam(Connection conexion, String query, Object param1, Object param2, String[] columnas) {
        try (PreparedStatement ps = conexion.prepareStatement(query)) {
            if (param1 != null) {
                ps.setString(1, param1.toString());
            }
            if (param2 != null) {
                ps.setString(2, param2.toString());
            }
            
            ResultSet rs = ps.executeQuery();
            boolean hasResults = false;
            
            while (rs.next()) {
                hasResults = true;
                for (int i = 0; i < columnas.length; i++) {
                    String valor = rs.getString(i + 1);
                    if (valor == null) valor = "NULL";
                    if (valor.length() > 25) valor = valor.substring(0, 22) + "...";
                    System.out.printf("   %s: %s | ", columnas[i], valor);
                }
                System.out.println();
            }
            
            if (!hasResults) {
                System.out.println("   No se encontraron resultados");
            }
            
            rs.close();
        } catch (SQLException e) {
            System.err.println("   Error: " + e.getMessage());
        }
    }
}
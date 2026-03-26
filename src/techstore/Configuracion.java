package techstore;

public class Configuracion {
    public static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/techstore?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "root123";
    public static final String APP_NAME = "TechStore";
    public static final String APP_VERSION = "3.0";
    public static final double REPARACION_FACTOR = 0.30;
    
    private Configuracion() {}
}
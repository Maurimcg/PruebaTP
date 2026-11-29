package exception;

public class AppException extends Exception {

    public AppException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public AppException(String mensaje) {
        super(mensaje);
    }
}

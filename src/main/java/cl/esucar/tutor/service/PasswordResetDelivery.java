package cl.esucar.tutor.service;

public interface PasswordResetDelivery {
    void comprobarConfiguracion();
    boolean enviar(String correo, String token);
    default boolean simulacion() { return false; }
}

package jp.flowfree.excepciones;

public class UsuarioDuplicadoException extends FlowFreeException {

    public UsuarioDuplicadoException() {
        super("error.usuarioDuplicado");  
    }
}
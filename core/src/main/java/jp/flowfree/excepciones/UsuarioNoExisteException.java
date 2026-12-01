package jp.flowfree.excepciones;

public class UsuarioNoExisteException extends FlowFreeException {

    public UsuarioNoExisteException() {
        super("error.usuarioNoExiste");   
    }
}

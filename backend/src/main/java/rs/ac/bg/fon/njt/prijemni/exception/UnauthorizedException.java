package rs.ac.bg.fon.njt.prijemni.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String poruka) {
        super(poruka);
    }
}

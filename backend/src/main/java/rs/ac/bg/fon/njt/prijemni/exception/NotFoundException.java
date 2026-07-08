package rs.ac.bg.fon.njt.prijemni.exception;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String poruka) {
        super(poruka);
    }
}

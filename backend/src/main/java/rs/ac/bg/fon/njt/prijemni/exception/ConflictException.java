package rs.ac.bg.fon.njt.prijemni.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String poruka) {
        super(poruka);
    }
}

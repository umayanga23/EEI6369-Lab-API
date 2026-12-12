package lk.ousl.eei6369.api.service;

public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(Long id) {
        super("Record " + id + " was not found");
    }
}

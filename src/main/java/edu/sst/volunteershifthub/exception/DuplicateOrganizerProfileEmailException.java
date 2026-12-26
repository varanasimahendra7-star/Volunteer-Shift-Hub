package edu.sst.volunteershifthub.exception;

public class DuplicateOrganizerProfileEmailException extends RuntimeException {

    public DuplicateOrganizerProfileEmailException(String email) {
        super("Contact email already belongs to another profile: " + email);
    }
}

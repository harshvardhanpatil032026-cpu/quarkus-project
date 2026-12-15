package com.my.proj.exception;

/** A user tried to assign a role to, or remove one from, themselves. */
public class SelfRoleChangeException extends RuntimeException {

    public SelfRoleChangeException() {
        super("You cannot change your own roles");
    }
}
